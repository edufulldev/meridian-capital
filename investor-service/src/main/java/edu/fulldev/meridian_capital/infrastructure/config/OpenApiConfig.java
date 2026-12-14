package edu.fulldev.meridian_capital.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI investorOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Meridian Capital - Investor Service")
                        .version("1.0.0")
                        .description("""
                                Microsserviço responsável pelo cadastro,
                                gerenciamento e perfil de risco dos investidores
                                da plataforma Meridian Capital.
                                """)
                        .contact(new Contact()
                                .name("Eduardo César")
                                .url("https://github.com/edufulldev")));
    }
}