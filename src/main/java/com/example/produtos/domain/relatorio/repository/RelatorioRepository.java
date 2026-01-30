package com.example.produtos.domain.relatorio.repository;

import com.example.produtos.domain.relatorio.model.Relatorio;
import com.example.produtos.domain.relatorio.model.StatusRelatorio;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Interface de repositório para Relatorio (camada de domínio).
 * 
 * Define contratos de acesso a dados sem depender de implementação específica.
 */
public interface RelatorioRepository {
    
    /**
     * Salva um relatório (cria ou atualiza).
     * 
     * @param relatorio Relatório a ser salvo
     * @return Relatório salvo
     */
    Relatorio save(Relatorio relatorio);
    
    /**
     * Busca relatório por ID.
     * 
     * @param id ID do relatório
     * @return Optional contendo o relatório se encontrado
     */
    Optional<Relatorio> findById(UUID id);
    
    /**
     * Busca relatórios expirados para limpeza.
     * 
     * @param status Status do relatório
     * @param dataLimite Data limite para expiração
     * @return Lista de relatórios expirados
     */
    List<Relatorio> findByStatusAndDataExpiracaoBefore(StatusRelatorio status, LocalDateTime dataLimite);
    
    /**
     * Remove um relatório.
     * 
     * @param relatorio Relatório a ser removido
     */
    void delete(Relatorio relatorio);
}
