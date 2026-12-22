package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.request.EmployeeRequest;
import az.iktex.organization.structure.testders.request.TransferRequest;
import az.iktex.organization.structure.testders.response.EmployeeResponse;
import az.iktex.organization.structure.testders.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Employee", description = "İşçi əməliyyatları")
@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @Operation(summary = "İşçi yarat",
            description = "400 (ERR-1000): məlumatlar yanlışdır; 404 (ERR-2200): departament tapılmadı; 409 (ERR-2301): bu departamentdə eyni adlı işçi var")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest request) {
        return employeeService.create(request);
    }

    @Operation(summary = "İşçini gətir",
            description = "404 (ERR-2300): i̇şçi tapılmadı")
    @GetMapping("/{id}")
    public EmployeeResponse getById(@PathVariable Long id) {
        return employeeService.getById(id);
    }

    @Operation(summary = "Departamentin işçiləri",
            description = "404 (ERR-2200): departament tapılmadı")
    @GetMapping("/department/{departmentId}")
    public List<EmployeeResponse> getAllByDepartment(@PathVariable Long departmentId) {
        return employeeService.getAllByDepartment(departmentId);
    }

    @Operation(summary = "Maaş aralığına görə işçilər",
            description = "400 (ERR-2302): minimum maaş maksimumdan böyük ola bilməz; 400 (ERR-1004): mütləq parametr göndərilməyib")
    @GetMapping("/salary-range")
    public List<EmployeeResponse> getAllBySalaryRange(@RequestParam BigDecimal min, @RequestParam BigDecimal max) {
        return employeeService.getAllBySalaryRange(min, max);
    }

    @Operation(summary = "Departamentin orta maaşı",
            description = "İşçi yoxdursa 0 qayıdır. 404 (ERR-2200): departament tapılmadı")
    @GetMapping("/department/{departmentId}/average-salary")
    public BigDecimal getAverageSalary(@PathVariable Long departmentId) {
        return employeeService.getAverageSalary(departmentId);
    }

    @Operation(summary = "İşçini yenilə",
            description = "400 (ERR-1000): məlumatlar yanlışdır; 404 (ERR-2300): i̇şçi tapılmadı; 404 (ERR-2200): departament tapılmadı; 409 (ERR-2301): bu departamentdə eyni adlı işçi var")
    @PutMapping("/{id}")
    public EmployeeResponse update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest request) {
        return employeeService.update(id, request);
    }

    @Operation(summary = "İşçini sil",
            description = "404 (ERR-2300): i̇şçi tapılmadı")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        employeeService.delete(id);
    }

    @Operation(summary = "Başqa departamentə köçür və maaşı artır",
            description = "400 (ERR-1000): məlumatlar yanlışdır; 404 (ERR-2300): i̇şçi tapılmadı; 404 (ERR-2200): departament tapılmadı; 409 (ERR-2301): bu departamentdə eyni adlı işçi var; 409 (ERR-2303): maaş limiti keçilir")
    @PostMapping("/{id}/transfer")
    public EmployeeResponse transfer(@PathVariable Long id, @Valid @RequestBody TransferRequest request) {
        return employeeService.transfer(id, request);
    }
}
