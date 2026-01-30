package com.example.produtos.application.service;

import com.example.produtos.application.dto.RelatorioRequest;
import com.example.produtos.application.dto.RelatorioResponse;
import com.example.produtos.domain.produto.repository.ProdutoRepository;
import com.example.produtos.domain.relatorio.model.FormatoRelatorio;
import com.example.produtos.domain.relatorio.model.Relatorio;
import com.example.produtos.domain.relatorio.model.StatusRelatorio;
import com.example.produtos.domain.relatorio.repository.RelatorioRepository;
import com.example.produtos.shared.exception.RelatorioNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários para RelatorioApplicationService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RelatorioApplicationService Tests")
class RelatorioApplicationServiceTest {
    
    @Mock
    private RelatorioRepository relatorioRepository;
    
    @Mock
    private ProdutoRepository produtoRepository;
    
    private RelatorioApplicationService service;
    
    private UUID relatorioId;
    private Relatorio relatorio;
    
    // Método usado pelo JUnit via reflexão (@BeforeEach)
    // Este aviso do linter é um falso positivo conhecido
    @BeforeEach
    void setUp() {
        // Criar serviço manualmente com valores de teste
        service = new RelatorioApplicationService(
            relatorioRepository,
            produtoRepository,
            "reports",
            60,
            24
        );
        
        relatorioId = UUID.randomUUID();
        relatorio = new Relatorio();
        relatorio.setId(relatorioId);
        relatorio.setStatus(StatusRelatorio.PENDENTE);
        relatorio.setFormato(FormatoRelatorio.CSV);
        relatorio.setFiltroAtivo(true);
        relatorio.setDataSolicitacao(LocalDateTime.now());
    }
    
    @Test
    @DisplayName("Deve solicitar relatório com sucesso")
    void deveSolicitarRelatorioComSucesso() {
        // Given
        RelatorioRequest request = new RelatorioRequest();
        request.setAtivo(true);
        
        Relatorio relatorioSalvo = new Relatorio();
        relatorioSalvo.setId(relatorioId);
        relatorioSalvo.setStatus(StatusRelatorio.PENDENTE);
        relatorioSalvo.setFiltroAtivo(true);
        relatorioSalvo.setDataSolicitacao(LocalDateTime.now());
        
        // Usar thenAnswer para retornar uma cópia do objeto, evitando modificação pelo processamento assíncrono
        when(relatorioRepository.save(any(Relatorio.class))).thenAnswer(invocation -> {
            Relatorio r = invocation.getArgument(0);
            Relatorio copia = new Relatorio();
            copia.setId(r.getId() != null ? r.getId() : relatorioId);
            copia.setStatus(r.getStatus());
            copia.setFormato(r.getFormato() != null ? r.getFormato() : FormatoRelatorio.CSV);
            copia.setFiltroAtivo(r.getFiltroAtivo());
            copia.setDataSolicitacao(r.getDataSolicitacao());
            return copia;
        });
        
        // Mockar findById para quando o método assíncrono tentar buscar o relatório
        // Retornar sempre uma nova instância para evitar modificação
        // Usar any(UUID.class) para aceitar qualquer UUID gerado pelo serviço
        when(relatorioRepository.findById(any(UUID.class))).thenAnswer(invocation -> {
            UUID id = invocation.getArgument(0);
            Relatorio r = new Relatorio();
            r.setId(id);
            r.setStatus(StatusRelatorio.PENDENTE);
            r.setFormato(FormatoRelatorio.CSV);
            r.setFiltroAtivo(true);
            r.setDataSolicitacao(LocalDateTime.now());
            return Optional.of(r);
        });
        
        // Mockar produtos para evitar erro no processamento assíncrono
        when(produtoRepository.findByAtivo(any(Boolean.class), any(Pageable.class)))
            .thenReturn(new PageImpl<>(Objects.requireNonNull(java.util.Collections.emptyList())));
        
        // When
        RelatorioResponse response = service.solicitarRelatorio(request, FormatoRelatorio.CSV);
        
        // Then - verificar apenas o retorno imediato (antes do processamento assíncrono)
        assertThat(response).isNotNull();
        assertThat(response.getId()).isNotNull(); // ID é gerado pelo serviço
        assertThat(response.getStatus()).isEqualTo(StatusRelatorio.PENDENTE.name());
        assertThat(response.getFiltroAtivo()).isTrue();
        
        verify(relatorioRepository, org.mockito.Mockito.atLeastOnce()).save(any(Relatorio.class));
        // Nota: gerarRelatorioAsync é executado assincronamente e não pode ser facilmente mockado em testes unitários
        // O comportamento assíncrono é testado em testes de integração
    }
    
    @Test
    @DisplayName("Deve solicitar relatório sem filtro (todos os produtos)")
    void deveSolicitarRelatorioSemFiltro() {
        // Given
        RelatorioRequest request = new RelatorioRequest();
        request.setAtivo(null);
        
        // Usar thenAnswer para retornar uma cópia do objeto, evitando modificação pelo processamento assíncrono
        when(relatorioRepository.save(any(Relatorio.class))).thenAnswer(invocation -> {
            Relatorio r = invocation.getArgument(0);
            Relatorio copia = new Relatorio();
            copia.setId(r.getId() != null ? r.getId() : relatorioId);
            copia.setStatus(r.getStatus());
            copia.setFormato(r.getFormato() != null ? r.getFormato() : FormatoRelatorio.CSV);
            copia.setFiltroAtivo(r.getFiltroAtivo());
            copia.setDataSolicitacao(r.getDataSolicitacao());
            return copia;
        });
        
        // Mockar findById para quando o método assíncrono tentar buscar o relatório
        // Retornar sempre uma nova instância para evitar modificação
        // Usar any(UUID.class) para aceitar qualquer UUID gerado pelo serviço
        when(relatorioRepository.findById(any(UUID.class))).thenAnswer(invocation -> {
            UUID id = invocation.getArgument(0);
            Relatorio r = new Relatorio();
            r.setId(id);
            r.setStatus(StatusRelatorio.PENDENTE);
            r.setFormato(FormatoRelatorio.CSV);
            r.setFiltroAtivo(null);
            r.setDataSolicitacao(LocalDateTime.now());
            return Optional.of(r);
        });
        
        // Mockar produtos para evitar erro no processamento assíncrono
        when(produtoRepository.findAll()).thenReturn(java.util.Collections.emptyList());
        
        // When
        RelatorioResponse response = service.solicitarRelatorio(request, FormatoRelatorio.CSV);
        
        // Then - verificar apenas o retorno imediato (antes do processamento assíncrono)
        assertThat(response).isNotNull();
        assertThat(response.getFiltroAtivo()).isNull();
        
        verify(relatorioRepository, org.mockito.Mockito.atLeastOnce()).save(any(Relatorio.class));
        // Nota: gerarRelatorioAsync é executado assincronamente e não pode ser facilmente mockado em testes unitários
    }
    
    @Test
    @DisplayName("Deve buscar relatório por ID com sucesso")
    void deveBuscarRelatorioPorIdComSucesso() {
        // Given
        relatorio.setStatus(StatusRelatorio.PRONTO);
        relatorio.setDataConclusao(LocalDateTime.now());
        relatorio.setDataExpiracao(LocalDateTime.now().plusHours(24));
        
        when(relatorioRepository.findById(relatorioId)).thenReturn(Optional.of(relatorio));
        
        // When
        RelatorioResponse response = service.buscarPorId(relatorioId);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(relatorioId);
        assertThat(response.getStatus()).isEqualTo(StatusRelatorio.PRONTO.name());
        assertThat(response.getDataConclusao()).isNotNull();
        assertThat(response.getDataExpiracao()).isNotNull();
        
        verify(relatorioRepository).findById(relatorioId);
    }
    
    @Test
    @DisplayName("Deve lançar exceção quando relatório não encontrado")
    void deveLancarExcecaoQuandoRelatorioNaoEncontrado() {
        // Given
        UUID idInexistente = UUID.randomUUID();
        when(relatorioRepository.findById(idInexistente)).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> service.buscarPorId(idInexistente))
            .isInstanceOf(RelatorioNotFoundException.class)
            .hasMessageContaining("não encontrado");
        
        verify(relatorioRepository).findById(idInexistente);
    }
    
    @Test
    @DisplayName("Deve marcar relatório como expirado quando data de expiração passou")
    void deveMarcarRelatorioComoExpiradoQuandoDataExpiracaoPassou() {
        // Given
        relatorio.setStatus(StatusRelatorio.PRONTO);
        relatorio.setDataConclusao(LocalDateTime.now().minusHours(25));
        relatorio.setDataExpiracao(LocalDateTime.now().minusHours(1)); // Expirado
        
        when(relatorioRepository.findById(relatorioId)).thenReturn(Optional.of(relatorio));
        when(relatorioRepository.save(any(Relatorio.class))).thenReturn(relatorio);
        
        // When
        RelatorioResponse response = service.buscarPorId(relatorioId);
        
        // Then
        assertThat(response).isNotNull();
        verify(relatorioRepository).save(any(Relatorio.class));
        // Verificar que status foi atualizado para EXPIRADO
        assertThat(relatorio.getStatus()).isEqualTo(StatusRelatorio.EXPIRADO);
    }
    
    @Test
    @DisplayName("Deve verificar status de relatório")
    void deveVerificarStatusDeRelatorio() {
        // Given
        relatorio.setStatus(StatusRelatorio.PROCESSANDO);
        
        when(relatorioRepository.findById(relatorioId)).thenReturn(Optional.of(relatorio));
        
        // When
        RelatorioResponse response = service.verificarStatus(relatorioId);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(StatusRelatorio.PROCESSANDO.name());
        
        verify(relatorioRepository).findById(relatorioId);
    }
    
    @Test
    @DisplayName("Deve buscar relatório completo por ID")
    void deveBuscarRelatorioCompletoPorId() {
        // Given
        when(relatorioRepository.findById(relatorioId)).thenReturn(Optional.of(relatorio));
        
        // When
        Relatorio resultado = service.buscarRelatorioCompleto(relatorioId);
        
        // Then
        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(relatorioId);
        
        verify(relatorioRepository).findById(relatorioId);
    }
    
    @Test
    @DisplayName("Deve lançar exceção ao buscar relatório completo inexistente")
    void deveLancarExcecaoAoBuscarRelatorioCompletoInexistente() {
        // Given
        UUID idInexistente = UUID.randomUUID();
        when(relatorioRepository.findById(idInexistente)).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> service.buscarRelatorioCompleto(idInexistente))
            .isInstanceOf(RelatorioNotFoundException.class);
        
        verify(relatorioRepository).findById(idInexistente);
    }
    
    @Test
    @DisplayName("Deve converter Relatorio para RelatorioResponse corretamente")
    void deveConverterRelatorioParaRelatorioResponseCorretamente() {
        // Given
        LocalDateTime agora = LocalDateTime.now();
        relatorio.setStatus(StatusRelatorio.PRONTO);
        relatorio.setFiltroAtivo(false);
        relatorio.setDataSolicitacao(agora);
        relatorio.setDataConclusao(agora.plusSeconds(5));
        relatorio.setDataExpiracao(agora.plusHours(24));
        relatorio.setMensagemErro(null);
        
        when(relatorioRepository.findById(relatorioId)).thenReturn(Optional.of(relatorio));
        
        // When
        RelatorioResponse response = service.buscarPorId(relatorioId);
        
        // Then
        assertThat(response.getId()).isEqualTo(relatorioId);
        assertThat(response.getStatus()).isEqualTo(StatusRelatorio.PRONTO.name());
        assertThat(response.getFiltroAtivo()).isFalse();
        assertThat(response.getDataSolicitacao()).isEqualTo(agora);
        assertThat(response.getDataConclusao()).isEqualTo(agora.plusSeconds(5));
        assertThat(response.getDataExpiracao()).isEqualTo(agora.plusHours(24));
        assertThat(response.getMensagemErro()).isNull();
    }
}
