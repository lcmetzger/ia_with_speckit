package com.example.produtos.shared.util;

import com.github.f4b6a3.uuid.UuidCreator;

import java.util.UUID;

/**
 * Utilitário para geração de UUID v7.
 * 
 * UUID v7 é ordenável por tempo, facilitando indexação e performance.
 */
public class UuidGenerator {
    
    /**
     * Gera um novo UUID v7.
     * 
     * @return UUID v7 ordenável por tempo
     */
    public static UUID generate() {
        return UuidCreator.getTimeOrderedEpoch();
    }
}
