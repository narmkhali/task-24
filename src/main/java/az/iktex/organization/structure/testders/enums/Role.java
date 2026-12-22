package az.iktex.organization.structure.testders.enums;

import az.iktex.organization.structure.testders.exception.InvalidRequestException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum Role {
    ADMIN(1),
    MANAGER(2),
    USER(3);

    private final Integer dbCode;

    public static Role findByDbCode(Integer dbCode) {
        return Arrays.stream(values())
                .filter(role -> role.dbCode.equals(dbCode))
                .findFirst()
                .orElseThrow(() -> new InvalidRequestException(ErrorCode.ROLE_CODE_INVALID, dbCode));
    }
}
