package com.example.produtos.shared.util;

import com.example.produtos.domain.produto.model.Produto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitários para CsvGenerator.
 */
@DisplayName("CsvGenerator Tests")
class CsvGeneratorTest {
    
    @TempDir
    Path tempDir;
    
    @Test
    @DisplayName("Deve gerar CSV com cabeçalhos e dados de produtos")
    void deveGerarCsvComProdutos() throws IOException {
        // Given
        List<Produto> produtos = criarProdutos();
        Path arquivoCsv = tempDir.resolve("teste.csv");
        
        // When
        CsvGenerator.gerarCsv(produtos, arquivoCsv);
        
        // Then
        assertThat(Files.exists(arquivoCsv)).isTrue();
        String conteudo = Files.readString(arquivoCsv);
        assertThat(conteudo).contains("id,nome,descricao,preco,quantidadeEstoque,ativo,dataCriacao,dataAtualizacao");
        assertThat(conteudo).contains("Produto A");
        assertThat(conteudo).contains("Produto B");
    }
    
    @Test
    @DisplayName("Deve gerar CSV vazio com apenas cabeçalhos quando não há produtos")
    void deveGerarCsvVazio() throws IOException {
        // Given
        List<Produto> produtos = new ArrayList<>();
        Path arquivoCsv = tempDir.resolve("vazio.csv");
        
        // When
        CsvGenerator.gerarCsv(produtos, arquivoCsv);
        
        // Then
        assertThat(Files.exists(arquivoCsv)).isTrue();
        String conteudo = Files.readString(arquivoCsv);
        assertThat(conteudo).contains("id,nome,descricao,preco,quantidadeEstoque,ativo,dataCriacao,dataAtualizacao");
        // Deve ter apenas uma linha (cabeçalhos)
        assertThat(conteudo.split("\n").length).isEqualTo(1);
    }
    
    @Test
    @DisplayName("Deve ordenar produtos alfabeticamente por nome usando locale pt-BR")
    void deveOrdenarProdutosAlfabeticamente() throws IOException {
        // Given
        List<Produto> produtos = criarProdutosComAcentos();
        Path arquivoCsv = tempDir.resolve("ordenado.csv");
        
        // When
        CsvGenerator.gerarCsv(produtos, arquivoCsv);
        
        // Then
        String conteudo = Files.readString(arquivoCsv);
        int posicaoAcao = conteudo.indexOf("Ação");
        int posicaoZebra = conteudo.indexOf("Zebra");
        assertThat(posicaoAcao).isLessThan(posicaoZebra);
    }
    
    @Test
    @DisplayName("Deve formatar datas em ISO 8601 UTC")
    void deveFormatarDatasIso8601() throws IOException {
        // Given
        List<Produto> produtos = criarProdutos();
        Path arquivoCsv = tempDir.resolve("datas.csv");
        
        // When
        CsvGenerator.gerarCsv(produtos, arquivoCsv);
        
        // Then
        String conteudo = Files.readString(arquivoCsv);
        assertThat(conteudo).contains("T"); // Formato ISO 8601
        assertThat(conteudo).contains("Z"); // UTC timezone
    }
    
    @Test
    @DisplayName("Deve gerar CSV como String")
    void deveGerarCsvComoString() throws IOException {
        // Given
        List<Produto> produtos = criarProdutos();
        
        // When
        String csvString = CsvGenerator.gerarCsvComoString(produtos);
        
        // Then
        assertThat(csvString).isNotNull();
        assertThat(csvString).contains("id,nome,descricao");
        assertThat(csvString).contains("Produto A");
    }
    
    private List<Produto> criarProdutos() {
        List<Produto> produtos = new ArrayList<>();
        
        Produto produto1 = new Produto();
        produto1.setNome("Produto B");
        produto1.setPreco(new BigDecimal("200.50"));
        produto1.setQuantidadeEstoque(20);
        produto1.setAtivo(true);
        produto1.setDataCriacao(LocalDateTime.now());
        produto1.setDataAtualizacao(LocalDateTime.now());
        produtos.add(produto1);
        
        Produto produto2 = new Produto();
        produto2.setNome("Produto A");
        produto2.setPreco(new BigDecimal("100.00"));
        produto2.setQuantidadeEstoque(10);
        produto2.setAtivo(true);
        produto2.setDataCriacao(LocalDateTime.now());
        produto2.setDataAtualizacao(LocalDateTime.now());
        produtos.add(produto2);
        
        return produtos;
    }
    
    private List<Produto> criarProdutosComAcentos() {
        List<Produto> produtos = new ArrayList<>();
        
        Produto produto1 = new Produto();
        produto1.setNome("Zebra");
        produto1.setPreco(new BigDecimal("100.00"));
        produto1.setQuantidadeEstoque(10);
        produto1.setAtivo(true);
        produtos.add(produto1);
        
        Produto produto2 = new Produto();
        produto2.setNome("Ação");
        produto2.setPreco(new BigDecimal("200.00"));
        produto2.setQuantidadeEstoque(20);
        produto2.setAtivo(true);
        produtos.add(produto2);
        
        return produtos;
    }
}
