package az.iktex.organization.structure.testders.config;

import az.iktex.organization.structure.testders.enums.ErrorCode;
import az.iktex.organization.structure.testders.logging.TraceIdFilter;
import az.iktex.organization.structure.testders.response.ErrorResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;

import java.util.List;

@Configuration
public class OpenApiConfig {

    private static final String JSON = org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

    private static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI schoolOpenApi() {
        return new OpenAPI()
                .components(new Components().addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH))
                .info(new Info()
                        .title("School API")
                        .version("1.0")
                        .description("Tələbə, kurs, departament, işçi, müəllif, kitab və user API-si.\n\n" + errorCodeTable()));
    }

    @Bean
    public OpenApiCustomizer commonHeadersAndErrors() {
        return openApi -> {
            if (openApi.getComponents() == null) {
                openApi.setComponents(new Components());
            }
            // ErrorResponse heç bir controller-in return tipi deyil, ona görə sxemi əl ilə əlavə edirik
            ModelConverters.getInstance().read(ErrorResponse.class).forEach(openApi.getComponents()::addSchemas);

            openApi.getPaths().values().forEach(path -> path.readOperations().forEach(operation -> {
                addHeaders(operation);
                addErrorResponses(operation);
            }));
        };
    }

    private void addHeaders(Operation operation) {
        operation.addParametersItem(new HeaderParameter()
                .name(HttpHeaders.ACCEPT_LANGUAGE)
                .description("Mesajların dili")
                .required(false)
                .schema(new StringSchema()._enum(List.of("az", "eng", "rus"))._default("az")));
        operation.addParametersItem(new HeaderParameter()
                .name(TraceIdFilter.HEADER)
                .description("Sorğunun id-si: hərf, rəqəm və tire, 8-64 simvol. Göndərilməsə, server yaradır")
                .required(false)
                .schema(new StringSchema()));
    }

    private void addErrorResponses(Operation operation) {
        if (operation.getResponses() == null) {
            operation.setResponses(new ApiResponses());
        }
        operation.getResponses()
                .addApiResponse("400", errorResponse("Yanlış sorğu və ya validasiya xətası"))
                .addApiResponse("404", errorResponse("Tapılmadı"))
                .addApiResponse("409", errorResponse("Biznes qaydası və ya məlumat konflikti"))
                .addApiResponse("500", errorResponse("Gözlənilməz xəta"));
        if (isProtected(operation)) {
            operation.getResponses()
                    .addApiResponse("401", errorResponse("Token yoxdur və ya yararsızdır"))
                    .addApiResponse("403", errorResponse("Rol çatmır və ya hesab söndürülüb"));
        }
    }

    // Açıq endpoint-lərdə boş @SecurityRequirements() var, onda siyahı null yox, boş gəlir
    private boolean isProtected(Operation operation) {
        return operation.getSecurity() == null || !operation.getSecurity().isEmpty();
    }

    private ApiResponse errorResponse(String description) {
        Schema<?> schema = new Schema<>().$ref("#/components/schemas/ErrorResponse");
        return new ApiResponse()
                .description(description)
                .content(new Content().addMediaType(JSON, new MediaType().schema(schema)));
    }

    // Enum-a yeni kod əlavə olunanda cədvəl özü yenilənir
    private String errorCodeTable() {
        StringBuilder table = new StringBuilder("### Xəta kodları\n\n| Kod | HTTP | Ad |\n|---|---|---|\n");
        for (ErrorCode errorCode : ErrorCode.values()) {
            table.append("| ").append(errorCode.getCode())
                    .append(" | ").append(errorCode.getStatus().value())
                    .append(" | ").append(errorCode.name())
                    .append(" |\n");
        }
        return table.toString();
    }
}
