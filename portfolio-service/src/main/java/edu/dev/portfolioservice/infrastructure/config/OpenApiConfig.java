package edu.dev.portfolioservice.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI portfolioOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Meridian Capital - Portfolio Service")
                        .version("1.0.0")
                        .description("""
                                Microsserviço responsável pela gestão
                                de carteiras de investimentos,
                                movimentações financeiras,
                                posições de ativos e cálculo
                                de patrimônio consolidado.
                                """)
                        .contact(new Contact()
                                .name("Eduardo César")
                                .url("https://github.com/edufulldev")
                        )
                );
    }
}
