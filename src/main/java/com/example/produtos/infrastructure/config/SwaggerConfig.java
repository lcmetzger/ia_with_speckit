package com.example.produtos.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração do SpringDoc OpenAPI (Swagger) para documentação da API.
 */
@Configuration
public class SwaggerConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("API CRUD de Produtos")
                .version("1.0.0")
                .description("API RESTful nível 3 (HATEOAS) para gerenciamento de produtos. " +
                    "Desenvolvida com Spring Boot e Java 21, seguindo Domain Driven Design (DDD) e princípios SOLID.")
                .contact(new Contact()
                    .name("Spring Boot Products API")
                    .email("exemplo@example.com")));
    }
}
