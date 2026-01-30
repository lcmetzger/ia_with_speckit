package com.example.produtos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Classe principal da aplicação Spring Boot.
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableScheduling
public class ProdutosApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(ProdutosApplication.class, args);
    }
}
