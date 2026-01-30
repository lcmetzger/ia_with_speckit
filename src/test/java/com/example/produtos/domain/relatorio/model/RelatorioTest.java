package com.example.produtos.domain.relatorio.model;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes unitários para a entidade Relatorio.
 * 
 * Testa validações de domínio e regras de negócio.
 */
@DisplayName("Relatorio Entity Tests")
class RelatorioTest {
    
    @Test
    @DisplayName("Deve criar relatório válido com status PENDENTE e formato CSV por padrão")
    void deveCriarRelatorioValido() {
        // Given & When
        Relatorio relatorio = new Relatorio();
        relatorio.setFiltroAtivo(true);
        
        // Then
        assertThat(relatorio.getId()).isNotNull();
        assertThat(relatorio.getStatus()).isEqualTo(StatusRelatorio.PENDENTE);
        assertThat(relatorio.getFormato()).isEqualTo(FormatoRelatorio.CSV);
        assertThat(relatorio.getFiltroAtivo()).isTrue();
    }
    
    @Test
    @DisplayName("Deve permitir definir formato PDF")
    void devePermitirDefinirFormatoPdf() {
        // Given
        Relatorio relatorio = new Relatorio();
        
        // When
        relatorio.setFormato(FormatoRelatorio.PDF);
        
        // Then
        assertThat(relatorio.getFormato()).isEqualTo(FormatoRelatorio.PDF);
    }
    
    @Test
    @DisplayName("Deve permitir transição de status PENDENTE para PROCESSANDO")
    void devePermitirTransicaoParaProcessando() {
        // Given
        Relatorio relatorio = new Relatorio();
        
        // When
        relatorio.setStatus(StatusRelatorio.PROCESSANDO);
        
        // Then
        assertThat(relatorio.getStatus()).isEqualTo(StatusRelatorio.PROCESSANDO);
    }
    
    @Test
    @DisplayName("Deve permitir transição de status PROCESSANDO para PRONTO")
    void devePermitirTransicaoParaPronto() {
        // Given
        Relatorio relatorio = new Relatorio();
        relatorio.setStatus(StatusRelatorio.PROCESSANDO);
        LocalDateTime agora = LocalDateTime.now();
        
        // When
        relatorio.setStatus(StatusRelatorio.PRONTO);
        relatorio.setDataConclusao(agora);
        relatorio.setDataExpiracao(agora.plusHours(24));
        relatorio.setCaminhoArquivo("reports/relatorio-produtos-" + relatorio.getId() + ".csv");
        
        // Then
        assertThat(relatorio.getStatus()).isEqualTo(StatusRelatorio.PRONTO);
        assertThat(relatorio.getDataConclusao()).isNotNull();
        assertThat(relatorio.getDataExpiracao()).isNotNull();
        assertThat(relatorio.getCaminhoArquivo()).isNotNull();
    }
    
    @Test
    @DisplayName("Deve permitir transição de status PROCESSANDO para ERRO")
    void devePermitirTransicaoParaErro() {
        // Given
        Relatorio relatorio = new Relatorio();
        relatorio.setStatus(StatusRelatorio.PROCESSANDO);
        
        // When
        relatorio.setStatus(StatusRelatorio.ERRO);
        relatorio.setMensagemErro("Timeout excedido após 60 segundos");
        
        // Then
        assertThat(relatorio.getStatus()).isEqualTo(StatusRelatorio.ERRO);
        assertThat(relatorio.getMensagemErro()).isEqualTo("Timeout excedido após 60 segundos");
    }
    
    @Test
    @DisplayName("Deve permitir filtro ativo null (todos os produtos)")
    void devePermitirFiltroAtivoNull() {
        // Given & When
        Relatorio relatorio = new Relatorio();
        relatorio.setFiltroAtivo(null);
        
        // Then
        assertThat(relatorio.getFiltroAtivo()).isNull();
    }
}
