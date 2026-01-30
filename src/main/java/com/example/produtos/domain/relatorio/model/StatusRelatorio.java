package com.example.produtos.domain.relatorio.model;

/**
 * Enum que representa os possíveis status de um relatório.
 * 
 * Estados possíveis:
 * - PENDENTE: Relatório foi solicitado mas ainda não iniciou processamento
 * - PROCESSANDO: Relatório está sendo gerado
 * - PRONTO: Relatório foi gerado com sucesso e está disponível para download
 * - EXPIRADO: Relatório expirou (24 horas após conclusão) e não está mais disponível
 * - ERRO: Erro ocorreu durante a geração do relatório (timeout ou outro erro)
 */
public enum StatusRelatorio {
    PENDENTE,
    PROCESSANDO,
    PRONTO,
    EXPIRADO,
    ERRO
}
