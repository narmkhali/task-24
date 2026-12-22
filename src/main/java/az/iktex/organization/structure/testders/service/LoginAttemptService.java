package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration LOCK_TIME = Duration.ofMinutes(15);

    private final AccountRepository accountRepository;

    @Transactional(propagation = Propagation.REQUIRED)
    public void onFailure(String login) {
        accountRepository.increaseFailedAttempts(login);
        accountRepository.lockIfLimitReached(login, MAX_ATTEMPTS, Instant.now().plus(LOCK_TIME));
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void onSuccess(Long accountId) {
        accountRepository.resetFailedAttempts(accountId);
    }
}
