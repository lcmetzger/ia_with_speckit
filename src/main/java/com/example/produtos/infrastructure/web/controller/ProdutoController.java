package com.example.produtos.infrastructure.web.controller;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.PagedModel;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.produtos.application.dto.AumentoPrecoRequest;
import com.example.produtos.application.dto.AumentoPrecoResponse;
import com.example.produtos.application.dto.ProdutoPatchRequest;
import com.example.produtos.application.dto.ProdutoRequest;
import com.example.produtos.application.dto.ProdutoResponse;
import com.example.produtos.application.service.ProdutoApplicationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Controller REST para operações CRUD de produtos.
 * 
 * Implementa REST nível 3 com HATEOAS.
 */
@RestController
@RequestMapping("/api/produtos")
@Tag(name = "Produtos", description = "Operações CRUD para produtos")
public class ProdutoController {
    
    private static final Logger logger = LoggerFactory.getLogger(ProdutoController.class);
    
    private final ProdutoApplicationService service;
    private final PagedResourcesAssembler<ProdutoResponse> pagedResourcesAssembler;
    private final String diretorioImagens;
    private final long tamanhoMaximoBytes;
    private final List<String> formatosAceitos;
    
    public ProdutoController(
            ProdutoApplicationService service, 
            PagedResourcesAssembler<ProdutoResponse> pagedResourcesAssembler,
            @Value("${produtos.imagens.diretorio:images}") String diretorioImagens,
            @Value("${produtos.imagens.tamanho-maximo-mb:5}") long tamanhoMaximoMb,
            @Value("${produtos.imagens.formatos-aceitos:jpeg,png}") String formatosAceitos) {
        this.service = service;
        this.pagedResourcesAssembler = pagedResourcesAssembler;
        this.diretorioImagens = diretorioImagens;
        this.tamanhoMaximoBytes = tamanhoMaximoMb * 1024 * 1024; // Converter MB para bytes
        this.formatosAceitos = Arrays.asList(formatosAceitos.toLowerCase().split(","));
    }
    
    /**
     * Cria um novo produto.
     * 
     * @param request DTO com dados do produto
     * @return ResponseEntity com ProdutoResponse e links HATEOAS
     */
    @PostMapping
    @Operation(summary = "Criar produto", description = "Cria um novo produto no sistema")
    public ResponseEntity<ProdutoResponse> criar(@Valid @RequestBody ProdutoRequest request) {
        logger.debug("POST /api/produtos - Criando produto: nome={}, preco={}, quantidadeEstoque={}", 
            request.getNome(), request.getPreco(), request.getQuantidadeEstoque());
        ProdutoResponse response = service.criar(request);
        logger.info("Produto criado com sucesso: ID={}, Nome={}", response.getId(), response.getNome());
        
        // Adicionar links HATEOAS
        Link selfLink = WebMvcLinkBuilder.linkTo(
            Objects.requireNonNull(WebMvcLinkBuilder.methodOn(ProdutoController.class)
                .buscarPorId(response.getId()))
        ).withSelfRel();
        
        Link updateLink = WebMvcLinkBuilder.linkTo(
            Objects.requireNonNull(WebMvcLinkBuilder.methodOn(ProdutoController.class)
                .atualizar(response.getId(), null))
        ).withRel("update");
        
        Link deleteLink = WebMvcLinkBuilder.linkTo(
            Objects.requireNonNull(WebMvcLinkBuilder.methodOn(ProdutoController.class)
                .desativar(response.getId()))
        ).withRel("delete");
        
        response.add(selfLink);
        response.add(updateLink);
        response.add(deleteLink);
        
        URI location = Objects.requireNonNull(URI.create(selfLink.getHref()));
        return ResponseEntity.status(HttpStatus.CREATED)
            .location(location)
            .body(response);
    }
    
    /**
     * Lista produtos com paginação e filtro opcional por status.
     * 
     * @param ativo Filtro por status (true=ativos, false=inativos, null=todos - default: true)
     * @param pageable Informações de paginação
     * @return ResponseEntity com página de produtos e links HATEOAS
     */
    @GetMapping
    @Operation(summary = "Listar produtos", description = "Lista produtos com paginação e filtro opcional (padrão e máximo: 20 itens por página), ordenados alfabeticamente por nome (A-Z)")
    public ResponseEntity<PagedModel<ProdutoResponse>> listar(
            @RequestParam(required = false) Boolean ativo,
            Pageable pageable) {
        logger.debug("GET /api/produtos - Listando produtos (ativo={}, page={}, size={})", 
            ativo, pageable.getPageNumber(), pageable.getPageSize());
        
        // Validação de tamanho máximo de página (já validado pelo WebConfig, mas mantido como segurança adicional)
        if (pageable.getPageSize() > 20) {
            throw new IllegalArgumentException("Tamanho de página não pode ser maior que 20");
        }
        
        // Garantir ordenação padrão por nome (A-Z) se não especificada
        Pageable pageableComOrdenacao = pageable;
        if (pageable.getSort().isUnsorted()) {
            pageableComOrdenacao = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("nome").ascending()
            );
        }
        
        Page<ProdutoResponse> produtos = service.listar(ativo, pageableComOrdenacao);
        logger.debug("Produtos encontrados: {}", produtos.getTotalElements());
        
        // Adicionar links HATEOAS usando PagedResourcesAssembler
        PagedModel<ProdutoResponse> pagedModel = pagedResourcesAssembler.toModel(
            produtos,
            produto -> {
                Link selfLink = WebMvcLinkBuilder.linkTo(
                    Objects.requireNonNull(WebMvcLinkBuilder.methodOn(ProdutoController.class)
                        .buscarPorId(produto.getId()))
                ).withSelfRel();
                produto.add(selfLink);
                return produto;
            }
        );
        
        return ResponseEntity.ok(pagedModel);
    }
    
    /**
     * Busca um produto específico por ID.
     * 
     * @param id UUID do produto (validado automaticamente pelo Spring)
     * @return ResponseEntity com ProdutoResponse e links HATEOAS
     */
    @GetMapping("/{id}")
    @Operation(summary = "Buscar produto por ID", description = "Retorna detalhes de um produto específico")
    public ResponseEntity<ProdutoResponse> buscarPorId(
            @PathVariable UUID id) {
        logger.debug("GET /api/produtos/{} - Buscando produto", id);
        ProdutoResponse response = service.buscarPorId(id);
        logger.debug("Produto encontrado: {}", response.getNome());
        
        // Adicionar links HATEOAS
        Link selfLink = WebMvcLinkBuilder.linkTo(
            Objects.requireNonNull(WebMvcLinkBuilder.methodOn(ProdutoController.class)
                .buscarPorId(id))
        ).withSelfRel();
        
        Link updateLink = WebMvcLinkBuilder.linkTo(
            Objects.requireNonNull(WebMvcLinkBuilder.methodOn(ProdutoController.class)
                .atualizar(id, null))
        ).withRel("update");
        
        Link deleteLink = WebMvcLinkBuilder.linkTo(
            Objects.requireNonNull(WebMvcLinkBuilder.methodOn(ProdutoController.class)
                .desativar(id))
        ).withRel("delete");
        
        response.add(selfLink);
        response.add(updateLink);
        response.add(deleteLink);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Atualiza um produto completamente (PUT).
     * 
     * @param id UUID do produto
     * @param request DTO com todos os campos obrigatórios
     * @return ResponseEntity com ProdutoResponse atualizado e links HATEOAS
     */
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar produto completo", description = "Atualiza todos os campos de um produto")
    public ResponseEntity<ProdutoResponse> atualizar(
            @PathVariable UUID id,
            @Valid @RequestBody ProdutoRequest request) {
        logger.debug("PUT /api/produtos/{} - Atualizando produto", id);
        ProdutoResponse response = service.atualizar(id, request);
        logger.info("Produto atualizado: ID={}, Nome={}", id, response.getNome());
        
        // Adicionar links HATEOAS
        Link selfLink = WebMvcLinkBuilder.linkTo(
            Objects.requireNonNull(WebMvcLinkBuilder.methodOn(ProdutoController.class)
                .buscarPorId(id))
        ).withSelfRel();
        
        Link updateLink = WebMvcLinkBuilder.linkTo(
            Objects.requireNonNull(WebMvcLinkBuilder.methodOn(ProdutoController.class)
                .atualizar(id, null))
        ).withRel("update");
        
        Link deleteLink = WebMvcLinkBuilder.linkTo(
            Objects.requireNonNull(WebMvcLinkBuilder.methodOn(ProdutoController.class)
                .desativar(id))
        ).withRel("delete");
        
        response.add(selfLink);
        response.add(updateLink);
        response.add(deleteLink);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Atualiza um produto parcialmente (PATCH).
     * 
     * @param id UUID do produto
     * @param request DTO com campos opcionais
     * @return ResponseEntity com ProdutoResponse atualizado e links HATEOAS
     */
    @PatchMapping("/{id}")
    @Operation(summary = "Atualizar produto parcialmente", description = "Atualiza apenas os campos fornecidos")
    public ResponseEntity<ProdutoResponse> atualizarParcial(
            @PathVariable UUID id,
            @Valid @RequestBody ProdutoPatchRequest request) {
        logger.debug("PATCH /api/produtos/{} - Atualizando produto parcialmente", id);
        ProdutoResponse response = service.atualizarParcial(id, request);
        logger.info("Produto atualizado parcialmente: ID={}", id);
        
        // Adicionar links HATEOAS
        Link selfLink = WebMvcLinkBuilder.linkTo(
            Objects.requireNonNull(WebMvcLinkBuilder.methodOn(ProdutoController.class)
                .buscarPorId(id))
        ).withSelfRel();
        
        Link updateLink = WebMvcLinkBuilder.linkTo(
            Objects.requireNonNull(WebMvcLinkBuilder.methodOn(ProdutoController.class)
                .atualizar(id, null))
        ).withRel("update");
        
        Link deleteLink = WebMvcLinkBuilder.linkTo(
            Objects.requireNonNull(WebMvcLinkBuilder.methodOn(ProdutoController.class)
                .desativar(id))
        ).withRel("delete");
        
        response.add(selfLink);
        response.add(updateLink);
        response.add(deleteLink);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Desativa um produto (soft delete).
     * 
     * @param id UUID do produto
     * @return ResponseEntity vazio com status 204 No Content
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Desativar produto", description = "Desativa um produto sem removê-lo fisicamente")
    public ResponseEntity<Void> desativar(@PathVariable UUID id) {
        logger.debug("DELETE /api/produtos/{} - Desativando produto", id);
        service.desativar(id);
        logger.info("Produto desativado: ID={}", id);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Aplica aumento percentual de preços em todos os produtos do sistema.
     * 
     * A operação é transacional: todos os produtos são atualizados ou nenhum (em caso de erro).
     * Aumento aplicado a produtos ativos e inativos.
     * 
     * @param request DTO com percentual de aumento
     * @return ResponseEntity com AumentoPrecoResponse e links HATEOAS
     */
    @PostMapping("/aumento-precos")
    @Operation(
        summary = "Aplicar aumento de preços em massa",
        description = "Aplica um aumento percentual ao preço de todos os produtos do sistema (ativos e inativos). " +
                      "A operação é transacional: todos os produtos são atualizados ou nenhum (em caso de erro). " +
                      "Fórmula de cálculo: novoPreco = precoAtual × (1 + percentual / 100)"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Aumento aplicado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Requisição inválida (percentual inválido)"),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    })
    public ResponseEntity<AumentoPrecoResponse> aplicarAumentoPrecos(
            @Valid @RequestBody AumentoPrecoRequest request) {
        logger.debug("POST /api/produtos/aumento-precos - Aplicando aumento de {}%", request.getPercentual());
        
        AumentoPrecoResponse response = service.aplicarAumentoPrecos(request.getPercentual());
        
        // Adicionar links HATEOAS
        Link selfLink = WebMvcLinkBuilder.linkTo(
            Objects.requireNonNull(WebMvcLinkBuilder.methodOn(ProdutoController.class)
                .aplicarAumentoPrecos(null))
        ).withSelfRel();
        
        Link produtosLink = WebMvcLinkBuilder.linkTo(
            Objects.requireNonNull(WebMvcLinkBuilder.methodOn(ProdutoController.class)
                .listar(null, PageRequest.of(0, 20)))
        ).withRel("produtos");
        
        response.add(selfLink);
        response.add(produtosLink);
        
        logger.info("Aumento de preços aplicado: percentual={}, totalProdutosAtualizados={}", 
            request.getPercentual(), response.getTotalProdutosAtualizados());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Faz upload de imagem para um produto.
     * 
     * @param id UUID do produto
     * @param file Arquivo de imagem a ser enviado
     * @return ResponseEntity com mensagem de sucesso
     */
    @PostMapping(value = "/{id}/imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
        summary = "Upload de imagem do produto",
        description = "Faz upload de uma imagem para um produto. Formatos aceitos: JPEG, PNG. Tamanho máximo configurável."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Arquivo de imagem",
        required = true,
        content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE)
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Imagem enviada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Arquivo inválido (formato não suportado ou tamanho excedido)"),
        @ApiResponse(responseCode = "404", description = "Produto não encontrado")
    })
    public ResponseEntity<String> uploadImagem(
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file) {
        logger.debug("POST /api/produtos/{}/imagem - Fazendo upload de imagem", id);
        
        // Verificar se produto existe
        service.buscarPorId(id);
        
        // Validar arquivo
        validarArquivo(file);
        
        try {
            // Criar diretório se não existir
            Path diretorio = Paths.get(diretorioImagens);
            Files.createDirectories(diretorio);
            
            // Gerar nome do arquivo baseado no ID do produto
            String extensao = obterExtensao(file.getOriginalFilename());
            String nomeArquivo = id.toString() + "." + extensao;
            Path caminhoArquivo = diretorio.resolve(nomeArquivo);
            
            // Salvar arquivo
            Files.copy(file.getInputStream(), caminhoArquivo, StandardCopyOption.REPLACE_EXISTING);
            
            logger.info("Imagem enviada com sucesso para produto {}: {}", id, nomeArquivo);
            return ResponseEntity.ok("Imagem enviada com sucesso: " + nomeArquivo);
            
        } catch (IOException e) {
            logger.error("Erro ao salvar imagem para produto {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Erro ao salvar imagem: " + e.getMessage(), e);
        }
    }
    
    /**
     * Faz download da imagem de um produto.
     * 
     * @param id UUID do produto
     * @return ResponseEntity com arquivo de imagem ou 404 se não encontrado
     */
    @GetMapping("/{id}/imagem")
    @Operation(
        summary = "Download de imagem do produto",
        description = "Baixa a imagem associada a um produto. Retorna 404 se o produto não tiver imagem."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Imagem do produto",
            content = @Content(mediaType = "image/jpeg", schema = @Schema(type = "string", format = "binary"))
        ),
        @ApiResponse(responseCode = "404", description = "Produto não encontrado ou imagem não disponível")
    })
    public ResponseEntity<Resource> downloadImagem(@PathVariable UUID id) {
        logger.debug("GET /api/produtos/{}/imagem - Baixando imagem", id);
        
        // Verificar se produto existe
        service.buscarPorId(id);
        
        // Tentar encontrar arquivo de imagem (pode ter extensão jpeg, jpg ou png)
        Path diretorio = Paths.get(diretorioImagens);
        String nomeBase = id.toString();
        
        // Lista de extensões possíveis para cada formato aceito
        List<String> extensoesParaBuscar = new java.util.ArrayList<>();
        for (String formato : formatosAceitos) {
            if (formato.equals("jpeg")) {
                extensoesParaBuscar.add("jpeg");
                extensoesParaBuscar.add("jpg"); // Também procurar por .jpg
            } else {
                extensoesParaBuscar.add(formato);
            }
        }
        
        for (String extensao : extensoesParaBuscar) {
            Path caminhoArquivo = diretorio.resolve(nomeBase + "." + extensao);
            
            if (Files.exists(caminhoArquivo)) {
                Resource resource = new FileSystemResource(Objects.requireNonNull(caminhoArquivo));
                String contentType = (extensao.equals("jpeg") || extensao.equals("jpg")) 
                    ? "image/jpeg" 
                    : "image/png";
                
                logger.info("Imagem encontrada para produto {}: {}", id, caminhoArquivo.getFileName());
                return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + caminhoArquivo.getFileName() + "\"")
                    .body(resource);
            }
        }
        
        logger.warn("Imagem não encontrada para produto {}", id);
        return ResponseEntity.notFound().build();
    }
    
    /**
     * Valida o arquivo de imagem.
     */
    private void validarArquivo(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Arquivo não pode ser vazio");
        }
        
        // Validar tamanho
        if (file.getSize() > tamanhoMaximoBytes) {
            throw new IllegalArgumentException(
                String.format("Arquivo muito grande. Tamanho máximo: %d MB", tamanhoMaximoBytes / (1024 * 1024))
            );
        }
        
        // Validar formato
        String nomeArquivo = file.getOriginalFilename();
        if (nomeArquivo == null) {
            throw new IllegalArgumentException("Nome do arquivo não pode ser nulo");
        }
        
        String extensao = obterExtensao(nomeArquivo).toLowerCase();
        // Normalizar jpg para jpeg
        if (extensao.equals("jpg")) {
            extensao = "jpeg";
        }
        
        if (!formatosAceitos.contains(extensao)) {
            throw new IllegalArgumentException(
                String.format("Formato não suportado. Formatos aceitos: %s", String.join(", ", formatosAceitos))
            );
        }
        
        // Validar content type
        String contentType = file.getContentType();
        if (contentType != null && !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Arquivo deve ser uma imagem");
        }
    }
    
    /**
     * Obtém a extensão do arquivo.
     */
    private String obterExtensao(String nomeArquivo) {
        int ultimoPonto = nomeArquivo.lastIndexOf('.');
        if (ultimoPonto == -1 || ultimoPonto == nomeArquivo.length() - 1) {
            throw new IllegalArgumentException("Arquivo deve ter uma extensão válida");
        }
        return nomeArquivo.substring(ultimoPonto + 1);
    }
}
