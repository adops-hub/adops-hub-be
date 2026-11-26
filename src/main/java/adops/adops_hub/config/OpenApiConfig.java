package adops.adops_hub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

    public static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI adOpsHubOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("AdOps Hub API")
                        .description("""
                                Back-end of AdOps Hub: a web panel for B2B agencies to manage Meta and Google \
                                ad campaigns for several clients in one place, with automatic rules, human \
                                approval for risky actions and a full audit log.""")
                        .version("v1")
                        .contact(new Contact()
                                .name("AdOps Hub Team")
                                .email("contact@adops-hub.example")))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT access token. Send it as: Authorization: Bearer <token>")));
    }
}