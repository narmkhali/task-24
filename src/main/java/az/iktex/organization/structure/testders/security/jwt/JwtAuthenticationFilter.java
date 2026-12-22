package az.iktex.organization.structure.testders.security.jwt;

import az.iktex.organization.structure.testders.entity.Account;
import az.iktex.organization.structure.testders.enums.ErrorCode;
import az.iktex.organization.structure.testders.enums.TokenType;
import az.iktex.organization.structure.testders.exception.BaseException;
import az.iktex.organization.structure.testders.exception.ForbiddenException;
import az.iktex.organization.structure.testders.exception.UnauthorizedException;
import az.iktex.organization.structure.testders.repository.AccountRepository;
import az.iktex.organization.structure.testders.security.AuthPrincipal;
import az.iktex.organization.structure.testders.service.TokenBlacklistService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.util.List;
import java.util.Set;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER = "Bearer ";
    private static final String MDC_USERNAME = "username";
    private static final String ROLE_PREFIX = "ROLE_";

    // Burada token lazım deyil. Client bitmiş access tokeni header-də göndərsə də, refresh işləməlidir
    private static final Set<String> TOKEN_FREE_PATHS =
            Set.of("/api/auth/register", "/api/auth/login", "/api/auth/refresh");

    private final JwtService jwtService;
    private final TokenBlacklistService blacklistService;
    private final AccountRepository accountRepository;
    private final HandlerExceptionResolver resolver;

    public JwtAuthenticationFilter(JwtService jwtService,
                                   TokenBlacklistService blacklistService,
                                   AccountRepository accountRepository,
                                   @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.jwtService = jwtService;
        this.blacklistService = blacklistService;
        this.accountRepository = accountRepository;
        this.resolver = resolver;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return TOKEN_FREE_PATHS.contains(request.getServletPath());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER)) {
            chain.doFilter(request, response);
            return;
        }

        try {
            Claims claims = jwtService.parse(header.substring(BEARER.length()));
            authenticate(claims);
            MDC.put(MDC_USERNAME, claims.getSubject());
        } catch (ExpiredJwtException e) {
            // JwtException-ın alt sinfidir, ona görə birinci tutulmalıdır
            fail(request, response, new UnauthorizedException(ErrorCode.AUTH_TOKEN_EXPIRED));
            return;
        } catch (JwtException | IllegalArgumentException e) {
            fail(request, response, new UnauthorizedException(ErrorCode.AUTH_TOKEN_INVALID));
            return;
        } catch (BaseException e) {
            fail(request, response, e);
            return;
        }

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_USERNAME);
        }
    }

    private void authenticate(Claims claims) {
        if (!TokenType.ACCESS.name().equals(claims.get(JwtService.CLAIM_TYPE, String.class))) {
            throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_TYPE_MISMATCH);
        }
        if (blacklistService.isBlacklisted(claims.getId())) {
            throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_REVOKED);
        }
        Account account = accountRepository.findByUsername(claims.getSubject())
                .filter(Account::isEnabled)
                .orElseThrow(() -> new ForbiddenException(ErrorCode.AUTH_ACCOUNT_DISABLED));

        // rol tokendən yox, bazadan götürülür: rol dəyişəndə dərhal təsir edir
        AuthPrincipal principal = new AuthPrincipal(account.getId(), account.getUsername(), account.getRole(),
                claims.getId(), claims.get(JwtService.CLAIM_SESSION_ID, String.class));
        List<SimpleGrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority(ROLE_PREFIX + account.getRole().name()));

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(principal, null, authorities));
        SecurityContextHolder.setContext(context);
    }

    // Filter-dəki exception @RestControllerAdvice-a özü çatmır, resolver onu GlobalExceptionHandler-ə ötürür
    private void fail(HttpServletRequest request, HttpServletResponse response, Exception ex) {
        SecurityContextHolder.clearContext();
        resolver.resolveException(request, response, null, ex);
    }
}
