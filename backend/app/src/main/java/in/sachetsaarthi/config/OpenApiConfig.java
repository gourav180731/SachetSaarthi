package in.sachetsaarthi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger configuration for the SachetSaarthi backend API.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI sachetSaarthiOpenApi() {
        return new OpenAPI().info(new Info()
                .title("SachetSaarthi API")
                .description("AI-Powered Voice-First Conversational Emergency Assistance System — backend API. "
                        + "SachetSaarthi is a complementary citizen-assistance layer, not a replacement for "
                        + "official alert infrastructure.")
                .version("v1")
                .contact(new Contact().name("SachetSaarthi Project"))
                .license(new License().name("Pending institutional review")));
    }
}
