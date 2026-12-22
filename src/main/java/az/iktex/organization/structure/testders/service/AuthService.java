package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.entity.Account;
import az.iktex.organization.structure.testders.entity.AuthToken;
import az.iktex.organization.structure.testders.entity.TokenBlacklist;
import az.iktex.organization.structure.testders.enums.ErrorCode;
import az.iktex.organization.structure.testders.enums.RevokeReason;
import az.iktex.organization.structure.testders.enums.Role;
import az.iktex.organization.structure.testders.enums.TokenType;
import az.iktex.organization.structure.testders.exception.AlreadyExistsException;
import az.iktex.organization.structure.testders.exception.ForbiddenException;
import az.iktex.organization.structure.testders.exception.InvalidRequestException;
import az.iktex.organization.structure.testders.exception.NotFoundException;
import az.iktex.organization.structure.testders.exception.UnauthorizedException;
import az.iktex.organization.structure.testders.mapper.AccountMapper;
import az.iktex.organization.structure.testders.repository.AccountRepository;
import az.iktex.organization.structure.testders.repository.AuthTokenRepository;
import az.iktex.organization.structure.testders.repository.TokenBlacklistRepository;
import az.iktex.organization.structure.testders.request.ChangePasswordRequest;
import az.iktex.organization.structure.testders.request.LoginRequest;
import az.iktex.organization.structure.testders.request.RefreshRequest;
import az.iktex.organization.structure.testders.request.RegisterRequest;
import az.iktex.organization.structure.testders.response.AccountResponse;
import az.iktex.organization.structure.testders.response.AuthResponse;
import az.iktex.organization.structure.testders.response.SessionResponse;
import az.iktex.organization.structure.testders.security.AuthPrincipal;
import az.iktex.organization.structure.testders.security.jwt.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final LoginAttemptService loginAttemptService;
    private final TokenService tokenService;
    private final TokenBlacklistService blacklistService;
    private final TokenBlacklistRepository blacklistRepository;
    private final AuthTokenRepository authTokenRepository;
    private final JwtService jwtService;

    @Transactional(propagation = Propagation.REQUIRED)
    public AccountResponse register(RegisterRequest request) {
        if (accountRepository.existsByUsername(request.username())) {
            throw new AlreadyExistsException(ErrorCode.ACCOUNT_USERNAME_EXISTS, request.username());
        }
        if (accountRepository.existsByEmail(request.email())) {
            throw new AlreadyExistsException(ErrorCode.ACCOUNT_EMAIL_EXISTS, request.email());
        }
        Account account = new Account();
        account.setUsername(request.username());
        account.setEmail(request.email());
        account.setPassword(passwordEncoder.encode(request.password()));
        // rolu client seçə bilməz
        account.setRole(Role.USER);
        account.setPasswordChangedAt(Instant.now());
        return accountMapper.toResponse(accountRepository.save(account));
    }

    // Burada ümumi tranzaksiya yoxdur: uğursuz cəhdin sayğacı exception-a baxmayaraq yazılmalıdır,
    // BCrypt işləyəndə də baza connection-u boş yerə tutulmasın
    public AuthResponse login(LoginRequest request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.login(), request.password()));
        } catch (BadCredentialsException e) {
            loginAttemptService.onFailure(request.login());
            throw e;
        }
        Account account = accountRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NotFoundException(ErrorCode.ACCOUNT_NOT_FOUND, authentication.getName()));
        loginAttemptService.onSuccess(account.getId());
        return tokenService.issuePair(account, UUID.randomUUID().toString());
    }

    // noRollbackFor: köhnə token təkrar gələndə revokeAll edib dərhal exception atırıq. Adi halda exception
    // tranzaksiyanı rollback edərdi və ləğvetmə bazaya yazılmazdı. REQUIRES_NEW əvəzinə bunu seçdim,
    // çünki ikinci connection lazım olmur və bütün iş bir tranzaksiyada qalır
    @Transactional(propagation = Propagation.REQUIRED, noRollbackFor = UnauthorizedException.class)
    public AuthResponse refresh(RefreshRequest request) {
        Claims claims = parseRefreshToken(request.refreshToken());
        AuthToken token = authTokenRepository.findByJtiForUpdate(claims.getId())
                .orElseThrow(() -> new UnauthorizedException(ErrorCode.AUTH_TOKEN_INVALID));
        Account account = token.getAccount();

        // səbəb lazım olduğu üçün cache-dən yox, bazadan oxunur
        Optional<TokenBlacklist> blacklisted = blacklistRepository.findByJti(token.getJti());
        if (blacklisted.isPresent()) {
            if (blacklisted.get().getReason() == RevokeReason.REFRESH_ROTATION) {
                blacklistService.revokeAll(account.getId(), RevokeReason.REFRESH_REUSE_DETECTED);
                throw new UnauthorizedException(ErrorCode.AUTH_REFRESH_REUSED);
            }
            throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_REVOKED);
        }
        if (!account.isEnabled()) {
            throw new ForbiddenException(ErrorCode.AUTH_ACCOUNT_DISABLED);
        }
        blacklistService.revokeSession(token.getSessionId(), RevokeReason.REFRESH_ROTATION);
        return tokenService.issuePair(account, token.getSessionId());
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void logout(AuthPrincipal principal) {
        blacklistService.revokeSession(principal.sessionId(), RevokeReason.LOGOUT);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void logoutAll(AuthPrincipal principal) {
        blacklistService.revokeAll(principal.accountId(), RevokeReason.LOGOUT_ALL);
    }

    @Transactional(readOnly = true)
    public AccountResponse getCurrentAccount(AuthPrincipal principal) {
        return accountMapper.toResponse(findAccount(principal.accountId()));
    }

    @Transactional(readOnly = true)
    public List<SessionResponse> getSessions(AuthPrincipal principal) {
        return authTokenRepository.findActive(principal.accountId(), TokenType.REFRESH, Instant.now()).stream()
                .map(token -> new SessionResponse(
                        token.getSessionId(),
                        // refresh-dən sonra token yenidir, giriş vaxtı isə sessiyanın ilk tokenidir
                        authTokenRepository.findLoginTime(token.getSessionId()),
                        token.getExpiresAt(),
                        token.getSessionId().equals(principal.sessionId())))
                .toList();
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void revokeSession(AuthPrincipal principal, String sessionId) {
        // başqasının sessiyası da "tapılmadı" kimi qayıdır, mövcud olduğunu bildirmirik
        boolean own = authTokenRepository.findAllBySessionIdAndRevokedFalse(sessionId).stream()
                .anyMatch(token -> token.getAccount().getId().equals(principal.accountId()));
        if (!own) {
            throw new NotFoundException(ErrorCode.SESSION_NOT_FOUND, sessionId);
        }
        blacklistService.revokeSession(sessionId, RevokeReason.SESSION_REVOKED);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void changePassword(AuthPrincipal principal, ChangePasswordRequest request) {
        Account account = findAccount(principal.accountId());
        if (!passwordEncoder.matches(request.oldPassword(), account.getPassword())) {
            throw new InvalidRequestException(ErrorCode.AUTH_OLD_PASSWORD_WRONG);
        }
        if (request.newPassword().equals(request.oldPassword())) {
            throw new InvalidRequestException(ErrorCode.AUTH_PASSWORD_SAME);
        }
        account.setPassword(passwordEncoder.encode(request.newPassword()));
        account.setPasswordChangedAt(Instant.now());
        blacklistService.revokeAll(account.getId(), RevokeReason.PASSWORD_CHANGED);
    }

    private Claims parseRefreshToken(String refreshToken) {
        Claims claims;
        try {
            claims = jwtService.parse(refreshToken);
        } catch (ExpiredJwtException e) {
            throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_EXPIRED);
        } catch (JwtException | IllegalArgumentException e) {
            throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_INVALID);
        }
        if (!TokenType.REFRESH.name().equals(claims.get(JwtService.CLAIM_TYPE, String.class))) {
            throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_TYPE_MISMATCH);
        }
        return claims;
    }

    private Account findAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.ACCOUNT_NOT_FOUND, id));
    }
}
