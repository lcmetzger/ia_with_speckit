package com.example.produtos.application.service;

import com.example.produtos.application.dto.RelatorioRequest;
import com.example.produtos.application.dto.RelatorioResponse;
import com.example.produtos.domain.produto.model.Produto;
import com.example.produtos.domain.produto.repository.ProdutoRepository;
import com.example.produtos.domain.relatorio.model.FormatoRelatorio;
import com.example.produtos.domain.relatorio.model.Relatorio;
import com.example.produtos.domain.relatorio.model.StatusRelatorio;
import com.example.produtos.domain.relatorio.repository.RelatorioRepository;
import com.example.produtos.shared.exception.RelatorioNotFoundException;
import com.example.produtos.shared.util.CsvGenerator;
import com.example.produtos.shared.util.PdfGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Serviço de aplicação para operações com Relatórios.
 * 
 * Coordena operações de domínio e orquestra geração assíncrona de relatórios CSV ou PDF.
 */
@Service
@Transactional
public class RelatorioApplicationService {
    
    private static final Logger logger = LoggerFactory.getLogger(RelatorioApplicationService.class);
    
    private final RelatorioRepository relatorioRepository;
    private final ProdutoRepository produtoRepository;
    private final String diretorioRelatorios;
    private final int timeoutSegundos;
    private final int expiracaoHoras;
    
    public RelatorioApplicationService(
            RelatorioRepository relatorioRepository,
            ProdutoRepository produtoRepository,
            @Value("${relatorios.diretorio:reports}") String diretorioRelatorios,
            @Value("${relatorios.timeout-segundos:60}") int timeoutSegundos,
            @Value("${relatorios.expiracao-horas:24}") int expiracaoHoras) {
        this.relatorioRepository = relatorioRepository;
        this.produtoRepository = produtoRepository;
        this.diretorioRelatorios = diretorioRelatorios;
        this.timeoutSegundos = timeoutSegundos;
        this.expiracaoHoras = expiracaoHoras;
    }
    
    /**
     * Solicita geração de relatório de produtos.
     * 
     * @param request DTO com filtros opcionais
     * @param formato Formato do relatório (CSV ou PDF, padrão CSV)
     * @return RelatorioResponse com ID do relatório e status inicial
     */
    public RelatorioResponse solicitarRelatorio(RelatorioRequest request, FormatoRelatorio formato) {
        logger.debug("Solicitando geração de relatório com filtro ativo: {}, formato: {}", 
            request.getAtivo(), formato);
        
        // Criar entidade de domínio
        Relatorio relatorio = new Relatorio();
        relatorio.setStatus(StatusRelatorio.PENDENTE);
        relatorio.setFormato(formato != null ? formato : FormatoRelatorio.CSV);
        relatorio.setFiltroAtivo(request.getAtivo());
        
        // Persistir
        Relatorio salvo = relatorioRepository.save(relatorio);
        
        // Log estruturado JSONL para auditoria (NFR-003)
        logger.info("{{\"timestamp\":\"{}\",\"level\":\"INFO\",\"relatorioId\":\"{}\",\"action\":\"SOLICITAR_RELATORIO\",\"status\":\"PENDENTE\",\"formato\":\"{}\",\"filtroAtivo\":{}}}",
            java.time.Instant.now().toString(),
            salvo.getId(),
            salvo.getFormato(),
            salvo.getFiltroAtivo());
        
        // Iniciar processamento assíncrono APÓS commit da transação
        UUID relatorioId = salvo.getId();
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            // Se há transação ativa, aguardar commit antes de iniciar processamento assíncrono
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    gerarRelatorioAsync(relatorioId);
                }
            });
        } else {
            // Se não há transação, iniciar imediatamente
            gerarRelatorioAsync(relatorioId);
        }
        
        // Converter para DTO de resposta
        return toResponse(salvo);
    }
    
    /**
     * Gera relatório CSV ou PDF de forma assíncrona.
     * 
     * @param relatorioId ID do relatório a ser gerado
     */
    @Async("relatorioExecutor")
    @Transactional
    public void gerarRelatorioAsync(UUID relatorioId) {
        logger.debug("Iniciando geração assíncrona do relatório: {}", relatorioId);
        
        try {
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                processarRelatorio(relatorioId);
            });
            
            // Aguardar com timeout
            future.get(timeoutSegundos, TimeUnit.SECONDS);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Geração de relatório {} interrompida: {}", relatorioId, e.getMessage(), e);
            marcarRelatorioComErro(relatorioId, "Geração de relatório interrompida: " + e.getMessage());
        } catch (ExecutionException e) {
            logger.error("Erro ao executar geração de relatório {}: {}", relatorioId, e.getMessage(), e);
            marcarRelatorioComErro(relatorioId, "Erro ao gerar relatório: " + e.getMessage());
        } catch (TimeoutException e) {
            logger.error("Timeout ao gerar relatório {} após {} segundos", relatorioId, timeoutSegundos, e);
            marcarRelatorioComErro(relatorioId, "Timeout ao gerar relatório após " + timeoutSegundos + " segundos");
        }
    }
    
    private void processarRelatorio(UUID relatorioId) {
        Relatorio relatorio = relatorioRepository.findById(relatorioId)
            .orElseThrow(() -> new RuntimeException("Relatório não encontrado: " + relatorioId));
        
        // Atualizar status para PROCESSANDO
        relatorio.setStatus(StatusRelatorio.PROCESSANDO);
        relatorioRepository.save(relatorio);
        
        try {
            // Buscar produtos com filtro
            List<Produto> produtos = buscarProdutos(relatorio.getFiltroAtivo());
            
            // Gerar arquivo CSV ou PDF baseado no formato
            Path caminhoArquivo;
            if (relatorio.getFormato() == FormatoRelatorio.PDF) {
                caminhoArquivo = Paths.get(diretorioRelatorios, 
                    "relatorio-produtos-" + relatorioId + ".pdf");
                PdfGenerator.gerarPdf(produtos, caminhoArquivo);
            } else {
                caminhoArquivo = Paths.get(diretorioRelatorios, 
                    "relatorio-produtos-" + relatorioId + ".csv");
                CsvGenerator.gerarCsv(produtos, caminhoArquivo);
            }
            
            // Atualizar relatório com sucesso
            LocalDateTime agora = LocalDateTime.now();
            relatorio.setStatus(StatusRelatorio.PRONTO);
            relatorio.setDataConclusao(agora);
            relatorio.setDataExpiracao(agora.plusHours(expiracaoHoras));
            relatorio.setCaminhoArquivo(caminhoArquivo.toString());
            relatorioRepository.save(relatorio);
            
            logger.info("Relatório {} gerado com sucesso em formato {}. Total de produtos: {}", 
                relatorioId, relatorio.getFormato(), produtos.size());
            
            // Log estruturado JSONL para auditoria (NFR-003)
            logger.info("{{\"timestamp\":\"{}\",\"level\":\"INFO\",\"relatorioId\":\"{}\",\"action\":\"GERAR_RELATORIO\",\"status\":\"PRONTO\",\"formato\":\"{}\",\"totalProdutos\":{}}}",
                java.time.Instant.now().toString(),
                relatorioId,
                relatorio.getFormato(),
                produtos.size());
            
        } catch (IOException e) {
            logger.error("Erro ao gerar arquivo {} para relatório {}: {}", 
                relatorio.getFormato(), relatorioId, e.getMessage(), e);
            
            // Log estruturado JSONL para auditoria (NFR-003)
            logger.error("{{\"timestamp\":\"{}\",\"level\":\"ERROR\",\"relatorioId\":\"{}\",\"action\":\"GERAR_RELATORIO\",\"status\":\"ERRO\",\"formato\":\"{}\",\"mensagem\":\"{}\"}}",
                java.time.Instant.now().toString(),
                relatorioId,
                relatorio.getFormato(),
                e.getMessage());
            
            marcarRelatorioComErro(relatorioId, 
                "Erro ao gerar arquivo " + relatorio.getFormato() + ": " + e.getMessage());
        } catch (Exception e) {
            logger.error("Erro inesperado ao processar relatório {}: {}", relatorioId, e.getMessage(), e);
            marcarRelatorioComErro(relatorioId, "Erro inesperado: " + e.getMessage());
        }
    }
    
    private List<Produto> buscarProdutos(Boolean filtroAtivo) {
        if (filtroAtivo == null) {
            return produtoRepository.findAll();
        } else {
            return produtoRepository.findByAtivo(filtroAtivo, 
                org.springframework.data.domain.Pageable.unpaged()).getContent();
        }
    }
    
    @Transactional
    private void marcarRelatorioComErro(UUID relatorioId, String mensagemErro) {
        try {
            Relatorio relatorio = relatorioRepository.findById(relatorioId)
                .orElseThrow(() -> new RuntimeException("Relatório não encontrado: " + relatorioId));
            
            relatorio.setStatus(StatusRelatorio.ERRO);
            relatorio.setMensagemErro(mensagemErro);
            relatorioRepository.save(relatorio);
        } catch (Exception e) {
            logger.error("Erro ao marcar relatório {} com erro: {}", relatorioId, e.getMessage(), e);
            throw e;
        }
    }
    
    /**
     * Busca relatório por ID.
     * 
     * @param id ID do relatório
     * @return RelatorioResponse
     * @throws RelatorioNotFoundException se relatório não encontrado
     */
    public RelatorioResponse buscarPorId(UUID id) {
        Relatorio relatorio = relatorioRepository.findById(id)
            .orElseThrow(() -> new RelatorioNotFoundException("Relatório não encontrado: " + id));
        
        // Verificar se expirado
        if (relatorio.getDataExpiracao() != null && 
            LocalDateTime.now().isAfter(relatorio.getDataExpiracao())) {
            relatorio.setStatus(StatusRelatorio.EXPIRADO);
            relatorioRepository.save(relatorio);
        }
        
        return toResponse(relatorio);
    }
    
    /**
     * Verifica status de um relatório.
     * 
     * @param id ID do relatório
     * @return RelatorioResponse com status atual
     */
    public RelatorioResponse verificarStatus(UUID id) {
        return buscarPorId(id);
    }
    
    /**
     * Busca relatório completo (entidade de domínio) por ID.
     * 
     * @param id ID do relatório
     * @return Relatorio (entidade de domínio)
     * @throws RelatorioNotFoundException se relatório não encontrado
     */
    public Relatorio buscarRelatorioCompleto(UUID id) {
        return relatorioRepository.findById(id)
            .orElseThrow(() -> new RelatorioNotFoundException("Relatório não encontrado: " + id));
    }
    
    /**
     * Converte entidade Relatorio para DTO RelatorioResponse.
     */
    private RelatorioResponse toResponse(Relatorio relatorio) {
        RelatorioResponse response = new RelatorioResponse();
        response.setId(relatorio.getId());
        response.setStatus(relatorio.getStatus().name());
        response.setFormato(relatorio.getFormato().name());
        response.setFiltroAtivo(relatorio.getFiltroAtivo());
        response.setDataSolicitacao(relatorio.getDataSolicitacao());
        response.setDataConclusao(relatorio.getDataConclusao());
        response.setDataExpiracao(relatorio.getDataExpiracao());
        response.setMensagemErro(relatorio.getMensagemErro());
        return response;
    }
}
