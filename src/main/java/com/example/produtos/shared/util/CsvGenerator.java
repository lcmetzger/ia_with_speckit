package com.example.produtos.shared.util;

import com.example.produtos.domain.produto.model.Produto;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Collator;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Utilitário para geração de arquivos CSV seguindo padrão RFC 4180.
 * 
 * Funcionalidades:
 * - Geração de CSV com cabeçalhos e dados de produtos
 * - Ordenação alfabética por nome usando locale pt-BR
 * - Formatação de datas em ISO 8601 UTC
 * - Suporte a CSV vazio (apenas cabeçalhos)
 */
public class CsvGenerator {
    
    private static final String[] CSV_HEADERS = {
        "id", "nome", "descricao", "preco", "quantidadeEstoque", "ativo", 
        "dataCriacao", "dataAtualizacao"
    };
    
    private static final DateTimeFormatter ISO_8601_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");
    
    private static final Collator PT_BR_COLLATOR = 
        Collator.getInstance(Locale.forLanguageTag("pt-BR"));
    
    /**
     * Gera arquivo CSV com produtos ordenados alfabeticamente por nome.
     * 
     * @param produtos Lista de produtos a serem incluídos no CSV
     * @param outputPath Caminho do arquivo CSV a ser gerado
     * @throws IOException Se ocorrer erro ao escrever o arquivo
     */
    public static void gerarCsv(List<Produto> produtos, Path outputPath) throws IOException {
        // Ordenar produtos alfabeticamente por nome usando locale pt-BR
        List<Produto> produtosOrdenados = produtos.stream()
            .sorted((p1, p2) -> {
                String nome1 = p1.getNome() != null ? p1.getNome() : "";
                String nome2 = p2.getNome() != null ? p2.getNome() : "";
                return PT_BR_COLLATOR.compare(nome1, nome2);
            })
            .toList();
        
        // Criar diretório se não existir
        Files.createDirectories(outputPath.getParent());
        
        // Gerar CSV
        try (Writer writer = Files.newBufferedWriter(outputPath);
             CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.RFC4180)) {
            
            // Escrever cabeçalhos
            csvPrinter.printRecord((Object[]) CSV_HEADERS);
            
            // Escrever dados dos produtos (mesmo se lista vazia, cabeçalhos já foram escritos)
            for (Produto produto : produtosOrdenados) {
                csvPrinter.printRecord(
                    produto.getId().toString(),
                    produto.getNome(),
                    produto.getDescricao() != null ? produto.getDescricao() : "",
                    formatarPreco(produto.getPreco()),
                    produto.getQuantidadeEstoque(),
                    produto.getAtivo(),
                    formatarData(produto.getDataCriacao()),
                    formatarData(produto.getDataAtualizacao())
                );
            }
            
            csvPrinter.flush();
        }
    }
    
    /**
     * Gera conteúdo CSV como String (útil para testes).
     * 
     * @param produtos Lista de produtos a serem incluídos no CSV
     * @return Conteúdo CSV como String
     * @throws IOException Se ocorrer erro ao gerar CSV
     */
    public static String gerarCsvComoString(List<Produto> produtos) throws IOException {
        // Ordenar produtos alfabeticamente por nome usando locale pt-BR
        List<Produto> produtosOrdenados = produtos.stream()
            .sorted((p1, p2) -> {
                String nome1 = p1.getNome() != null ? p1.getNome() : "";
                String nome2 = p2.getNome() != null ? p2.getNome() : "";
                return PT_BR_COLLATOR.compare(nome1, nome2);
            })
            .toList();
        
        StringWriter stringWriter = new StringWriter();
        
        try (CSVPrinter csvPrinter = new CSVPrinter(stringWriter, CSVFormat.RFC4180)) {
            // Escrever cabeçalhos
            csvPrinter.printRecord((Object[]) CSV_HEADERS);
            
            // Escrever dados dos produtos
            for (Produto produto : produtosOrdenados) {
                csvPrinter.printRecord(
                    produto.getId().toString(),
                    produto.getNome(),
                    produto.getDescricao() != null ? produto.getDescricao() : "",
                    formatarPreco(produto.getPreco()),
                    produto.getQuantidadeEstoque(),
                    produto.getAtivo(),
                    formatarData(produto.getDataCriacao()),
                    formatarData(produto.getDataAtualizacao())
                );
            }
            
            csvPrinter.flush();
        }
        
        return stringWriter.toString();
    }
    
    /**
     * Formata preço BigDecimal para String.
     * 
     * @param preco Preço a ser formatado
     * @return String formatada do preço
     */
    private static String formatarPreco(BigDecimal preco) {
        if (preco == null) {
            return "";
        }
        return preco.toString();
    }
    
    /**
     * Formata LocalDateTime para ISO 8601 UTC.
     * 
     * @param data Data a ser formatada
     * @return String formatada em ISO 8601 UTC (ex: "2026-01-27T10:30:00Z")
     */
    private static String formatarData(LocalDateTime data) {
        if (data == null) {
            return "";
        }
        return data.atOffset(ZoneOffset.UTC).format(ISO_8601_FORMATTER);
    }
}
