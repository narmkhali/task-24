package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.request.BulkEnrollRequest;
import az.iktex.organization.structure.testders.request.StudentRequest;
import az.iktex.organization.structure.testders.response.BulkEnrollResponse;
import az.iktex.organization.structure.testders.response.StudentResponse;
import az.iktex.organization.structure.testders.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Student", description = "Tələbə əməliyyatları və kursa yazılma")
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @Operation(summary = "Tələbə yarat",
            description = "400 (ERR-1000): məlumatlar yanlışdır")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse create(@Valid @RequestBody StudentRequest request) {
        return studentService.create(request);
    }

    @Operation(summary = "Tələbəni kursları ilə gətir",
            description = "404 (ERR-2000): tələbə tapılmadı; 400 (ERR-1003): yanlış dəyər")
    @GetMapping("/{id}")
    public StudentResponse getById(@PathVariable Long id) {
        return studentService.getById(id);
    }

    @Operation(summary = "Bütün tələbələr",
            description = "Kurslar göstərilmir")
    @GetMapping
    public List<StudentResponse> getAll() {
        return studentService.getAll();
    }

    @Operation(summary = "Heç bir kursa yazılmayan tələbələr",
            description = "Boş siyahı da qayıda bilər")
    @GetMapping("/without-courses")
    public List<StudentResponse> getAllWithoutCourses() {
        return studentService.getAllWithoutCourses();
    }

    @Operation(summary = "Tələbəni yenilə",
            description = "400 (ERR-1000): məlumatlar yanlışdır; 404 (ERR-2000): tələbə tapılmadı")
    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return studentService.update(id, request);
    }

    @Operation(summary = "Tələbəni sil",
            description = "Kurslar qalır. 404 (ERR-2000): tələbə tapılmadı")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        studentService.delete(id);
    }

    @Operation(summary = "Tələbəni kursa yaz",
            description = "404 (ERR-2000): tələbə tapılmadı; 404 (ERR-2100): kurs tapılmadı; 409 (ERR-2001): tələbə artıq bu kursa yazılıb; 409 (ERR-2103): kursda boş yer yoxdur")
    @PostMapping("/{studentId}/courses/{courseId}")
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse enroll(@PathVariable Long studentId, @PathVariable Long courseId) {
        return studentService.enroll(studentId, courseId);
    }

    @Operation(summary = "Tələbəni kursdan çıxar",
            description = "404 (ERR-2000): tələbə tapılmadı; 404 (ERR-2100): kurs tapılmadı; 409 (ERR-2002): tələbə bu kursa yazılmayıb")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{studentId}/courses/{courseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unenroll(@PathVariable Long studentId, @PathVariable Long courseId) {
        studentService.unenroll(studentId, courseId);
    }

    @Operation(summary = "Bir neçə kursa yaz",
            description = "Yazıla bilməyən kurslar skippedCourses-də xəta kodu ilə qayıdır. 400 (ERR-1000): məlumatlar yanlışdır; 404 (ERR-2000): tələbə tapılmadı")
    @PostMapping("/{id}/courses/bulk")
    public BulkEnrollResponse enrollBulk(@PathVariable Long id, @Valid @RequestBody BulkEnrollRequest request) {
        return studentService.enrollBulk(id, request);
    }
}
