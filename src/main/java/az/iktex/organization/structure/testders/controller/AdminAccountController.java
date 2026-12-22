package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.enums.Role;
import az.iktex.organization.structure.testders.request.ChangeRoleRequest;
import az.iktex.organization.structure.testders.response.AccountResponse;
import az.iktex.organization.structure.testders.security.AuthPrincipal;
import az.iktex.organization.structure.testders.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Admin", description = "Hesabların idarəsi, yalnız ADMIN")
@RestController
@RequestMapping("/api/admin/accounts")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminAccountController {

    private final AccountService accountService;

    @Operation(summary = "Hesabların siyahısı",
            description = "role verilsə, ona görə filter olunur")
    @GetMapping
    public List<AccountResponse> getAll(@RequestParam(required = false) Role role) {
        return accountService.getAll(role);
    }

    @Operation(summary = "Rolu dəyiş",
            description = "Hesabın tokenləri ləğv olunur. 404 (ERR-2710): hesab tapılmadı; 409 (ERR-2715): öz rolunu dəyişmək olmaz")
    @PatchMapping("/{id}/role")
    public AccountResponse changeRole(@Parameter(hidden = true) @AuthenticationPrincipal AuthPrincipal principal,
                                      @PathVariable Long id,
                                      @Valid @RequestBody ChangeRoleRequest request) {
        return accountService.changeRole(principal, id, request.role());
    }

    @Operation(summary = "Hesabı söndür",
            description = "Hesabın tokenləri ləğv olunur. 404 (ERR-2710): hesab tapılmadı; 409 (ERR-2715): özünü söndürmək olmaz")
    @PatchMapping("/{id}/disable")
    public AccountResponse disable(@Parameter(hidden = true) @AuthenticationPrincipal AuthPrincipal principal,
                                   @PathVariable Long id) {
        return accountService.disable(principal, id);
    }

    @Operation(summary = "Hesabı aktiv et",
            description = "404 (ERR-2710): hesab tapılmadı")
    @PatchMapping("/{id}/enable")
    public AccountResponse enable(@PathVariable Long id) {
        return accountService.enable(id);
    }

    @Operation(summary = "Hesabın bütün tokenlərini ləğv et",
            description = "404 (ERR-2710): hesab tapılmadı")
    @PostMapping("/{id}/revoke-tokens")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeTokens(@PathVariable Long id) {
        accountService.revokeTokens(id);
    }
}
