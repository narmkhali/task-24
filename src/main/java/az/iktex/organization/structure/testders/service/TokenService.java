package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.entity.Account;
import az.iktex.organization.structure.testders.entity.AuthToken;
import az.iktex.organization.structure.testders.enums.TokenType;
import az.iktex.organization.structure.testders.repository.AuthTokenRepository;
import az.iktex.organization.structure.testders.response.AuthResponse;
import az.iktex.organization.structure.testders.security.jwt.IssuedToken;
import az.iktex.organization.structure.testders.security.jwt.JwtProperties;
import az.iktex.organization.structure.testders.security.jwt.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TokenService {

    private static final String TOKEN_TYPE = "Bearer";

    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final AuthTokenRepository authTokenRepository;

    // Login və refresh token cütünü yalnız buradan alır, hər ikisi auth_tokens-ə yazılır
    @Transactional(propagation = Propagation.REQUIRED)
    public AuthResponse issuePair(Account account, String sessionId) {
        IssuedToken access = issue(account, TokenType.ACCESS, sessionId);
        IssuedToken refresh = issue(account, TokenType.REFRESH, sessionId);
        return new AuthResponse(TOKEN_TYPE,
                access.value(), jwtProperties.accessTokenTtl().toSeconds(),
                refresh.value(), jwtProperties.refreshTokenTtl().toSeconds());
    }

    private IssuedToken issue(Account account, TokenType type, String sessionId) {
        IssuedToken issued = jwtService.generate(account, type, sessionId);
        AuthToken token = new AuthToken();
        token.setJti(issued.jti());
        token.setSessionId(sessionId);
        token.setTokenType(type);
        token.setAccount(account);
        token.setIssuedAt(issued.issuedAt());
        token.setExpiresAt(issued.expiresAt());
        authTokenRepository.save(token);
        return issued;
    }
}
