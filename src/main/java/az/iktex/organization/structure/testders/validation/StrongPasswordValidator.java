package az.iktex.organization.structure.testders.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

    private static final Pattern STRONG = Pattern.compile("^(?=.*\\p{Lu})(?=.*\\p{Ll})(?=.*\\d).{8,}$");
    // BCrypt 72 baytdan uzun şifrəni qəbul etmir
    private static final int MAX_BYTES = 72;

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // boş dəyəri @NotBlank yoxlayır
        if (value == null || value.isBlank()) {
            return true;
        }
        return STRONG.matcher(value).matches()
                && value.getBytes(StandardCharsets.UTF_8).length <= MAX_BYTES;
    }
}
