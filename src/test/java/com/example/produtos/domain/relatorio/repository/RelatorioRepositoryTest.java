package com.example.produtos.domain.relatorio.repository;

import com.example.produtos.domain.relatorio.model.Relatorio;
import com.example.produtos.domain.relatorio.model.StatusRelatorio;
import com.example.produtos.infrastructure.persistence.RelatorioJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de integração para RelatorioRepository.
 * 
 * Testa operações de persistência usando banco de dados em memória.
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("RelatorioRepository Tests")
class RelatorioRepositoryTest {
    
    @Autowired
    private RelatorioJpaRepository repository;
    
    private Relatorio relatorio;
    
    @BeforeEach
    void setUp() {
        relatorio = new Relatorio();
        relatorio.setStatus(StatusRelatorio.PENDENTE);
        relatorio.setFiltroAtivo(true);
        relatorio.setDataSolicitacao(LocalDateTime.now());
    }
    
    @Test
    @DisplayName("Deve salvar relatório com sucesso")
    void deveSalvarRelatorioComSucesso() {
        // When
        Relatorio salvo = repository.save(relatorio);
        
        // Then
        assertThat(salvo.getId()).isNotNull();
        assertThat(salvo.getStatus()).isEqualTo(StatusRelatorio.PENDENTE);
        assertThat(salvo.getFiltroAtivo()).isTrue();
        assertThat(salvo.getDataSolicitacao()).isNotNull();
    }
    
    @Test
    @DisplayName("Deve buscar relatório por ID")
    void deveBuscarRelatorioPorId() {
        // Given
        Relatorio salvo = repository.save(relatorio);
        UUID id = salvo.getId();
        
        // When
        Optional<Relatorio> encontrado = repository.findById(id);
        
        // Then
        assertThat(encontrado).isPresent();
        assertThat(encontrado.get().getId()).isEqualTo(id);
        assertThat(encontrado.get().getStatus()).isEqualTo(StatusRelatorio.PENDENTE);
    }
    
    @Test
    @DisplayName("Deve retornar Optional vazio quando relatório não encontrado")
    void deveRetornarOptionalVazioQuandoRelatorioNaoEncontrado() {
        // Given
        UUID idInexistente = UUID.randomUUID();
        
        // When
        Optional<Relatorio> encontrado = repository.findById(idInexistente);
        
        // Then
        assertThat(encontrado).isEmpty();
    }
    
    @Test
    @DisplayName("Deve atualizar relatório existente")
    void deveAtualizarRelatorioExistente() {
        // Given
        Relatorio salvo = repository.save(relatorio);
        UUID id = salvo.getId();
        
        // When
        salvo.setStatus(StatusRelatorio.PROCESSANDO);
        salvo.setDataConclusao(LocalDateTime.now());
        Relatorio atualizado = repository.save(salvo);
        
        // Then
        assertThat(atualizado.getId()).isEqualTo(id);
        assertThat(atualizado.getStatus()).isEqualTo(StatusRelatorio.PROCESSANDO);
        assertThat(atualizado.getDataConclusao()).isNotNull();
    }
    
    @Test
    @DisplayName("Deve buscar relatórios expirados para limpeza")
    void deveBuscarRelatoriosExpiradosParaLimpeza() {
        // Given
        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime dataExpiracaoPassada = agora.minusHours(1);
        
        // Criar relatório expirado
        Relatorio relatorioExpirado = new Relatorio();
        relatorioExpirado.setStatus(StatusRelatorio.PRONTO);
        relatorioExpirado.setDataConclusao(agora.minusHours(25));
        relatorioExpirado.setDataExpiracao(dataExpiracaoPassada);
        repository.save(relatorioExpirado);
        
        // Criar relatório não expirado
        Relatorio relatorioNaoExpirado = new Relatorio();
        relatorioNaoExpirado.setStatus(StatusRelatorio.PRONTO);
        relatorioNaoExpirado.setDataConclusao(agora);
        relatorioNaoExpirado.setDataExpiracao(agora.plusHours(24));
        repository.save(relatorioNaoExpirado);
        
        // When
        List<Relatorio> expirados = repository.findByStatusAndDataExpiracaoBefore(
            StatusRelatorio.PRONTO, agora);
        
        // Then
        assertThat(expirados).hasSize(1);
        assertThat(expirados.get(0).getId()).isEqualTo(relatorioExpirado.getId());
    }
    
    @Test
    @DisplayName("Deve deletar relatório")
    void deveDeletarRelatorio() {
        // Given
        Relatorio salvo = repository.save(relatorio);
        UUID id = salvo.getId();
        
        // When
        repository.delete(salvo);
        
        // Then
        Optional<Relatorio> encontrado = repository.findById(id);
        assertThat(encontrado).isEmpty();
    }
    
    @Test
    @DisplayName("Deve atualizar status do relatório")
    void deveAtualizarStatusDoRelatorio() {
        // Given
        Relatorio salvo = repository.save(relatorio);
        UUID id = salvo.getId();
        
        // When - Transição PENDENTE -> PROCESSANDO -> PRONTO
        salvo.setStatus(StatusRelatorio.PROCESSANDO);
        repository.save(salvo);
        
        salvo.setStatus(StatusRelatorio.PRONTO);
        salvo.setDataConclusao(LocalDateTime.now());
        salvo.setDataExpiracao(LocalDateTime.now().plusHours(24));
        Relatorio atualizado = repository.save(salvo);
        
        // Then
        assertThat(atualizado.getId()).isEqualTo(id);
        assertThat(atualizado.getStatus()).isEqualTo(StatusRelatorio.PRONTO);
        assertThat(atualizado.getDataConclusao()).isNotNull();
        assertThat(atualizado.getDataExpiracao()).isNotNull();
    }
}
