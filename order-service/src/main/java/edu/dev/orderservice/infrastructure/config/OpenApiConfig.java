package edu.dev.orderservice.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI orderOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Meridian Capital - Order Service")
                        .version("1.0.0")
                        .description(
                                "API de gerenciamento de ordens "
                                        + "financeiras, compra, venda, "
                                        + "liquidação e auditoria.")
                        .contact(new Contact()
                                .name("Eduardo César")
                                .url("https://github.com/edufulldev")));
    }
}