package az.iktex.organization.structure.testders.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.util.function.Predicate;

// jti -> blacklist-dədirmi. TTL qısadır: başqa nüsxədə ləğv edilən token burada ən çox bu qədər işləyə bilər
@Component
public class BlacklistCache {

    private static final Duration TTL = Duration.ofMinutes(1);
    private static final int MAX_SIZE = 10_000;

    private final Cache<String, Boolean> cache = Caffeine.newBuilder()
            .expireAfterWrite(TTL)
            .maximumSize(MAX_SIZE)
            .build();

    public boolean isBlacklisted(String jti, Predicate<String> loader) {
        return cache.get(jti, loader::test);
    }

    // Commit-dən sonra yazılır: rollback olsa, etibarlı token səhvən ləğv edilmiş görünməsin
    public void markBlacklisted(String jti) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            cache.put(jti, true);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                cache.put(jti, true);
            }
        });
    }
}
