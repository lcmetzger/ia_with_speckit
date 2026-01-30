package com.example.produtos.domain.relatorio.model;

import com.example.produtos.shared.util.UuidGenerator;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade de domínio que representa um Relatório de produtos.
 * 
 * Agregado raiz do contexto de Relatórios seguindo DDD.
 * 
 * Regras de negócio:
 * - Relatório expira 24 horas após conclusão
 * - Relatório pode ser baixado múltiplas vezes até expiração
 * - Status transiciona: PENDENTE → PROCESSANDO → PRONTO/ERRO → EXPIRADO
 */
@Entity
@Table(name = "relatorios",
       indexes = {
           @Index(name = "idx_relatorio_status", columnList = "status"),
           @Index(name = "idx_relatorio_data_expiracao", columnList = "data_expiracao")
       })
@EntityListeners(AuditingEntityListener.class)
public class Relatorio {
    
    @Id
    @Column(length = 36)
    private UUID id;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusRelatorio status;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "formato", nullable = false, length = 10, columnDefinition = "VARCHAR(10) NOT NULL DEFAULT 'CSV'")
    private FormatoRelatorio formato;
    
    @Column(name = "filtro_ativo")
    private Boolean filtroAtivo;
    
    @CreatedDate
    @Column(name = "data_solicitacao", nullable = false, updatable = false)
    private LocalDateTime dataSolicitacao;
    
    @Column(name = "data_conclusao")
    private LocalDateTime dataConclusao;
    
    @Column(name = "data_expiracao")
    private LocalDateTime dataExpiracao;
    
    @Column(name = "caminho_arquivo", length = 500)
    private String caminhoArquivo;
    
    @Column(name = "mensagem_erro", length = 1000)
    private String mensagemErro;
    
    // Construtores
    public Relatorio() {
        this.id = UuidGenerator.generate();
        this.status = StatusRelatorio.PENDENTE;
        this.formato = FormatoRelatorio.CSV; // Padrão CSV
    }
    
    // Getters e Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public StatusRelatorio getStatus() {
        return status;
    }
    
    public void setStatus(StatusRelatorio status) {
        this.status = status;
    }
    
    public FormatoRelatorio getFormato() {
        return formato;
    }
    
    public void setFormato(FormatoRelatorio formato) {
        this.formato = formato;
    }
    
    public Boolean getFiltroAtivo() {
        return filtroAtivo;
    }
    
    public void setFiltroAtivo(Boolean filtroAtivo) {
        this.filtroAtivo = filtroAtivo;
    }
    
    public LocalDateTime getDataSolicitacao() {
        return dataSolicitacao;
    }
    
    public void setDataSolicitacao(LocalDateTime dataSolicitacao) {
        this.dataSolicitacao = dataSolicitacao;
    }
    
    public LocalDateTime getDataConclusao() {
        return dataConclusao;
    }
    
    public void setDataConclusao(LocalDateTime dataConclusao) {
        this.dataConclusao = dataConclusao;
    }
    
    public LocalDateTime getDataExpiracao() {
        return dataExpiracao;
    }
    
    public void setDataExpiracao(LocalDateTime dataExpiracao) {
        this.dataExpiracao = dataExpiracao;
    }
    
    public String getCaminhoArquivo() {
        return caminhoArquivo;
    }
    
    public void setCaminhoArquivo(String caminhoArquivo) {
        this.caminhoArquivo = caminhoArquivo;
    }
    
    public String getMensagemErro() {
        return mensagemErro;
    }
    
    public void setMensagemErro(String mensagemErro) {
        this.mensagemErro = mensagemErro;
    }
}
