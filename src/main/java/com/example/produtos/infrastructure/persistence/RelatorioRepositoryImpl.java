package com.example.produtos.infrastructure.persistence;

import com.example.produtos.domain.relatorio.model.Relatorio;
import com.example.produtos.domain.relatorio.model.StatusRelatorio;
import com.example.produtos.domain.relatorio.repository.RelatorioRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementação de infraestrutura do RelatorioRepository.
 * 
 * Adapta Spring Data JPA para a interface de domínio.
 */
@Repository
public class RelatorioRepositoryImpl implements RelatorioRepository {
    
    private final RelatorioJpaRepository jpaRepository;
    
    public RelatorioRepositoryImpl(RelatorioJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }
    
    @Override
    @SuppressWarnings("null")
    public Relatorio save(Relatorio relatorio) {
        // Spring Data JPA save() sempre retorna o objeto salvo, nunca null
        Relatorio saved = jpaRepository.save(relatorio);
        return Objects.requireNonNull(saved, 
            "Falha ao salvar relatório: retorno null do JpaRepository");
    }
    
    @Override
    public Optional<Relatorio> findById(UUID id) {
        return jpaRepository.findById(Objects.requireNonNull(id));
    }
    
    @Override
    public List<Relatorio> findByStatusAndDataExpiracaoBefore(StatusRelatorio status, LocalDateTime dataLimite) {
        return jpaRepository.findByStatusAndDataExpiracaoBefore(status, dataLimite);
    }
    
    @Override
    public void delete(Relatorio relatorio) {
        jpaRepository.delete(Objects.requireNonNull(relatorio));
    }
}
