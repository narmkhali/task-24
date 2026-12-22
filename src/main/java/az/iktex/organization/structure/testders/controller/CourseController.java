package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.request.CourseRequest;
import az.iktex.organization.structure.testders.response.CourseResponse;
import az.iktex.organization.structure.testders.response.StudentResponse;
import az.iktex.organization.structure.testders.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Course", description = "Kurs əməliyyatları")
@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @Operation(summary = "Kurs yarat",
            description = "400 (ERR-1000): məlumatlar yanlışdır; 409 (ERR-2101): bu adda kurs var")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse create(@Valid @RequestBody CourseRequest request) {
        return courseService.create(request);
    }

    @Operation(summary = "Kursu gətir",
            description = "404 (ERR-2100): kurs tapılmadı")
    @GetMapping("/{id}")
    public CourseResponse getById(@PathVariable Long id) {
        return courseService.getById(id);
    }

    @Operation(summary = "Bütün kurslar",
            description = "Boş siyahı da qayıda bilər")
    @GetMapping
    public List<CourseResponse> getAll() {
        return courseService.getAll();
    }

    @Operation(summary = "Tələbənin kursları",
            description = "404 (ERR-2000): tələbə tapılmadı")
    @GetMapping("/student/{studentId}")
    public List<CourseResponse> getAllByStudent(@PathVariable Long studentId) {
        return courseService.getAllByStudent(studentId);
    }

    @Operation(summary = "Kursun tələbələri",
            description = "404 (ERR-2100): kurs tapılmadı")
    @GetMapping("/{id}/students")
    public List<StudentResponse> getStudents(@PathVariable Long id) {
        return courseService.getStudents(id);
    }

    @Operation(summary = "Kursdakı tələbə sayı",
            description = "404 (ERR-2100): kurs tapılmadı")
    @GetMapping("/{id}/students/count")
    public long countStudents(@PathVariable Long id) {
        return courseService.countStudents(id);
    }

    @Operation(summary = "Kursu yenilə",
            description = "400 (ERR-1000): məlumatlar yanlışdır; 404 (ERR-2100): kurs tapılmadı; 409 (ERR-2102): bu ad başqa kursda istifadə olunur")
    @PutMapping("/{id}")
    public CourseResponse update(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        return courseService.update(id, request);
    }

    @Operation(summary = "Kursu sil",
            description = "Tələbələr qalır. 404 (ERR-2100): kurs tapılmadı")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        courseService.delete(id);
    }

    @Operation(summary = "Müəllimi bütün kurslarda dəyiş",
            description = "Dəyişən kursların sayını qaytarır. 400 (ERR-1004): mütləq parametr göndərilməyib")
    @PutMapping("/teacher")
    public int changeTeacher(@RequestParam String oldTeacher, @RequestParam String newTeacher) {
        return courseService.changeTeacher(oldTeacher, newTeacher);
    }
}
