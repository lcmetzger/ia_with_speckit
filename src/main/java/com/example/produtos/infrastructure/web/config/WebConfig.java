package com.example.produtos.infrastructure.web.config;

import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.lang.NonNull;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuração web para customização de argumentos e validações.
 * 
 * Implementa paginação base-1 (página começa em 1) convertendo internamente
 * para base-0 (Spring Data usa base-0).
 * 
 * O Spring Boot já faz o binding JSON automaticamente usando Jackson.
 */
@Configuration
@EnableSpringDataWebSupport
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void addArgumentResolvers(@NonNull List<HandlerMethodArgumentResolver> resolvers) {
        PageableHandlerMethodArgumentResolver pageableResolver = new PageableHandlerMethodArgumentResolver();
        
        // Habilita parâmetros base-1 (página começa em 1, não em 0)
        // Spring Data converte automaticamente página 1 para índice 0 internamente
        pageableResolver.setOneIndexedParameters(true);
        
        // Limite máximo de 20 itens por página (conforme spec)
        pageableResolver.setMaxPageSize(20);
        
        // Ordenação padrão: nome ASC (alfabética A-Z)
        pageableResolver.setFallbackPageable(
            PageRequest.of(0, 20, Sort.by("nome").ascending())
        );
        
        resolvers.add(pageableResolver);
    }
}
