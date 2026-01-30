package com.example.produtos.domain.relatorio.model;

/**
 * Enum que representa os formatos disponíveis para relatórios.
 * 
 * Valores:
 * - CSV: Formato CSV (RFC 4180)
 * - PDF: Formato PDF (tabela formatada)
 * 
 * O formato é especificado via query parameter `formato` na solicitação 
 * (case-insensitive, padrão CSV).
 */
public enum FormatoRelatorio {
    CSV,
    PDF
}
