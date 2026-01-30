package com.example.produtos.domain.relatorio.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitários para o enum FormatoRelatorio.
 */
@DisplayName("FormatoRelatorio Enum Tests")
class FormatoRelatorioTest {
    
    @Test
    @DisplayName("Deve ter valores CSV e PDF")
    void deveTerValoresEsperados() {
        // Then
        assertThat(FormatoRelatorio.values()).containsExactlyInAnyOrder(
            FormatoRelatorio.CSV,
            FormatoRelatorio.PDF
        );
    }
    
    @Test
    @DisplayName("Deve ter valor CSV")
    void deveTerValorCsv() {
        // Then
        assertThat(FormatoRelatorio.CSV).isNotNull();
        assertThat(FormatoRelatorio.CSV.name()).isEqualTo("CSV");
    }
    
    @Test
    @DisplayName("Deve ter valor PDF")
    void deveTerValorPdf() {
        // Then
        assertThat(FormatoRelatorio.PDF).isNotNull();
        assertThat(FormatoRelatorio.PDF.name()).isEqualTo("PDF");
    }
}
