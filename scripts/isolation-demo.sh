#!/usr/bin/env bash
# İşlətmək: bash scripts/isolation-demo.sh   (tətbiq və seed data hazır olmalıdır)

API=${API:-http://localhost:8080/test-demo/api}
DELAY=${DELAY:-4000}

# Bu endpoint-lər yalnız ADMIN üçündür
: "${ADMIN_PASSWORD:?ADMIN_PASSWORD verilməyib: ADMIN_PASSWORD=... bash scripts/isolation-demo.sh}"
TOKEN=$(curl -s -X POST "$API/auth/login" -H "Content-Type: application/json" \
  -d "{\"login\":\"${ADMIN_USERNAME:-admin}\",\"password\":\"$ADMIN_PASSWORD\"}" \
  | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p')
if [ -z "$TOKEN" ]; then
  echo "Login alınmadı" >&2
  exit 1
fi

curl() {
  command curl -H "Authorization: Bearer $TOKEN" "$@"
}

DEPARTMENT=1
EMPLOYEE=1
COURSE=5        # capacity = 1
STUDENT_A=1
STUDENT_B=2

set_salary() {
  curl -s -o /dev/null -X PUT "$API/employees/$EMPLOYEE" \
    -H "Content-Type: application/json" \
    -d "{\"name\":\"Elvin\",\"surname\":\"Qasımov\",\"salary\":$1,\"departmentId\":$DEPARTMENT}"
}

d1() {
  echo "--- D1 $1"
  set_salary 4200
  curl -s "$API/isolation/departments/$DEPARTMENT/salary-report?isolation=$1&delayMs=$DELAY" &
  sleep 1
  set_salary 5200
  wait
  echo
}

d2() {
  echo "--- D2 $1"
  set_salary 4200
  for i in 1 2; do
    curl -s -w " [HTTP %{http_code}]\n" -X POST \
      "$API/isolation/employees/$EMPLOYEE/raise?amount=100&isolation=$1&delayMs=$DELAY" &
  done
  wait
  echo "Son vəziyyət (əvvəl 4200 idi):"
  curl -s "$API/employees/$EMPLOYEE"
  echo
}

d3() {
  echo "--- D3 $1"
  for s in $STUDENT_A $STUDENT_B; do
    curl -s -o /dev/null -X DELETE "$API/students/$s/courses/$COURSE"
  done
  for s in $STUDENT_A $STUDENT_B; do
    curl -s -w " [HTTP %{http_code}]\n" -X POST \
      "$API/isolation/courses/$COURSE/enroll/$s?isolation=$1&delayMs=$DELAY" &
  done
  wait
  echo "Kursdakı tələbə sayı (tutum 1):"
  curl -s "$API/courses/$COURSE/students/count"
  echo
}

echo "===== D1: non-repeatable read ====="
d1 READ_COMMITTED
d1 REPEATABLE_READ

echo "===== D2: lost update ====="
d2 READ_COMMITTED
d2 REPEATABLE_READ

echo "===== D3: write skew ====="
d3 REPEATABLE_READ
d3 SERIALIZABLE

set_salary 4200
