package az.iktex.organization.structure.testders.repository;

import az.iktex.organization.structure.testders.entity.Account;
import az.iktex.organization.structure.testders.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByUsername(String username);

    Optional<Account> findByUsernameOrEmail(String username, String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);

    List<Account> findAllByRole(Role role);

    // Sayğac bazada artırılır ki, paralel cəhdlər bir-birinin üstünə yazmasın
    @Modifying
    @Query("""
            update Account a set a.failedLoginAttempts = a.failedLoginAttempts + 1
            where a.username = :login or a.email = :login
            """)
    int increaseFailedAttempts(@Param("login") String login);

    @Modifying
    @Query("""
            update Account a set a.lockedUntil = :until, a.failedLoginAttempts = 0
            where (a.username = :login or a.email = :login) and a.failedLoginAttempts >= :max
            """)
    int lockIfLimitReached(@Param("login") String login, @Param("max") int max, @Param("until") Instant until);

    @Modifying
    @Query("""
            update Account a set a.failedLoginAttempts = 0, a.lockedUntil = null
            where a.id = :id and (a.failedLoginAttempts > 0 or a.lockedUntil is not null)
            """)
    int resetFailedAttempts(@Param("id") Long id);
}
