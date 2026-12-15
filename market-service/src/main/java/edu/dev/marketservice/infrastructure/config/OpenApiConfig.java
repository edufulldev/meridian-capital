package edu.dev.marketservice.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI marketServiceOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Meridian Capital - Market Service")
                        .description(
                                """
                                Microsserviço responsável pelo gerenciamento
                                de ativos financeiros, registro de cotações,
                                histórico de preços e cálculo de variações
                                percentuais.

                                Tecnologias:
                                Java 21, Spring Boot, Oracle Database,
                                Redis, Flyway e MapStruct.

                                Projeto Meridian Capital.
                                Plataforma simulada de investimentos.
                                """
                        )
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Eduardo César")
                                .url("https://github.com/edufulldev")
                        )
                );
    }
}
