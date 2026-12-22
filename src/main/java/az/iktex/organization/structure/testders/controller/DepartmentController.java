package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.request.DepartmentRequest;
import az.iktex.organization.structure.testders.response.DepartmentResponse;
import az.iktex.organization.structure.testders.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Department", description = "Departament əməliyyatları")
@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    @Operation(summary = "Departament yarat",
            description = "400 (ERR-1000): məlumatlar yanlışdır; 409 (ERR-2201): bu adda departament var")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentResponse create(@Valid @RequestBody DepartmentRequest request) {
        return departmentService.create(request);
    }

    @Operation(summary = "Departamenti işçiləri ilə gətir",
            description = "404 (ERR-2200): departament tapılmadı")
    @GetMapping("/{id}")
    public DepartmentResponse getById(@PathVariable Long id) {
        return departmentService.getById(id);
    }

    @Operation(summary = "Bütün departamentlər",
            description = "İşçilər göstərilmir")
    @GetMapping
    public List<DepartmentResponse> getAll() {
        return departmentService.getAll();
    }

    @Operation(summary = "İşçisi olmayan departamentlər",
            description = "Boş siyahı da qayıda bilər")
    @GetMapping("/without-employees")
    public List<DepartmentResponse> getAllWithoutEmployees() {
        return departmentService.getAllWithoutEmployees();
    }

    @Operation(summary = "Departamenti yenilə",
            description = "400 (ERR-1000): məlumatlar yanlışdır; 404 (ERR-2200): departament tapılmadı; 409 (ERR-2202): bu ad başqa departamentdə istifadə olunur")
    @PutMapping("/{id}")
    public DepartmentResponse update(@PathVariable Long id, @Valid @RequestBody DepartmentRequest request) {
        return departmentService.update(id, request);
    }

    @Operation(summary = "Departamenti sil",
            description = "404 (ERR-2200): departament tapılmadı; 409 (ERR-2203): departamentin işçiləri var, silmək olmaz")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        departmentService.delete(id);
    }
}
