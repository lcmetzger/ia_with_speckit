package com.example.produtos.domain.produto.repository;

import com.example.produtos.domain.produto.model.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Interface de repositório para Produto (camada de domínio).
 * 
 * Define contratos de acesso a dados sem depender de implementação específica.
 */
@Repository
public interface ProdutoRepository extends JpaRepository<Produto, UUID> {
    
    /**
     * Busca produto por nome (case-sensitive).
     * 
     * @param nome Nome do produto
     * @return Optional contendo o produto se encontrado
     */
    Optional<Produto> findByNome(String nome);
    
    /**
     * Verifica se existe produto com o nome especificado.
     * 
     * @param nome Nome do produto
     * @return true se existe, false caso contrário
     */
    boolean existsByNome(String nome);
    
    /**
     * Lista produtos filtrados por status ativo/inativo.
     * 
     * @param ativo Status do produto
     * @param pageable Informações de paginação
     * @return Página de produtos
     */
    Page<Produto> findByAtivo(Boolean ativo, Pageable pageable);
}
