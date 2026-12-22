package az.iktex.organization.structure.testders.security.jwt;

import az.iktex.organization.structure.testders.entity.Account;
import az.iktex.organization.structure.testders.enums.TokenType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    public static final String CLAIM_SESSION_ID = "sid";
    public static final String CLAIM_TYPE = "type";
    public static final String CLAIM_ROLE = "role";

    private final JwtProperties properties;
    private final SecretKey key;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(properties.secret()));
    }

    // JWT imzalanır, amma şifrələnmir: şifrə, email kimi məlumat yazmaq olmaz
    public IssuedToken generate(Account account, TokenType type, String sessionId) {
        Instant now = Instant.now();
        Duration ttl = type == TokenType.ACCESS ? properties.accessTokenTtl() : properties.refreshTokenTtl();
        Instant expiresAt = now.plus(ttl);
        String jti = UUID.randomUUID().toString();

        JwtBuilder builder = Jwts.builder()
                .issuer(properties.issuer())
                .subject(account.getUsername())
                .id(jti)
                .claim(CLAIM_SESSION_ID, sessionId)
                .claim(CLAIM_TYPE, type.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt));
        if (type == TokenType.ACCESS) {
            builder.claim(CLAIM_ROLE, account.getRole().name());
        }
        return new IssuedToken(builder.signWith(key).compact(), jti, type, now, expiresAt);
    }

    // İmza, issuer və müddəti yoxlayır, səhvdirsə jjwt-nin öz exception-ını atır
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .requireIssuer(properties.issuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
