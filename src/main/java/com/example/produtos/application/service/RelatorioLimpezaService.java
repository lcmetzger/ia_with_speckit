package com.example.produtos.application.service;

import com.example.produtos.domain.relatorio.model.Relatorio;
import com.example.produtos.domain.relatorio.model.StatusRelatorio;
import com.example.produtos.domain.relatorio.repository.RelatorioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Serviço para limpeza automática de relatórios expirados.
 * 
 * Executa job agendado para remover relatórios expirados do banco de dados
 * e arquivos CSV ou PDF do sistema de arquivos.
 */
@Service
public class RelatorioLimpezaService {
    
    private static final Logger logger = LoggerFactory.getLogger(RelatorioLimpezaService.class);
    
    private final RelatorioRepository relatorioRepository;
    
    public RelatorioLimpezaService(RelatorioRepository relatorioRepository) {
        this.relatorioRepository = relatorioRepository;
    }
    
    /**
     * Job agendado que executa limpeza de relatórios expirados a cada hora.
     * 
     * Remove relatórios com status PRONTO que já expiraram (dataExpiracao < agora).
     */
    @Scheduled(fixedRate = 3600000) // 1 hora em milissegundos
    @Transactional
    public void limparRelatoriosExpirados() {
        logger.debug("Iniciando limpeza de relatórios expirados");
        
        LocalDateTime agora = LocalDateTime.now();
        List<Relatorio> relatoriosExpirados = relatorioRepository
            .findByStatusAndDataExpiracaoBefore(StatusRelatorio.PRONTO, agora);
        
        int removidos = 0;
        for (Relatorio relatorio : relatoriosExpirados) {
            try {
                // Remover arquivo CSV ou PDF se existir
                if (relatorio.getCaminhoArquivo() != null) {
                    Path arquivoPath = Paths.get(relatorio.getCaminhoArquivo());
                    if (Files.exists(arquivoPath)) {
                        Files.delete(arquivoPath);
                        logger.debug("Arquivo {} removido: {}", relatorio.getFormato(), relatorio.getCaminhoArquivo());
                    }
                }
                
                // Remover registro do banco
                relatorioRepository.delete(relatorio);
                removidos++;
                
            } catch (IOException e) {
                logger.error("Erro de I/O ao remover arquivo do relatório expirado {}: {}", 
                    relatorio.getId(), e.getMessage(), e);
            } catch (SecurityException e) {
                logger.error("Erro de segurança ao remover arquivo do relatório expirado {}: {}", 
                    relatorio.getId(), e.getMessage(), e);
            } catch (DataAccessException e) {
                logger.error("Erro ao remover registro do relatório expirado {}: {}", 
                    relatorio.getId(), e.getMessage(), e);
            }
        }
        
        if (removidos > 0) {
            logger.info("Limpeza concluída: {} relatórios expirados removidos", removidos);
        } else {
            logger.debug("Nenhum relatório expirado encontrado para remoção");
        }
    }
}
