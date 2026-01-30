package com.example.produtos.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.hateoas.config.EnableHypermediaSupport;

/**
 * Configuração do Spring HATEOAS para suporte a REST nível 3.
 */
@Configuration
@EnableHypermediaSupport(type = EnableHypermediaSupport.HypermediaType.HAL)
public class HATEOASConfig {
    // Configuração básica - Spring HATEOAS funciona automaticamente
    // com @EnableHypermediaSupport
}
