package com.example.produtos.integration;

import com.example.produtos.application.dto.RelatorioRequest;
import com.example.produtos.domain.produto.model.Produto;
import com.example.produtos.domain.produto.repository.ProdutoRepository;
import com.example.produtos.domain.relatorio.model.FormatoRelatorio;
import com.example.produtos.domain.relatorio.model.Relatorio;
import com.example.produtos.domain.relatorio.model.StatusRelatorio;
import com.example.produtos.domain.relatorio.repository.RelatorioRepository;
import com.example.produtos.infrastructure.persistence.RelatorioJpaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração para RelatorioController.
 * 
 * Testa o fluxo completo HTTP -> Controller -> Service -> Repository.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("RelatorioController Integration Tests")
class RelatorioControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private RelatorioRepository relatorioRepository;
    
    @Autowired
    private RelatorioJpaRepository relatorioJpaRepository;
    
    @Autowired
    private ProdutoRepository produtoRepository;
    
    @BeforeEach
    void setUp() throws Exception {
        relatorioJpaRepository.deleteAll();
        produtoRepository.deleteAll();
        
        // Limpar diretório de relatórios de teste
        Path reportsDir = Paths.get("reports");
        if (Files.exists(reportsDir)) {
            Files.walk(reportsDir)
                .filter(Files::isRegularFile)
                .forEach(path -> {
                    try {
                        Files.delete(path);
                    } catch (Exception e) {
                        // Ignorar erros de limpeza
                    }
                });
        }
    }
    
    @Test
    @DisplayName("T013: Deve solicitar geração de relatório via POST /api/produtos/relatorios")
    void deveSolicitarGeracaoDeRelatorioViaPost() throws Exception {
        // Given
        RelatorioRequest request = new RelatorioRequest();
        request.setAtivo(true);
        
        // Criar alguns produtos para o relatório
        Produto produto1 = criarProduto("Produto A", new BigDecimal("100.00"), true);
        Produto produto2 = criarProduto("Produto B", new BigDecimal("200.00"), true);
        produtoRepository.save(Objects.requireNonNull(produto1));
        produtoRepository.save(Objects.requireNonNull(produto2));
        
        // When & Then
        mockMvc.perform(post("/api/produtos/relatorios")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.status").value(Objects.requireNonNull(anyOf(
                is(StatusRelatorio.PENDENTE.name()),
                is(StatusRelatorio.PROCESSANDO.name())
            ))))
            .andExpect(jsonPath("$.filtroAtivo").value(true))
            .andExpect(jsonPath("$.dataSolicitacao").exists())
            .andExpect(jsonPath("$._links.self").exists())
            .andExpect(jsonPath("$._links.status").exists());
        
        // Aguardar processamento assíncrono
        Thread.sleep(2000);
        
        // Verificar que relatório foi criado no banco
        var relatorios = relatorioJpaRepository.findAll();
        assertThat(relatorios).hasSize(1);
    }
    
    @Test
    @DisplayName("T013: Deve solicitar relatório sem filtro (todos os produtos)")
    void deveSolicitarRelatorioSemFiltro() throws Exception {
        // Given
        RelatorioRequest request = new RelatorioRequest();
        // request.setAtivo(null) - sem filtro
        
        // Criar produtos ativos e inativos
        Produto ativo = criarProduto("Produto Ativo", new BigDecimal("100.00"), true);
        Produto inativo = criarProduto("Produto Inativo", new BigDecimal("200.00"), false);
        produtoRepository.save(ativo);
        produtoRepository.save(inativo);
        
        // When & Then
        mockMvc.perform(post("/api/produtos/relatorios")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.filtroAtivo").doesNotExist());
    }
    
    @Test
    @DisplayName("T013: Deve solicitar relatório com body vazio")
    void deveSolicitarRelatorioComBodyVazio() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/produtos/relatorios")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content("{}"))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.formato").value(FormatoRelatorio.CSV.name()));
    }
    
    @Test
    @DisplayName("T027: Deve solicitar relatório em formato CSV via query parameter")
    void deveSolicitarRelatorioFormatoCsv() throws Exception {
        // Given
        RelatorioRequest request = new RelatorioRequest();
        request.setAtivo(true);
        
        // When & Then
        mockMvc.perform(post("/api/produtos/relatorios?formato=csv")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.formato").value(FormatoRelatorio.CSV.name()));
    }
    
    @Test
    @DisplayName("T027: Deve solicitar relatório em formato PDF via query parameter")
    void deveSolicitarRelatorioFormatoPdf() throws Exception {
        // Given
        RelatorioRequest request = new RelatorioRequest();
        request.setAtivo(true);
        
        // When & Then
        mockMvc.perform(post("/api/produtos/relatorios?formato=pdf")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.formato").value(FormatoRelatorio.PDF.name()));
    }
    
    @Test
    @DisplayName("T027: Deve aceitar formato case-insensitive (CSV)")
    void deveAceitarFormatoCaseInsensitiveCsv() throws Exception {
        // Given
        RelatorioRequest request = new RelatorioRequest();
        
        // When & Then
        mockMvc.perform(post("/api/produtos/relatorios?formato=CSV")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.formato").value(FormatoRelatorio.CSV.name()));
    }
    
    @Test
    @DisplayName("T027: Deve aceitar formato case-insensitive (PDF)")
    void deveAceitarFormatoCaseInsensitivePdf() throws Exception {
        // Given
        RelatorioRequest request = new RelatorioRequest();
        
        // When & Then
        mockMvc.perform(post("/api/produtos/relatorios?formato=PDF")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.formato").value(FormatoRelatorio.PDF.name()));
    }
    
    @Test
    @DisplayName("T027: Deve usar CSV como padrão quando formato não especificado")
    void deveUsarCsvComoPadraoQuandoFormatoNaoEspecificado() throws Exception {
        // Given
        RelatorioRequest request = new RelatorioRequest();
        
        // When & Then
        mockMvc.perform(post("/api/produtos/relatorios")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.formato").value(FormatoRelatorio.CSV.name()));
    }
    
    @Test
    @DisplayName("T027: Deve retornar 400 quando formato inválido")
    void deveRetornar400QuandoFormatoInvalido() throws Exception {
        // Given
        RelatorioRequest request = new RelatorioRequest();
        
        // When & Then
        mockMvc.perform(post("/api/produtos/relatorios?formato=xml")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .content(Objects.requireNonNull(objectMapper.writeValueAsString(request))))
            .andExpect(status().isBadRequest());
    }
    
    @Test
    @DisplayName("T031: Deve baixar relatório CSV quando status PRONTO")
    void deveBaixarRelatorioCsvQuandoStatusPronto() throws Exception {
        // Given - Criar relatório pronto com arquivo CSV
        Produto produto = criarProduto("Produto Teste", new BigDecimal("150.00"), true);
        produtoRepository.save(Objects.requireNonNull(produto));
        
        Relatorio relatorio = new Relatorio();
        relatorio.setStatus(StatusRelatorio.PRONTO);
        relatorio.setFormato(FormatoRelatorio.CSV);
        relatorio.setFiltroAtivo(true);
        relatorio.setDataSolicitacao(LocalDateTime.now());
        relatorio.setDataConclusao(LocalDateTime.now());
        relatorio.setDataExpiracao(LocalDateTime.now().plusHours(24));
        
        // Criar arquivo CSV
        Path reportsDir = Paths.get("reports");
        Files.createDirectories(reportsDir);
        Path csvFile = reportsDir.resolve("relatorio-produtos-" + relatorio.getId() + ".csv");
        Files.write(csvFile, "id,nome,descricao,preco,quantidadeEstoque,ativo,dataCriacao,dataAtualizacao\n".getBytes());
        relatorio.setCaminhoArquivo(csvFile.toString());
        
        Relatorio salvo = relatorioRepository.save(relatorio);
        
        // When & Then
        mockMvc.perform(get("/api/produtos/relatorios/{id}/download", salvo.getId()))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", Objects.requireNonNull(containsString("text/csv"))))
            .andExpect(header().string("Content-Disposition", Objects.requireNonNull(containsString("attachment"))))
            .andExpect(header().string("Content-Disposition", Objects.requireNonNull(containsString("relatorio-produtos-" + salvo.getId() + ".csv"))));
    }
    
    @Test
    @DisplayName("T032: Deve baixar relatório PDF quando status PRONTO")
    void deveBaixarRelatorioPdfQuandoStatusPronto() throws Exception {
        // Given - Criar relatório pronto com arquivo PDF
        Produto produto = criarProduto("Produto Teste", new BigDecimal("150.00"), true);
        produtoRepository.save(Objects.requireNonNull(produto));
        
        Relatorio relatorio = new Relatorio();
        relatorio.setStatus(StatusRelatorio.PRONTO);
        relatorio.setFormato(FormatoRelatorio.PDF);
        relatorio.setFiltroAtivo(true);
        relatorio.setDataSolicitacao(LocalDateTime.now());
        relatorio.setDataConclusao(LocalDateTime.now());
        relatorio.setDataExpiracao(LocalDateTime.now().plusHours(24));
        
        // Criar arquivo PDF (simulado - apenas verificar que existe)
        Path reportsDir = Paths.get("reports");
        Files.createDirectories(reportsDir);
        Path pdfFile = reportsDir.resolve("relatorio-produtos-" + relatorio.getId() + ".pdf");
        Files.write(pdfFile, "PDF content".getBytes());
        relatorio.setCaminhoArquivo(pdfFile.toString());
        
        Relatorio salvo = relatorioRepository.save(relatorio);
        
        // When & Then
        mockMvc.perform(get("/api/produtos/relatorios/{id}/download", salvo.getId()))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", Objects.requireNonNull(containsString("application/pdf"))))
            .andExpect(header().string("Content-Disposition", Objects.requireNonNull(containsString("attachment"))))
            .andExpect(header().string("Content-Disposition", Objects.requireNonNull(containsString("relatorio-produtos-" + salvo.getId() + ".pdf"))));
    }
    
    @Test
    @DisplayName("T033: Deve retornar 202 quando relatório ainda PROCESSANDO")
    void deveRetornar202QuandoRelatorioAindaProcessando() throws Exception {
        // Given - Criar relatório em processamento
        Relatorio relatorio = new Relatorio();
        relatorio.setStatus(StatusRelatorio.PROCESSANDO);
        relatorio.setFormato(FormatoRelatorio.CSV);
        relatorio.setFiltroAtivo(true);
        relatorio.setDataSolicitacao(LocalDateTime.now());
        Relatorio salvo = relatorioRepository.save(relatorio);
        
        // When & Then
        mockMvc.perform(get("/api/produtos/relatorios/{id}/download", salvo.getId()))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.id").value(salvo.getId().toString()))
            .andExpect(jsonPath("$.status").value(StatusRelatorio.PROCESSANDO.name()))
            .andExpect(jsonPath("$._links.status").exists());
    }
    
    @Test
    @DisplayName("T034: Deve retornar 404 quando relatório não existe")
    void deveRetornar404QuandoRelatorioNaoExiste() throws Exception {
        // Given
        UUID idInexistente = UUID.randomUUID();
        
        // When & Then
        mockMvc.perform(get("/api/produtos/relatorios/{id}/download", idInexistente))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.detail").value(Objects.requireNonNull(containsString("não encontrado"))));
    }
    
    @Test
    @DisplayName("T035: Deve retornar 404 quando relatório expirado")
    void deveRetornar404QuandoRelatorioExpirado() throws Exception {
        // Given - Criar relatório expirado
        Relatorio relatorio = new Relatorio();
        relatorio.setStatus(StatusRelatorio.PRONTO);
        relatorio.setFormato(FormatoRelatorio.CSV);
        relatorio.setFiltroAtivo(true);
        relatorio.setDataSolicitacao(LocalDateTime.now().minusHours(25));
        relatorio.setDataConclusao(LocalDateTime.now().minusHours(25));
        relatorio.setDataExpiracao(LocalDateTime.now().minusHours(1)); // Expirado
        Relatorio salvo = relatorioRepository.save(relatorio);
        
        // When & Then
        mockMvc.perform(get("/api/produtos/relatorios/{id}/download", salvo.getId()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.detail").value(Objects.requireNonNull(containsString("expirado"))));
    }
    
    @Test
    @DisplayName("T036: Deve verificar status de relatório via GET /api/produtos/relatorios/{id}/status")
    void deveVerificarStatusDeRelatorio() throws Exception {
        // Given - Criar relatório
        Relatorio relatorio = new Relatorio();
        relatorio.setStatus(StatusRelatorio.PROCESSANDO);
        relatorio.setFormato(FormatoRelatorio.CSV);
        relatorio.setFiltroAtivo(true);
        relatorio.setDataSolicitacao(LocalDateTime.now());
        Relatorio salvo = relatorioRepository.save(relatorio);
        
        // When & Then
        mockMvc.perform(get("/api/produtos/relatorios/{id}/status", salvo.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(salvo.getId().toString()))
            .andExpect(jsonPath("$.status").value(StatusRelatorio.PROCESSANDO.name()))
            .andExpect(jsonPath("$.formato").exists())
            .andExpect(jsonPath("$.filtroAtivo").value(true))
            .andExpect(jsonPath("$.dataSolicitacao").exists())
            .andExpect(jsonPath("$._links.self").exists())
            .andExpect(jsonPath("$._links.status").exists());
    }
    
    @Test
    @DisplayName("T036: Deve retornar 404 ao verificar status de relatório inexistente")
    void deveRetornar404AoVerificarStatusDeRelatorioInexistente() throws Exception {
        // Given
        UUID idInexistente = UUID.randomUUID();
        
        // When & Then
        mockMvc.perform(get("/api/produtos/relatorios/{id}/status", idInexistente))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.detail").value(Objects.requireNonNull(containsString("não encontrado"))));
    }
    
    @Test
    @DisplayName("Deve incluir link de download quando relatório está PRONTO")
    void deveIncluirLinkDeDownloadQuandoRelatorioEstaPronto() throws Exception {
        // Given - Criar relatório pronto
        Relatorio relatorio = new Relatorio();
        relatorio.setStatus(StatusRelatorio.PRONTO);
        relatorio.setFormato(FormatoRelatorio.CSV);
        relatorio.setFiltroAtivo(true);
        relatorio.setDataSolicitacao(LocalDateTime.now());
        relatorio.setDataConclusao(LocalDateTime.now());
        relatorio.setDataExpiracao(LocalDateTime.now().plusHours(24));
        Relatorio salvo = relatorioRepository.save(relatorio);
        
        // When & Then
        mockMvc.perform(get("/api/produtos/relatorios/{id}/status", salvo.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$._links.download").exists());
    }
    
    @Test
    @DisplayName("Não deve incluir link de download quando relatório não está PRONTO")
    void naoDeveIncluirLinkDeDownloadQuandoRelatorioNaoEstaPronto() throws Exception {
        // Given - Criar relatório em processamento
        Relatorio relatorio = new Relatorio();
        relatorio.setStatus(StatusRelatorio.PROCESSANDO);
        relatorio.setFormato(FormatoRelatorio.CSV);
        relatorio.setFiltroAtivo(true);
        relatorio.setDataSolicitacao(LocalDateTime.now());
        Relatorio salvo = relatorioRepository.save(relatorio);
        
        // When & Then
        mockMvc.perform(get("/api/produtos/relatorios/{id}/status", salvo.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$._links.download").doesNotExist());
    }
    
    // Métodos auxiliares
    
    private Produto criarProduto(String nome, BigDecimal preco, boolean ativo) {
        Produto produto = new Produto();
        produto.setNome(nome);
        produto.setPreco(preco);
        produto.setQuantidadeEstoque(10);
        produto.setAtivo(ativo);
        produto.setDataCriacao(LocalDateTime.now());
        produto.setDataAtualizacao(LocalDateTime.now());
        return produto;
    }
}
