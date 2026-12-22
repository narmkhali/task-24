package az.iktex.organization.structure.testders.security;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

// ADMIN_PASSWORD boş qalsa, tətbiq açılmamalıdır
@Validated
@ConfigurationProperties(prefix = "app.security.admin")
public record AdminProperties(
        @NotBlank String username,
        @NotBlank String email,
        @NotBlank String password
) {

    @Override
    public String toString() {
        return "AdminProperties[username=" + username + ", email=" + email + ", password=***]";
    }
}
