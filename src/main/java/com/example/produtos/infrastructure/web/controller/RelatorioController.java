package com.example.produtos.infrastructure.web.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.produtos.application.dto.RelatorioRequest;
import com.example.produtos.application.dto.RelatorioResponse;
import com.example.produtos.application.service.RelatorioApplicationService;
import com.example.produtos.domain.relatorio.model.FormatoRelatorio;
import com.example.produtos.domain.relatorio.model.Relatorio;
import com.example.produtos.domain.relatorio.model.StatusRelatorio;
import com.example.produtos.shared.exception.RelatorioNotFoundException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controller REST para operações com relatórios de produtos em CSV ou PDF.
 * 
 * Implementa REST nível 3 com HATEOAS.
 */
@RestController
@RequestMapping("/api/produtos/relatorios")
@Tag(name = "Relatórios", description = "Operações para solicitar e baixar relatórios de produtos em CSV ou PDF")
public class RelatorioController {
    
    private static final Logger logger = LoggerFactory.getLogger(RelatorioController.class);
    
    private final RelatorioApplicationService service;
    
    public RelatorioController(RelatorioApplicationService service) {
        this.service = service;
    }
    
    /**
     * Solicita geração de relatório de produtos em CSV ou PDF.
     * 
     * @param request DTO com filtros opcionais
     * @param formato Query parameter para especificar formato (csv ou pdf, case-insensitive, padrão csv)
     * @return ResponseEntity com RelatorioResponse e links HATEOAS
     */
    @PostMapping
    @Operation(summary = "Solicitar geração de relatório", 
               description = "Solicita a geração de um relatório de produtos em formato CSV ou PDF. A operação é assíncrona. Formato especificado via query parameter 'formato' (case-insensitive, padrão CSV).")
    @ApiResponses({
        @ApiResponse(responseCode = "202", description = "Solicitação aceita para processamento"),
        @ApiResponse(responseCode = "400", description = "Requisição inválida (filtros ou formato inválidos)"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<RelatorioResponse> solicitarRelatorio(
            @RequestBody(required = false) RelatorioRequest request,
            @RequestParam(value = "formato", required = false, defaultValue = "csv") String formato) {
        
        logger.debug("POST /api/produtos/relatorios?formato={} - Solicitando relatório com filtro: {}", 
            formato, request != null ? request.getAtivo() : "null");
        
        // Se request for null, criar um vazio
        if (request == null) {
            request = new RelatorioRequest();
        }
        
        // Validar e converter formato (case-insensitive)
        FormatoRelatorio formatoEnum = validarEConverterFormato(formato);
        
        RelatorioResponse response = service.solicitarRelatorio(request, formatoEnum);
        logger.info("Relatório solicitado com ID: {}, formato: {}", response.getId(), response.getFormato());
        
        // Adicionar links HATEOAS
        adicionarLinksHateoas(response);
        
        return ResponseEntity.status(HttpStatus.ACCEPTED)
            .body(response);
    }
    
    /**
     * Valida e converte string de formato para enum (case-insensitive).
     * 
     * @param formato String do formato (csv, CSV, pdf, PDF, etc.)
     * @return FormatoRelatorio enum
     * @throws IllegalArgumentException se formato inválido
     */
    private FormatoRelatorio validarEConverterFormato(String formato) {
        if (formato == null || formato.trim().isEmpty()) {
            return FormatoRelatorio.CSV; // Padrão
        }
        
        String formatoLower = formato.trim().toLowerCase();
        return switch (formatoLower) {
            case "csv" -> FormatoRelatorio.CSV;
            case "pdf" -> FormatoRelatorio.PDF;
            default -> throw new IllegalArgumentException("Formato inválido: " + formato + ". Valores aceitos: csv, pdf");
        };
    }
    
    /**
     * Verifica status de um relatório.
     * 
     * @param id UUID do relatório
     * @return ResponseEntity com RelatorioResponse e links HATEOAS
     */
    @GetMapping("/{id}/status")
    @Operation(summary = "Verificar status de relatório", 
               description = "Retorna o status atual de um relatório solicitado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Status do relatório"),
        @ApiResponse(responseCode = "404", description = "Relatório não encontrado")
    })
    public ResponseEntity<RelatorioResponse> verificarStatus(@PathVariable UUID id) {
        logger.debug("GET /api/produtos/relatorios/{}/status - Verificando status", id);
        
        RelatorioResponse response = service.verificarStatus(id);
        adicionarLinksHateoas(response);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Baixa arquivo CSV ou PDF do relatório gerado.
     * 
     * @param id UUID do relatório
     * @return ResponseEntity com arquivo CSV ou PDF ou status 202 se ainda processando
     */
    @GetMapping("/{id}/download")
    @Operation(summary = "Baixar relatório CSV ou PDF", 
               description = "Baixa o arquivo do relatório gerado (CSV ou PDF conforme formato solicitado). Retorna 202 se ainda processando.")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200", 
            description = "Arquivo do relatório (CSV ou PDF)",
            content = {
                @Content(mediaType = "text/csv", schema = @Schema(type = "string", format = "binary")),
                @Content(mediaType = "application/pdf", schema = @Schema(type = "string", format = "binary"))
            }
        ),
        @ApiResponse(
            responseCode = "202", 
            description = "Relatório ainda está sendo processado",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RelatorioResponse.class))
        ),
        @ApiResponse(responseCode = "404", description = "Relatório não encontrado ou expirado")
    })
    public ResponseEntity<?> downloadRelatorio(@PathVariable UUID id) {
        logger.debug("GET /api/produtos/relatorios/{}/download - Baixando relatório", id);
        
        RelatorioResponse relatorio = service.buscarPorId(id);
        
        // Verificar se expirado primeiro
        if (StatusRelatorio.EXPIRADO.name().equals(relatorio.getStatus()) ||
            (relatorio.getDataExpiracao() != null && 
             java.time.LocalDateTime.now().isAfter(relatorio.getDataExpiracao()))) {
            throw new RelatorioNotFoundException("Relatório expirado: " + id);
        }
        
        // Se ainda não está pronto, retornar 202
        if (!StatusRelatorio.PRONTO.name().equals(relatorio.getStatus())) {
            logger.debug("Relatório {} ainda está com status: {}", id, relatorio.getStatus());
            adicionarLinksHateoas(relatorio);
            return ResponseEntity.status(HttpStatus.ACCEPTED)
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .body(relatorio);
        }
        
        // Buscar relatório completo do banco para obter caminhoArquivo
        Relatorio relatorioCompleto = service.buscarRelatorioCompleto(id);
        
        if (relatorioCompleto.getCaminhoArquivo() == null) {
            throw new RelatorioNotFoundException("Arquivo não encontrado para relatório: " + id);
        }
        
        Path arquivoPath = Paths.get(relatorioCompleto.getCaminhoArquivo());
        
        if (!Files.exists(arquivoPath)) {
            throw new RelatorioNotFoundException("Arquivo não encontrado para relatório: " + id);
        }
        
        Resource resource = new FileSystemResource(Objects.requireNonNull(arquivoPath));
        
        // Determinar Content-Type e extensão baseado no formato
        MediaType mediaType;
        String extensao;
        if (FormatoRelatorio.PDF.name().equals(relatorio.getFormato())) {
            mediaType = MediaType.APPLICATION_PDF;
            extensao = "pdf";
        } else {
            mediaType = MediaType.parseMediaType("text/csv");
            extensao = "csv";
        }
        
        String filename = "relatorio-produtos-" + id + "." + extensao;
        
        // Log estruturado JSONL para auditoria (NFR-003)
        logger.info("{{\"timestamp\":\"{}\",\"level\":\"INFO\",\"relatorioId\":\"{}\",\"action\":\"DOWNLOAD_RELATORIO\",\"status\":\"SUCCESS\",\"formato\":\"{}\"}}",
            java.time.Instant.now().toString(),
            id,
            relatorio.getFormato());
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
            .contentType(Objects.requireNonNull(mediaType))
            .body(resource);
    }
    
    /**
     * Adiciona links HATEOAS ao RelatorioResponse.
     */
    private void adicionarLinksHateoas(RelatorioResponse response) {
        UUID id = response.getId();
        
        Link selfLink = WebMvcLinkBuilder.linkTo(
            Objects.requireNonNull(WebMvcLinkBuilder.methodOn(RelatorioController.class)
                .verificarStatus(id))
        ).withSelfRel();
        
        Link statusLink = WebMvcLinkBuilder.linkTo(
            Objects.requireNonNull(WebMvcLinkBuilder.methodOn(RelatorioController.class)
                .verificarStatus(id))
        ).withRel("status");
        
        response.add(selfLink);
        response.add(statusLink);
        
        // Adicionar link de download apenas se status for PRONTO
        if (StatusRelatorio.PRONTO.name().equals(response.getStatus())) {
            Link downloadLink = WebMvcLinkBuilder.linkTo(
                Objects.requireNonNull(WebMvcLinkBuilder.methodOn(RelatorioController.class)
                    .downloadRelatorio(id))
            ).withRel("download");
            response.add(downloadLink);
        }
    }
}
