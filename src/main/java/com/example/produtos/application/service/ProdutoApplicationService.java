package com.example.produtos.application.service;

import com.example.produtos.application.dto.AumentoPrecoResponse;
import com.example.produtos.application.dto.ProdutoPatchRequest;
import com.example.produtos.application.dto.ProdutoRequest;
import com.example.produtos.application.dto.ProdutoResponse;
import com.example.produtos.domain.produto.model.Produto;
import com.example.produtos.domain.produto.repository.ProdutoRepository;
import com.example.produtos.shared.exception.ProdutoDuplicadoException;
import com.example.produtos.shared.exception.ProdutoNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Serviço de aplicação para operações com Produtos.
 * 
 * Coordena operações de domínio e orquestra transações.
 */
@Service
@Transactional
public class ProdutoApplicationService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProdutoApplicationService.class);
    
    private final ProdutoRepository repository;
    
    public ProdutoApplicationService(ProdutoRepository repository) {
        this.repository = repository;
    }
    
    /**
     * Cria um novo produto.
     * 
     * @param request DTO com dados do produto
     * @return ProdutoResponse com o produto criado
     * @throws ProdutoDuplicadoException se já existe produto com o mesmo nome
     */
    public ProdutoResponse criar(ProdutoRequest request) {
        // Validação de unicidade de nome
        if (repository.existsByNome(request.getNome())) {
            throw new ProdutoDuplicadoException(
                "Produto com nome '" + request.getNome() + "' já existe"
            );
        }
        
        // Criar entidade de domínio
        Produto produto = new Produto();
        produto.setNome(request.getNome());
        produto.setDescricao(request.getDescricao());
        produto.setPreco(request.getPreco());
        produto.setQuantidadeEstoque(request.getQuantidadeEstoque());
        produto.setAtivo(true);
        
        // Persistir
        Produto salvo = repository.save(produto);
        // Garantir que a transação seja commitada imediatamente
        repository.flush();
        
        // Converter para DTO de resposta
        return toResponse(salvo);
    }
    
    /**
     * Lista produtos com paginação e filtro por status ativo/inativo.
     * 
     * @param ativo Status do produto (true para ativos, false para inativos, null para todos)
     * @param pageable Informações de paginação
     * @return Página de ProdutoResponse
     */
    @Transactional(readOnly = true)
    public Page<ProdutoResponse> listar(Boolean ativo, Pageable pageable) {
        Boolean filtroAtivo = (ativo != null) ? ativo : true; // Default: apenas ativos
        
        // Garantir ordenação padrão por nome (A-Z) se não especificada
        Pageable pageableComOrdenacao = pageable;
        if (pageable.getSort().isUnsorted()) {
            pageableComOrdenacao = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("nome").ascending()
            );
        }
        
        Page<Produto> produtos = repository.findByAtivo(filtroAtivo, pageableComOrdenacao);
        return produtos.map(this::toResponse);
    }
    
    /**
     * Busca um produto por ID.
     * 
     * @param id UUID do produto
     * @return ProdutoResponse com o produto encontrado
     * @throws ProdutoNotFoundException se produto não encontrado
     */
    @Transactional(readOnly = true)
    public ProdutoResponse buscarPorId(java.util.UUID id) {
        Produto produto = repository.findById(Objects.requireNonNull(id))
            .orElseThrow(() -> new ProdutoNotFoundException(id));
        return toResponse(produto);
    }
    
    /**
     * Atualiza um produto completamente (PUT).
     * 
     * @param id UUID do produto
     * @param request DTO com todos os campos
     * @return ProdutoResponse com o produto atualizado
     * @throws ProdutoNotFoundException se produto não encontrado
     * @throws ProdutoDuplicadoException se nome já existe em outro produto
     */
    public ProdutoResponse atualizar(UUID id, ProdutoRequest request) {
        Produto produto = repository.findById(Objects.requireNonNull(id))
            .orElseThrow(() -> new ProdutoNotFoundException(id));
        
        // Validação de unicidade de nome (se nome foi alterado)
        if (!produto.getNome().equals(request.getNome()) && 
            repository.existsByNome(request.getNome())) {
            throw new ProdutoDuplicadoException(
                "Produto com nome '" + request.getNome() + "' já existe"
            );
        }
        
        // Atualizar todos os campos
        produto.setNome(request.getNome());
        produto.setDescricao(request.getDescricao());
        produto.setPreco(request.getPreco());
        produto.setQuantidadeEstoque(request.getQuantidadeEstoque());
        // ativo não é atualizado via PUT (deve usar PATCH)
        
        Produto salvo = repository.save(produto);
        return toResponse(salvo);
    }
    
    /**
     * Atualiza um produto parcialmente (PATCH).
     * 
     * @param id UUID do produto
     * @param request DTO com campos opcionais
     * @return ProdutoResponse com o produto atualizado
     * @throws ProdutoNotFoundException se produto não encontrado
     * @throws ProdutoDuplicadoException se nome já existe em outro produto
     */
    @SuppressWarnings("null")
    public ProdutoResponse atualizarParcial(UUID id, ProdutoPatchRequest request) {
        Produto produto = repository.findById(Objects.requireNonNull(id))
            .orElseThrow(() -> new ProdutoNotFoundException(id));
        
        // Atualizar apenas campos fornecidos
        if (request.getNome() != null) {
            // Validação de unicidade se nome foi alterado
            if (!produto.getNome().equals(request.getNome()) && 
                repository.existsByNome(request.getNome())) {
                throw new ProdutoDuplicadoException(
                    "Produto com nome '" + request.getNome() + "' já existe"
                );
            }
            produto.setNome(request.getNome());
        }
        
        if (request.getDescricao() != null) {
            produto.setDescricao(request.getDescricao());
        }
        
        if (request.getPreco() != null) {
            produto.setPreco(request.getPreco());
        }
        
        if (request.getQuantidadeEstoque() != null) {
            produto.setQuantidadeEstoque(request.getQuantidadeEstoque());
        }
        
        if (request.getAtivo() != null) {
            produto.setAtivo(request.getAtivo());
        }
        
        repository.save(produto);
        return toResponse(produto);
    }
    
    /**
     * Desativa um produto (soft delete).
     * 
     * @param id UUID do produto
     * @throws ProdutoNotFoundException se produto não encontrado
     */
    public void desativar(UUID id) {
        Produto produto = repository.findById(Objects.requireNonNull(id))
            .orElseThrow(() -> new ProdutoNotFoundException(id));
        
        produto.setAtivo(false);
        repository.save(produto);
    }
    
    /**
     * Aplica aumento percentual de preços em todos os produtos do sistema.
     * 
     * A operação é transacional: todos os produtos são atualizados ou nenhum (em caso de erro).
     * Aumento aplicado a produtos ativos e inativos.
     * 
     * Fórmula de cálculo: novoPreco = precoAtual × (1 + percentual / 100)
     * Preços são arredondados para 2 casas decimais.
     * 
     * @param percentual Percentual de aumento a ser aplicado (deve ser maior que zero)
     * @return AumentoPrecoResponse com informações sobre a operação
     */
    public AumentoPrecoResponse aplicarAumentoPrecos(BigDecimal percentual) {
        long inicioTempo = System.currentTimeMillis();
        logger.info("Iniciando aplicação de aumento de preços: percentual={}", percentual);
        
        // Buscar todos os produtos (ativos e inativos)
        List<Produto> produtos = repository.findAll();
        logger.debug("Produtos encontrados para atualização: {}", produtos.size());
        
        if (produtos.isEmpty()) {
            logger.info("Nenhum produto encontrado para atualização");
            AumentoPrecoResponse response = new AumentoPrecoResponse();
            response.setTotalProdutosAtualizados(0L);
            response.setPercentualAplicado(percentual);
            response.setMensagem(String.format("Aumento de %s%% aplicado com sucesso a 0 produtos", percentual));
            return response;
        }
        
        // Calcular novo preço para cada produto
        BigDecimal multiplicador = BigDecimal.ONE.add(percentual.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
        
        for (Produto produto : produtos) {
            BigDecimal novoPreco = produto.getPreco()
                .multiply(multiplicador)
                .setScale(2, RoundingMode.HALF_UP);
            produto.setPreco(novoPreco);
        }
        
        // Salvar todos os produtos atualizados
        repository.saveAll(produtos);
        repository.flush(); // Garantir commit imediato
        
        long tempoExecucao = System.currentTimeMillis() - inicioTempo;
        logger.info("Aumento de preços aplicado com sucesso: percentual={}, totalProdutosAtualizados={}, tempoExecucaoMs={}", 
            percentual, produtos.size(), tempoExecucao);
        
        // Criar resposta
        AumentoPrecoResponse response = new AumentoPrecoResponse();
        response.setTotalProdutosAtualizados((long) produtos.size());
        response.setPercentualAplicado(percentual);
        response.setMensagem(String.format("Aumento de %s%% aplicado com sucesso a %d produtos", 
            percentual, produtos.size()));
        
        return response;
    }
    
    /**
     * Converte entidade de domínio para DTO de resposta.
     */
    private ProdutoResponse toResponse(Produto produto) {
        ProdutoResponse response = new ProdutoResponse();
        response.setId(produto.getId());
        response.setNome(produto.getNome());
        response.setDescricao(produto.getDescricao());
        response.setPreco(produto.getPreco());
        response.setQuantidadeEstoque(produto.getQuantidadeEstoque());
        response.setAtivo(produto.getAtivo());
        response.setDataCriacao(produto.getDataCriacao());
        response.setDataAtualizacao(produto.getDataAtualizacao());
        return response;
    }
}
