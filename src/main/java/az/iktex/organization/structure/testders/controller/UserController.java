package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.enums.Gender;
import az.iktex.organization.structure.testders.request.PassportRequest;
import az.iktex.organization.structure.testders.request.UserRequest;
import az.iktex.organization.structure.testders.response.PassportResponse;
import az.iktex.organization.structure.testders.response.UserResponse;
import az.iktex.organization.structure.testders.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "User", description = "User və passport əməliyyatları")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "User yarat",
            description = "400 (ERR-1000): məlumatlar yanlışdır; 409 (ERR-2601): bu email artıq istifadə olunur")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody UserRequest request) {
        return userService.create(request);
    }

    @Operation(summary = "User-i passportu ilə gətir",
            description = "404 (ERR-2600): user tapılmadı")
    @GetMapping("/{id}")
    public UserResponse getById(@PathVariable Long id) {
        return userService.getById(id);
    }

    @Operation(summary = "Email ilə axtar",
            description = "404 (ERR-2600): user tapılmadı; 400 (ERR-1004): mütləq parametr göndərilməyib")
    @GetMapping("/by-email")
    public UserResponse getByEmail(@RequestParam String email) {
        return userService.getByEmail(email);
    }

    @Operation(summary = "Bütün user-lər",
            description = "gender verilsə, ona görə filter olunur. 400 (ERR-1003): yanlış dəyər")
    @GetMapping
    public List<UserResponse> getAll(@RequestParam(required = false) Gender gender) {
        return userService.getAll(gender);
    }

    @Operation(summary = "Passportu olmayan user-lər",
            description = "Boş siyahı da qayıda bilər")
    @GetMapping("/without-passport")
    public List<UserResponse> getAllWithoutPassport() {
        return userService.getAllWithoutPassport();
    }

    @Operation(summary = "User-i yenilə",
            description = "400 (ERR-1000): məlumatlar yanlışdır; 404 (ERR-2600): user tapılmadı; 409 (ERR-2602): bu email başqa user-dədir")
    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        return userService.update(id, request);
    }

    @Operation(summary = "User-i sil",
            description = "Passport da silinir. 404 (ERR-2600): user tapılmadı")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }

    @Operation(summary = "Passport əlavə et",
            description = "400 (ERR-1000): məlumatlar yanlışdır; 404 (ERR-2600): user tapılmadı; 409 (ERR-2603): user-in artıq passportu var; 409 (ERR-2605): bu seriya nömrəsi artıq var")
    @PostMapping("/{id}/passport")
    @ResponseStatus(HttpStatus.CREATED)
    public PassportResponse addPassport(@PathVariable Long id, @Valid @RequestBody PassportRequest request) {
        return userService.addPassport(id, request);
    }

    @Operation(summary = "User-in passportu",
            description = "404 (ERR-2600): user tapılmadı; 404 (ERR-2604): user-in passportu yoxdur")
    @GetMapping("/{id}/passport")
    public PassportResponse getPassport(@PathVariable Long id) {
        return userService.getPassport(id);
    }

    @Operation(summary = "Passportu sil",
            description = "404 (ERR-2600): user tapılmadı; 404 (ERR-2604): user-in passportu yoxdur")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}/passport")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePassport(@PathVariable Long id) {
        userService.deletePassport(id);
    }
}
