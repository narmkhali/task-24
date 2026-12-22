package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.entity.AuthToken;
import az.iktex.organization.structure.testders.enums.RevokeReason;
import az.iktex.organization.structure.testders.repository.AuthTokenRepository;
import az.iktex.organization.structure.testders.repository.TokenBlacklistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TokenBlacklistService {

    private final AuthTokenRepository authTokenRepository;
    private final TokenBlacklistRepository blacklistRepository;
    private final BlacklistCache blacklistCache;

    public boolean isBlacklisted(String jti) {
        return blacklistCache.isBlacklisted(jti, blacklistRepository::existsByJti);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void blacklist(AuthToken token, RevokeReason reason) {
        if (token.isRevoked()) {
            return;
        }
        Instant now = Instant.now();
        token.setRevoked(true);
        token.setRevokedAt(now);
        token.setRevokeReason(reason);

        // müddəti keçmiş token onsuz da işləmir, blacklist-ə yazmağa ehtiyac yoxdur
        if (token.getExpiresAt().isBefore(now)) {
            return;
        }
        int inserted = blacklistRepository.insertIfAbsent(token.getJti(), token.getAccount().getId(),
                token.getTokenType().name(), reason.name(), token.getExpiresAt(), now);
        if (inserted == 0) {
            log.debug("Token is already blacklisted: jti={}", token.getJti());
        }
        blacklistCache.markBlacklisted(token.getJti());
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void revokeSession(String sessionId, RevokeReason reason) {
        revoke(authTokenRepository.findAllBySessionIdAndRevokedFalse(sessionId), reason);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void revokeAll(Long accountId, RevokeReason reason) {
        revoke(authTokenRepository.findAllByAccountIdAndRevokedFalse(accountId), reason);
    }

    private void revoke(List<AuthToken> tokens, RevokeReason reason) {
        tokens.forEach(token -> blacklist(token, reason));
    }
}
