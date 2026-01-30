package com.example.produtos.infrastructure.persistence;

import com.example.produtos.domain.relatorio.model.Relatorio;
import com.example.produtos.domain.relatorio.model.StatusRelatorio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Implementação de infraestrutura do RelatorioRepository usando Spring Data JPA.
 * 
 * Spring Data JPA gera automaticamente a implementação baseada nos métodos definidos.
 */
@Repository
public interface RelatorioJpaRepository extends JpaRepository<Relatorio, UUID> {
    
    @Query("SELECT r FROM Relatorio r WHERE r.status = :status AND r.dataExpiracao < :dataLimite")
    List<Relatorio> findByStatusAndDataExpiracaoBefore(
        @Param("status") StatusRelatorio status,
        @Param("dataLimite") LocalDateTime dataLimite
    );
}
