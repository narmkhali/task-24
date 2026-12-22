package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.entity.Account;
import az.iktex.organization.structure.testders.enums.ErrorCode;
import az.iktex.organization.structure.testders.enums.Role;
import az.iktex.organization.structure.testders.exception.AlreadyExistsException;
import az.iktex.organization.structure.testders.mapper.AccountMapper;
import az.iktex.organization.structure.testders.repository.AccountRepository;
import az.iktex.organization.structure.testders.request.RegisterRequest;
import az.iktex.organization.structure.testders.response.AccountResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final PasswordEncoder passwordEncoder;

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
}
