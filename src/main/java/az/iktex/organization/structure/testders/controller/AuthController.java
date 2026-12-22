package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.request.ChangePasswordRequest;
import az.iktex.organization.structure.testders.request.LoginRequest;
import az.iktex.organization.structure.testders.request.RefreshRequest;
import az.iktex.organization.structure.testders.request.RegisterRequest;
import az.iktex.organization.structure.testders.response.AccountResponse;
import az.iktex.organization.structure.testders.response.AuthResponse;
import az.iktex.organization.structure.testders.response.SessionResponse;
import az.iktex.organization.structure.testders.security.AuthPrincipal;
import az.iktex.organization.structure.testders.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Auth", description = "Qeydiyyat, giriş və tokenlər")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Qeydiyyat",
            description = "Hesab həmişə USER rolu ilə yaranır. 400 (ERR-1000): məlumatlar yanlışdır; 409 (ERR-2711): istifadəçi adı var; 409 (ERR-2712): email var")
    @SecurityRequirements()
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @Operation(summary = "Giriş",
            description = "login: username və ya email. 401 (ERR-2701): login və ya şifrə yanlışdır; 403 (ERR-2708): hesab söndürülüb; 423 (ERR-2709): hesab müvəqqəti bloklanıb")
    @SecurityRequirements()
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "Token cütünü yenilə",
            description = "Köhnə cüt ləğv olunur. 401 (ERR-2702, 2703, 2704, 2705): token yararsızdır; 401 (ERR-2706): köhnə refresh təkrar göndərilib, bütün sessiyalar bağlanır")
    @SecurityRequirements()
    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request);
    }

    @Operation(summary = "Çıxış",
            description = "Yalnız cari sessiya bağlanır")
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Parameter(hidden = true) @AuthenticationPrincipal AuthPrincipal principal) {
        authService.logout(principal);
    }

    @Operation(summary = "Bütün cihazlardan çıxış",
            description = "Hesabın bütün sessiyaları bağlanır")
    @PostMapping("/logout-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logoutAll(@Parameter(hidden = true) @AuthenticationPrincipal AuthPrincipal principal) {
        authService.logoutAll(principal);
    }

    @Operation(summary = "Cari hesab",
            description = "Tokenin sahibi olan hesab")
    @GetMapping("/me")
    public AccountResponse me(@Parameter(hidden = true) @AuthenticationPrincipal AuthPrincipal principal) {
        return authService.getCurrentAccount(principal);
    }

    @Operation(summary = "Aktiv sessiyalar",
            description = "current = true cari sorğunun sessiyasıdır")
    @GetMapping("/sessions")
    public List<SessionResponse> getSessions(@Parameter(hidden = true) @AuthenticationPrincipal AuthPrincipal principal) {
        return authService.getSessions(principal);
    }

    @Operation(summary = "Bir sessiyanı bağla",
            description = "404 (ERR-2716): sessiya yoxdur və ya başqasınındır")
    @DeleteMapping("/sessions/{sessionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeSession(@Parameter(hidden = true) @AuthenticationPrincipal AuthPrincipal principal,
                              @PathVariable String sessionId) {
        authService.revokeSession(principal, sessionId);
    }

    @Operation(summary = "Şifrəni dəyiş",
            description = "Bütün tokenlər ləğv olunur. 400 (ERR-2713): köhnə şifrə yanlışdır; 400 (ERR-2714): yeni şifrə köhnə ilə eynidir")
    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@Parameter(hidden = true) @AuthenticationPrincipal AuthPrincipal principal,
                               @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(principal, request);
    }
}
