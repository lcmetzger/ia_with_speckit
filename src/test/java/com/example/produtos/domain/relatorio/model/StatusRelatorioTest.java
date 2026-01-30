package com.example.produtos.domain.relatorio.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitários para o enum StatusRelatorio.
 */
@DisplayName("StatusRelatorio Enum Tests")
class StatusRelatorioTest {
    
    @Test
    @DisplayName("Deve ter todos os valores esperados")
    void deveTerValoresEsperados() {
        // Then
        assertThat(StatusRelatorio.values()).containsExactlyInAnyOrder(
            StatusRelatorio.PENDENTE,
            StatusRelatorio.PROCESSANDO,
            StatusRelatorio.PRONTO,
            StatusRelatorio.EXPIRADO,
            StatusRelatorio.ERRO
        );
    }
    
    @Test
    @DisplayName("Deve ter valor PENDENTE")
    void deveTerValorPendente() {
        // Then
        assertThat(StatusRelatorio.PENDENTE).isNotNull();
        assertThat(StatusRelatorio.PENDENTE.name()).isEqualTo("PENDENTE");
    }
    
    @Test
    @DisplayName("Deve ter valor PROCESSANDO")
    void deveTerValorProcessando() {
        // Then
        assertThat(StatusRelatorio.PROCESSANDO).isNotNull();
        assertThat(StatusRelatorio.PROCESSANDO.name()).isEqualTo("PROCESSANDO");
    }
    
    @Test
    @DisplayName("Deve ter valor PRONTO")
    void deveTerValorPronto() {
        // Then
        assertThat(StatusRelatorio.PRONTO).isNotNull();
        assertThat(StatusRelatorio.PRONTO.name()).isEqualTo("PRONTO");
    }
    
    @Test
    @DisplayName("Deve ter valor EXPIRADO")
    void deveTerValorExpirado() {
        // Then
        assertThat(StatusRelatorio.EXPIRADO).isNotNull();
        assertThat(StatusRelatorio.EXPIRADO.name()).isEqualTo("EXPIRADO");
    }
    
    @Test
    @DisplayName("Deve ter valor ERRO")
    void deveTerValorErro() {
        // Then
        assertThat(StatusRelatorio.ERRO).isNotNull();
        assertThat(StatusRelatorio.ERRO.name()).isEqualTo("ERRO");
    }
}
