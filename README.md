# school-api

Spring Boot və Spring Data JPA ilə yazılmış REST API. Entity əlaqələri: OneToOne, OneToMany / ManyToOne, ManyToMany (`@JoinTable` və ayrıca entity ilə).

## İşə salmaq

Java 25 və Docker lazımdır.

```
docker compose up -d
./gradlew bootRun
```

Windows-da `gradlew.bat bootRun`.

Əvvəlcə iki mühit dəyişəni verilməlidir, onlarsız tətbiq açılmır:

| Dəyişən | Nədir |
|---|---|
| `JWT_SECRET` | Token imzası üçün açar, Base64, ən azı 32 bayt: `openssl rand -base64 32` |
| `ADMIN_PASSWORD` | İlk açılışda yaranan `admin` hesabının şifrəsi |

Ən asan yol: `.env.example` faylını `.env` adı ilə kopyalayıb dəyərləri yazmaq. `.env` git-ə düşmür, real dəyərləri repoya yazmayın.

Ünvan: `http://localhost:8080/test-demo`

Baza 1-ci tapşırıqdan qalıbsa, əvvəlcə onu silin: `docker compose down -v`. Cədvəlləri və nümunə məlumatı Liquibase yaradır.

Postman üçün `school-api.postman_collection.json` faylını import edin. "Yoxlama ssenarisi (1-ci tapşırıq)" qovluğu id-lərin 1-dən başlamasını gözləyir, ona görə seed-siz bazada işlədilir (`spring.liquibase.contexts: test`).

## Əlaqələr

| Əlaqə | Sahib tərəf | Cascade |
|---|---|---|
| User - Passport | Passport (`user_id`) | ALL + orphanRemoval |
| Department - Employee | Employee (`department_id`) | ALL + orphanRemoval |
| Student - Course | Student (`student_course`) | PERSIST, MERGE |
| Author - AuthorBook - Book | AuthorBook | ALL + orphanRemoval (yalnız `author_book` sətirləri üçün) |

## Endpoint-lər

### User

| Metod | URL | Təsvir |
|---|---|---|
| POST | `/api/users` | User yarat |
| GET | `/api/users/{id}` | User (passport ilə) |
| GET | `/api/users/by-email` | Email ilə axtarış |
| GET | `/api/users` | Hamısı, gender ilə filter |
| GET | `/api/users/without-passport` | Passportu olmayanlar |
| PUT | `/api/users/{id}` | User yenilə |
| DELETE | `/api/users/{id}` | User sil |
| POST | `/api/users/{id}/passport` | Passport əlavə et |
| GET | `/api/users/{id}/passport` | User-in passportu |
| DELETE | `/api/users/{id}/passport` | Passportu sil |

### Department

| Metod | URL | Təsvir |
|---|---|---|
| POST | `/api/departments` | Departament yarat |
| GET | `/api/departments/{id}` | Departament (işçilərlə) |
| GET | `/api/departments` | Hamısı (işçilərsiz) |
| GET | `/api/departments/without-employees` | İşçisi olmayanlar |
| PUT | `/api/departments/{id}` | Departament yenilə |
| DELETE | `/api/departments/{id}` | Departament sil |

### Employee

| Metod | URL | Təsvir |
|---|---|---|
| POST | `/api/employees` | İşçi yarat |
| GET | `/api/employees/{id}` | İşçi |
| GET | `/api/employees/department/{departmentId}` | Departamentin işçiləri |
| GET | `/api/employees/salary-range` | Maaş aralığı |
| GET | `/api/employees/department/{departmentId}/average-salary` | Orta maaş |
| PUT | `/api/employees/{id}` | İşçi yenilə |
| DELETE | `/api/employees/{id}` | İşçi sil |
| POST | `/api/employees/{id}/transfer` | Başqa departamentə köçür və maaşı artır |

### Student

| Metod | URL | Təsvir |
|---|---|---|
| POST | `/api/students` | Tələbə yarat |
| GET | `/api/students/{id}` | Tələbə (kurslarla) |
| GET | `/api/students` | Hamısı |
| GET | `/api/students/without-courses` | Kursa yazılmayanlar |
| PUT | `/api/students/{id}` | Tələbə yenilə |
| DELETE | `/api/students/{id}` | Tələbə sil |
| POST | `/api/students/{studentId}/courses/{courseId}` | Kursa yaz |
| DELETE | `/api/students/{studentId}/courses/{courseId}` | Kursdan çıxar |
| POST | `/api/students/{id}/courses/bulk` | Bir neçə kursa yaz, dolu kurslar atılır |

### Course

| Metod | URL | Təsvir |
|---|---|---|
| POST | `/api/courses` | Kurs yarat |
| GET | `/api/courses/{id}` | Kurs |
| GET | `/api/courses` | Hamısı |
| GET | `/api/courses/student/{studentId}` | Tələbənin kursları |
| GET | `/api/courses/{id}/students` | Kursun tələbələri |
| GET | `/api/courses/{id}/students/count` | Kursdakı tələbə sayı |
| PUT | `/api/courses/{id}` | Kurs yenilə |
| DELETE | `/api/courses/{id}` | Kurs sil |
| PUT | `/api/courses/teacher?oldTeacher=...&newTeacher=...` | Müəllimi bütün kurslarda dəyiş (bulk update) |

### Author

| Metod | URL | Təsvir |
|---|---|---|
| POST | `/api/authors` | Müəllif yarat |
| GET | `/api/authors/{id}` | Müəllif |
| GET | `/api/authors` | Hamısı, country ilə filter |
| GET | `/api/authors/without-books` | Kitabı olmayanlar |
| GET | `/api/authors/{id}/books` | Müəllifin kitabları |
| PUT | `/api/authors/{id}` | Müəllif yenilə |
| DELETE | `/api/authors/{id}` | Müəllif sil |

### Book

| Metod | URL | Təsvir |
|---|---|---|
| POST | `/api/books` | Kitab yarat |
| GET | `/api/books/{id}` | Kitab (müəlliflərlə) |
| GET | `/api/books` | Hamısı, title ilə axtarış |
| GET | `/api/books/cheaper-than` | Qiymətə görə |
| PUT | `/api/books/{id}` | Kitab yenilə |
| DELETE | `/api/books/{id}` | Kitab sil |
| POST | `/api/books/{bookId}/authors/{authorId}` | Müəllif bağla |
| DELETE | `/api/books/{bookId}/authors/{authorId}` | Əlaqəni sil |

### Cache

| Metod | URL | Təsvir |
|---|---|---|
| GET | `/api/cache/stats` | Hit, miss, put sayları (ümumi və region üzrə) |
| DELETE | `/api/cache` | Bütün L2 cache-i təmizlə |
| DELETE | `/api/cache/{region}` | Bir entity region-u: `departments`, `courses`, `authors`, `books`, `author-books` |
| DELETE | `/api/cache/stats` | Statistikanı sıfırla |

### Tranzaksiya və isolation

| Metod | URL | Təsvir |
|---|---|---|
| POST | `/api/tx-demo/reserve-seat/{courseId}` | MANDATORY, həmişə 409 |
| GET | `/api/isolation/departments/{id}/salary-report?isolation=...&delayMs=...` | D1: READ_COMMITTED, REPEATABLE_READ |
| POST | `/api/isolation/employees/{id}/raise?amount=...&isolation=...&delayMs=...` | D2: READ_COMMITTED, REPEATABLE_READ |
| POST | `/api/isolation/courses/{courseId}/enroll/{studentId}?isolation=...&delayMs=...&retry=...` | D3: REPEATABLE_READ, SERIALIZABLE |

## Xətalar

Bütün xətalar `ErrorCode` enum-undadır, mətnlər `resources/i18n/` bundle fayllarında (az, en, ru). Cavab həmişə eyni formadadır:

```json
{
  "status": 404,
  "code": "ERR-2000",
  "message": "Student not found: 99999",
  "errors": {},
  "traceId": "test-12345",
  "timestamp": "2026-11-03T09:58:08.290767"
}
```

Dil `?lang=` parametri və ya `Accept-Language` header-i ilə seçilir: `az`/`aze`, `en`/`eng`, `ru`/`rus`. Tanınmayan dildə mesaj azərbaycanca qayıdır.

| Modul | Diapazon |
|---|---|
| Ümumi | ERR-1000 - 1099 |
| Student | ERR-2000 - 2099 |
| Course | ERR-2100 - 2199 |
| Department | ERR-2200 - 2299 |
| Employee | ERR-2300 - 2399 |
| Author | ERR-2400 - 2499 |
| Book | ERR-2500 - 2599 |
| User / Passport | ERR-2600 - 2699 |
| Auth / Account | ERR-2700 - 2799 |

Yeni xəta əlavə edəndə: enum-da həmin modulun növbəti nömrəsi, sonra üç bundle faylının hamısında açar. `MessageBundleTest` açarların tam olduğunu yoxlayır. Kodların tam siyahısı Swagger-in əsas səhifəsindədir.

## Trace ID və loglar

Hər sorğu `X-Trace-Id` alır: header-də göndərilibsə (8-64 simvol, hərf, rəqəm, tire) o, yoxdursa yeni UUID. Eyni id cavab header-ində, xəta cavabında və bütün log sətirlərində olur.

```
curl -H "Authorization: Bearer <token>" -H "X-Trace-Id: test-12345" -H "Accept-Language: eng" http://localhost:8080/test-demo/api/students/99999
grep test-12345 logs/app.log
```

`LoggingAspect` controller metodlarını INFO, service metodlarını DEBUG səviyyəsində loglayır: `-->` giriş, `<--` çıxış, `<x-` xəta. Adında password, secret və ya token olan dəyərlər `***` kimi yazılır. Hər sətirdə istifadəçi adı da var: `[admin]` və ya `[anonymous]`.

## Swagger

http://localhost:8080/test-demo/swagger-ui.html

`/api/auth/login` ilə token alın, **Authorize** düyməsinə basıb `accessToken`-i yapışdırın.

## Təhlükəsizlik

### Rollar

| Endpoint | GET | POST / PUT / PATCH | DELETE |
|---|---|---|---|
| register, login, refresh, Swagger | hamı | hamı | - |
| students, courses, authors, books | daxil olmuş hər kəs | ADMIN, MANAGER | ADMIN |
| departments, employees | daxil olmuş hər kəs | ADMIN | ADMIN |
| users | ADMIN, MANAGER | ADMIN | ADMIN |
| admin, cache, isolation, tx-demo | ADMIN | ADMIN | ADMIN |

Qeydiyyat həmişə USER rolu verir. Rolu yalnız admin dəyişir.

### Auth endpoint-ləri

| Metod | URL | Təsvir |
|---|---|---|
| POST | `/api/auth/register` | Qeydiyyat |
| POST | `/api/auth/login` | Giriş (username və ya email) |
| POST | `/api/auth/refresh` | Yeni token cütü, köhnəsi ləğv olunur |
| POST | `/api/auth/logout` | Cari sessiyadan çıxış |
| POST | `/api/auth/logout-all` | Bütün sessiyalardan çıxış |
| GET | `/api/auth/me` | Cari hesab |
| GET | `/api/auth/sessions` | Aktiv sessiyalar |
| DELETE | `/api/auth/sessions/{sessionId}` | Bir sessiyanı bağla |
| PUT | `/api/auth/password` | Şifrəni dəyiş, bütün tokenlər ləğv olunur |
| GET | `/api/admin/accounts?role=...` | Hesablar |
| PATCH | `/api/admin/accounts/{id}/role` | Rolu dəyiş |
| PATCH | `/api/admin/accounts/{id}/disable`, `/enable` | Söndür / aktiv et |
| POST | `/api/admin/accounts/{id}/revoke-tokens` | Hesabın tokenlərini ləğv et |

### Tokenlər necə idarə olunur

Access token 15 dəqiqə, refresh token 7 gün etibarlıdır. Hər verilən tokenin `jti`-si `auth_tokens`-ə yazılır, tokenin özü saxlanmır. Token ləğv olunanda `jti` `token_blacklist`-ə düşür və filter hər sorğuda bunu yoxlayır. Müddəti keçmiş sətirləri `TokenCleanupJob` hər saat silir.

Refresh zamanı köhnə cüt ləğv olunur. Köhnə refresh token yenidən gəlsə, deməli onu başqası da əldə edib: hesabın bütün tokenləri bağlanır və ERR-2706 qayıdır.

5 ardıcıl uğursuz girişdən sonra hesab 15 dəqiqə bloklanır (423, ERR-2709).

**Blacklist cache.** `isBlacklisted` nəticəsi Caffeine-də 1 dəqiqə saxlanır, logout-da həmin açar dərhal yenilənir. "Blacklist-də yoxdur" cavabını uzun saxlamaq təhlükəlidir: tətbiqin iki nüsxəsi varsa və logout birində olubsa, o biri nüsxə cache-dəki köhnə cavaba görə ləğv edilmiş tokeni TTL bitənə qədər qəbul edəcək. "Blacklist-dədir" cavabı isə dəyişmir, onu saxlamaq təhlükəsizdir.

## Liquibase

Changelog: `src/main/resources/db/changelog/`. `001`-`004` 1-ci tapşırığın sxemidir (teq `v1.0`), `006` və `007` yeni dəyişikliklərdir, `100` yalnız `dev` context-ində işləyən nümunə məlumatdır.

Tətbiq açılanda update özü işləyir. Əl ilə:

```
docker compose run --rm liquibase status --verbose
docker compose run --rm liquibase update
docker compose run --rm liquibase rollback --tag=v1.0
```

`rollback` seed cədvəllərini də boşaldır (`TRUNCATE`), sonra `update` onları eyni id-lərlə qaytarır. Əmrlərdən əvvəl tətbiqi dayandırın.

**`databasechangeloglock` nə üçündür?** Tətbiqin iki nüsxəsi eyni anda açılsa, ikisi də eyni changeSet-i icra etməyə çalışardı. Liquibase işə başlayanda bu cədvəldə `locked = true` yazır, digəri gözləyir. Tətbiq yarımçıq dayansa, kilid qala bilər, onu `release-locks` əmri açır.

**Niyə komandada `ddl-auto: update` təhlükəlidir?** Hibernate sxemi hər kəsin öz kodundakı entity-lərə görə dəyişir və bunun tarixçəsi qalmır, ona görə bazalar bir-birindən fərqlənməyə başlayır. Sütunun adı dəyişəndə köhnəsini silmir, yenisini yaradır, geri qaytarmaq da olmur. Liquibase-də hər dəyişiklik Git-də olan changeSet-dir, bütün bazalarda eyni ardıcıllıqla və bir dəfə icra olunur, rollback də var.

## Second-level cache

Region-lar `ehcache.xml`-də yazılıb. Yoxlamaq üçün:

1. `DELETE /api/cache/stats`, sonra `GET /api/courses/1` iki dəfə. İkincidə konsolda SELECT yoxdur, `courses` region-unda hit artır.
2. `GET /api/departments/1` JOIN FETCH ilə yazılıb, hər dəfə SELECT gedir.
3. `GET /api/authors/1/books` iki dəfə: collection cache.
4. `GET /api/authors?country=Azerbaijan` iki dəfə: query cache. Yeni müəllif əlavə edəndən sonra SQL yenə görünür, çünki `authors` cədvəlinin dəyişmə vaxtı yenilənir və Hibernate köhnə nəticəni etibarsız sayır.
5. `PUT /api/courses/teacher` bulk update-dir. Ondan sonra `GET /api/courses/1` yenə SELECT edir və `courses` region-unda miss artır: region tam təmizlənib.

**First-level və second-level cache fərqi.** First-level bir EntityManager-ə aiddir, həmişə açıqdır və tranzaksiya bitəndə silinir. Second-level bütün tətbiq üçün ortaqdır (EntityManagerFactory səviyyəsində), ayrıca qoşulur və TTL bitənə, təmizlənənə və ya tətbiq dayanana qədər qalır.

**Strategiyalar.** READ_ONLY heç dəyişməyən məlumat üçündür, update etmək olmur. NONSTRICT_READ_WRITE kilid qoymur, dəyişiklikdə yazını cache-dən silir, ona görə çox qısa müddət köhnə dəyər görünə bilər. READ_WRITE yazma vaxtı soft lock qoyur və köhnə dəyərin oxunmasının qarşısını alır. Kitab nadir dəyişir və qiymətin bir anlıq köhnə görünməsi ciddi problem deyil, ona görə Book üçün NONSTRICT_READ_WRITE kifayətdir.

**Query cache niyə tək işləmir?** Orada obyektlər yox, yalnız id-lər saxlanır. Entity cache olmasa, Hibernate hər id üçün bazaya ayrıca SELECT göndərər (N+1) və cache-siz variantdan da yavaş olar.

## Transaction propagation

| Metod | Növ | Səbəb |
|---|---|---|
| `EmployeeService.transfer`, `SalaryService.raise` | REQUIRED | Köçürmə və maaş artımı birlikdə olur və ya heç biri olmur |
| `AuditLogService.log` | REQUIRES_NEW | Əsas əməliyyat rollback olsa da, audit qalır |
| `EnrollmentService.reserveSeat` | MANDATORY | Yer yoxlaması yalnız yazılma ilə eyni tranzaksiyada mənalıdır |
| `EnrollmentService.enrollNested` | NESTED | Dolu kurs atılır, qalanları yazılır |

Limit yoxlaması üçün `POST /api/employees/4/transfer`: maaş 9500-dür, 15% artım 10 000-i keçir.

**REQUIRES_NEW pool-u necə tükəndirə bilər?** Xarici tranzaksiya öz connection-unu buraxmadan ikincisini istəyir. Pool-da 10 connection varsa və 10 sorğu eyni anda xarici tranzaksiyadadırsa, hamısı ikinci connection-u gözləyir və heç kim davam edə bilmir.

**Checked exception rollback edirmi?** Xeyr. Spring susmaya görə yalnız RuntimeException və Error-da rollback edir, checked exception-da commit olur. Metod checked exception atırsa və dəyişikliklər geri qayıtmalıdırsa, `rollbackFor = Exception.class` yazmaq lazımdır.

**Xarici metod xətanı udsa nə olar?** `raise` xəta atanda ortaq tranzaksiya artıq rollback-only işarələnir. `transfer` xətanı udub normal bitsə, Spring commit etməyə çalışır və `UnexpectedRollbackException` atır, dəyişikliklər yenə də saxlanmır.

## Isolation

```
ADMIN_PASSWORD=... bash scripts/isolation-demo.sh
```

Windows-da Git Bash-da işlədilir. Skript hər ssenarini əvvəl zəif, sonra güclü səviyyədə paralel sorğularla göstərir. Gözləmə müddəti: `DELAY=8000 ADMIN_PASSWORD=... bash scripts/isolation-demo.sh`.

| Ssenari | Zəif səviyyə | Güclü səviyyə |
|---|---|---|
| D1 | READ_COMMITTED: iki orta maaş fərqlidir | REPEATABLE_READ: eynidir |
| D2 | READ_COMMITTED: 4200-dən 4300 olur, bir artım itir | REPEATABLE_READ: ikinci sorğu 409 alır |
| D3 | REPEATABLE_READ: 1 yerlik kursa 2 tələbə yazılır | SERIALIZABLE: biri 409 alır |

`retry=true` verildikdə serialization xətası 3 dəfəyə qədər təkrarlanır (`RetryService`). D3-də təkrar cəhd kursun artıq dolduğunu görür və "boş yer yoxdur" cavabını qaytarır.

**READ_UNCOMMITTED niyə READ_COMMITTED kimi işləyir?** PostgreSQL MVCC istifadə edir: hər sorğu yalnız commit olunmuş versiyaları görür, commit olunmamış versiyanı başqasına göstərən rejim yoxdur. Ona görə dirty read-i göstərmək mümkün deyil.

**REPEATABLE_READ standartdan nə ilə güclüdür?** ANSI standartı bu səviyyədə phantom read-ə icazə verir. PostgreSQL-də isə tranzaksiya boyu bir snapshot istifadə olunur, sonradan əlavə olunan sətirlər də görünmür, yəni phantom read olmur. Write skew isə qalır.

**D2-ni isolation dəyişmədən necə həll etmək olar?**

| | `@Version` (optimistic) | `PESSIMISTIC_WRITE` |
|---|---|---|
| Necə işləyir | UPDATE-də versiya yoxlanır, dəyişibsə xəta atılır | `SELECT ... FOR UPDATE` sətri kilidləyir, ikinci sorğu gözləyir |
| Üstünlük | Kilid yoxdur, oxuma çox olanda sürətlidir | Xəta və retry lazım olmur |
| Çatışmazlıq | Konfliktdə təkrar cəhd lazımdır | Gözləmə və deadlock riski |
