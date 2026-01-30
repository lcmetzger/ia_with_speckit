package com.example.produtos.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configuração para processamento assíncrono usando Spring @Async.
 * 
 * Permite processamento em background de operações como geração de relatórios CSV.
 */
@Configuration
@EnableAsync
public class AsyncConfig {
    
    /**
     * Executor para processamento assíncrono de relatórios.
     * 
     * @return Executor configurado com pool de threads
     */
    @Bean(name = "relatorioExecutor")
    public Executor relatorioExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("relatorio-async-");
        executor.initialize();
        return executor;
    }
}
