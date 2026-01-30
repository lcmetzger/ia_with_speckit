package com.example.produtos.shared.util;

import com.example.produtos.domain.produto.model.Produto;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Collator;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Utilitário para geração de arquivos PDF com tabela formatada em orientação paisagem.
 * 
 * Funcionalidades principais:
 * - Geração de PDF em orientação paisagem (largura maior que altura) para melhor visualização
 * - Título "Relatório de Produtos" centralizado no topo do PDF (fonte Helvetica Bold 14pt)
 * - Cálculo automático de larguras de coluna proporcionais ao conteúdo médio
 * - Coluna "Nome" reduzida em 20% para otimizar espaço disponível
 * - Colunas "Descrição", "Preço" e "Qtd Estoque" reduzidas em 20% para deslocá-las para a esquerda e otimizar uso do espaço horizontal
 * - Larguras mínimas reduzidas para colunas numéricas (Preço: 50f, Qtd Estoque: 40f) para evitar estouro da página
 * - Truncamento automático de colunas com sufixo "..." quando excedem largura disponível
 * - Omissão automática de campos de data quando necessário para melhorar layout
 * - Suporte a múltiplas páginas com cabeçalhos repetidos quando necessário
 * - Otimização automática de layout (redução de fonte/espaçamento) como fallback
 * - Tabela formatada contendo campos dos produtos (sem coluna ID)
 * - Mesma estrutura de dados do CSV (mesmos campos, mesma ordenação alfabética)
 * - Formatação otimizada para PDF (layout de tabela, possivelmente cabeçalho/rodapé)
 * - Ordenação alfabética por nome usando locale pt-BR
 * - Formatação de datas em ISO 8601 UTC
 * - Suporte a PDF vazio (apenas cabeçalho de tabela)
 * 
 * Algoritmos de Layout:
 * - Larguras proporcionais: Calcula largura média necessária por coluna baseado no conteúdo real,
 *   aplica larguras mínimas para campos numéricos, e distribui espaço restante proporcionalmente
 *   para campos de texto
 * - Truncamento: Trunca texto com sufixo "..." quando excede largura disponível da coluna,
 *   usando cálculo preciso de largura de texto com fonte padrão (10pt)
 * - Omissão de datas: Calcula automaticamente se todas as colunas cabem sem truncamento ou
 *   sobreposição. Se não couberem, omite campos de data para garantir que campos essenciais
 *   sejam exibidos completamente
 * - Múltiplas páginas: Cria novas páginas dinamicamente quando altura insuficiente, mantendo
 *   cabeçalhos em cada página
 * - Otimização de layout: Reduz fonte (até mínimo de 8pt) e espaçamento entre linhas quando
 *   necessário para maximizar uso do espaço disponível
 * 
 * Nota: A coluna ID foi removida do relatório PDF conforme requisitos. Todas as demais colunas
 * (Nome, Descrição, Preço, Qtd. Estoque, e opcionalmente datas) são truncadas com "..." quando
 * excedem a largura disponível da coluna.
 */
public class PdfGenerator {
    
    private static final String[] PDF_HEADERS = {
        "Nome", "Descrição", "Preço", "Qtd Estoque", 
        "Data Criação", "Data Atualização"
    };
    
    private static final DateTimeFormatter ISO_8601_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");
    
    private static final DateTimeFormatter BRASIL_FORMATTER = 
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            .withLocale(Locale.forLanguageTag("pt-BR"));
    
    private static final Collator PT_BR_COLLATOR = 
        Collator.getInstance(Locale.forLanguageTag("pt-BR"));
    
    private static final float MARGIN = 50;
    private static final float ROW_HEIGHT = 20;
    private static final float HEADER_HEIGHT = 25;
    private static final int FONT_SIZE = 10;
    private static final int HEADER_FONT_SIZE = 11;
    
    // Larguras mínimas para campos numéricos (em pontos)
    // Reduzidas para evitar estouro da página em orientação paisagem:
    // - Preço: 60f → 50f (redução de 17%) para otimizar espaço
    // - Qtd Estoque: 50f → 40f (redução de 20%) para otimizar espaço
    private static final float MIN_WIDTH_PRECO = 50f;
    private static final float MIN_WIDTH_QUANTIDADE = 40f;
    
    /**
     * Enum para alinhamento de texto em colunas.
     */
    private enum Alinhamento {
        ESQUERDA,
        DIREITA
    }
    
    /**
     * Classe interna para gerenciar configuração de layout durante geração do PDF.
     */
    private static class ConfiguracaoLayout {
        int fontSize = 10;
        float lineSpacing = 1.2f;
        boolean incluirDatas = true;
        float[] largurasColunas;
        float larguraDisponivel;
        float alturaDisponivel;
        java.util.Map<Integer, Integer> fontesPorColuna = new java.util.HashMap<>();
        
        /**
         * Otimiza configuração de layout reduzindo fonte e espaçamento quando necessário.
         * 
         * @param larguraNecessaria Largura total necessária para colunas
         * @param alturaNecessaria Altura total necessária para linhas
         * @return Esta instância para encadeamento
         */
        ConfiguracaoLayout otimizar(float larguraNecessaria, float alturaNecessaria) {
            // 1. Tentar omitir datas se ainda não foi feito
            if (incluirDatas && larguraNecessaria > larguraDisponivel) {
                incluirDatas = false;
                return this; // Recalcular será necessário
            }
            
            // 2. Reduzir fonte se necessário (mínimo 8pt)
            if (fontSize > 8 && larguraNecessaria > larguraDisponivel) {
                fontSize--;
                return this; // Recalcular será necessário
            }
            
            // 3. Reduzir espaçamento entre linhas se necessário (mínimo 1.0)
            if (lineSpacing > 1.0f && alturaNecessaria > alturaDisponivel) {
                lineSpacing -= 0.1f;
                if (lineSpacing < 1.0f) {
                    lineSpacing = 1.0f;
                }
            }
            
            return this;
        }
    }
    
    /**
     * Classe interna para armazenar informações sobre cada coluna do relatório.
     */
    private static class ColunaInfo {
        String nome;
        float larguraMedia;
        float larguraMinima;
        boolean isNumerico;
        boolean isOpcional;
        Alinhamento alinhamento;
        boolean permiteFonteReduzida;
        
        ColunaInfo(String nome, float larguraMedia, float larguraMinima, boolean isNumerico, 
                   boolean isOpcional, Alinhamento alinhamento, boolean permiteFonteReduzida) {
            this.nome = nome;
            this.larguraMedia = larguraMedia;
            this.larguraMinima = larguraMinima;
            this.isNumerico = isNumerico;
            this.isOpcional = isOpcional;
            this.alinhamento = alinhamento;
            this.permiteFonteReduzida = permiteFonteReduzida;
        }
    }
    
    // Fontes Standard14 reutilizáveis para evitar problemas com escaneamento de fontes do sistema
    // Inicialização lazy para evitar problemas na inicialização estática
    private static PDType1Font getFontNormal() throws IOException {
        return new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    }
    
    private static PDType1Font getFontBold() throws IOException {
        return new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
    }
    
    /**
     * Cria um PDRectangle em orientação paisagem (largura maior que altura) para A4.
     * 
     * A4 retrato: largura = 595.28 pontos, altura = 841.89 pontos
     * A4 paisagem: largura = 841.89 pontos, altura = 595.28 pontos
     * 
     * @return PDRectangle em orientação paisagem
     */
    private static PDRectangle criarA4Paisagem() {
        // A4 paisagem: inverter largura e altura do A4 retrato
        return new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth());
    }
    
    /**
     * Gera arquivo PDF com produtos ordenados alfabeticamente por nome em orientação paisagem.
     * 
     * O PDF é gerado em orientação paisagem (largura maior que altura) para melhor visualização
     * dos dados e evitar sobreposição de cabeçalhos e truncamento de dados.
     * 
     * Quando há mais de 10.000 produtos, o processamento é dividido em lotes de até 10.000 produtos
     * por página. Cada página mantém orientação paisagem e inclui cabeçalhos repetidos para facilitar
     * a leitura. Isso garante que o tempo de geração permaneça dentro do limite de 30 segundos por página.
     * 
     * @param produtos Lista de produtos a serem incluídos no PDF
     * @param outputPath Caminho do arquivo PDF a ser gerado
     * @throws IOException Se ocorrer erro ao escrever o arquivo
     */
    public static void gerarPdf(List<Produto> produtos, Path outputPath) throws IOException {
        // Tentar inicializar fontes antes de começar para detectar problemas cedo
        try {
            getFontNormal();
            getFontBold();
        } catch (ExceptionInInitializerError e) {
            throw new IOException("Erro ao inicializar fontes PDF. Pode ser causado por fontes incompatíveis do sistema. " +
                "Tente atualizar o PDFBox ou verificar as fontes do sistema.", e);
        } catch (IOException e) {
            throw new IOException("Erro ao inicializar fontes PDF: " + e.getMessage(), e);
        }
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
        
        // Gerar PDF em orientação paisagem
        // Criando PDRectangle em paisagem (largura maior que altura) usando A4
        try (PDDocument document = new PDDocument()) {
            // Processar produtos em lotes de até 10.000 quando há mais de 10.000 produtos
            int tamanhoLote = 10000;
            int totalProdutos = produtosOrdenados.size();
            
            if (totalProdutos > tamanhoLote) {
                // Processar em lotes
                processarEmLotes(document, produtosOrdenados, tamanhoLote);
            } else {
                // Processar todos de uma vez (menos de 10.000 produtos)
                processarLoteUnico(document, produtosOrdenados);
            }
            
            document.save(outputPath.toFile());
        }
    }
    
    /**
     * Processa produtos em lotes de até 10.000 produtos, criando uma página para cada lote.
     * 
     * Cada lote é processado em uma página separada com cabeçalhos repetidos.
     * 
     * @param document Documento PDF
     * @param produtosOrdenados Lista completa de produtos ordenados
     * @param tamanhoLote Tamanho máximo do lote (10.000)
     * @throws IOException Se ocorrer erro ao processar lotes
     */
    private static void processarEmLotes(PDDocument document, List<Produto> produtosOrdenados, 
                                        int tamanhoLote) throws IOException {
        int totalProdutos = produtosOrdenados.size();
        int numeroLote = 0;
        
        for (int inicio = 0; inicio < totalProdutos; inicio += tamanhoLote) {
            int fim = Math.min(inicio + tamanhoLote, totalProdutos);
            List<Produto> lote = produtosOrdenados.subList(inicio, fim);
            
            // Criar nova página para este lote em orientação paisagem
            PDRectangle a4Landscape = criarA4Paisagem();
            PDPage page = new PDPage(a4Landscape);
            document.addPage(page);
            
            // Processar lote nesta página
            processarLoteNaPagina(document, page, lote, numeroLote);
            
            numeroLote++;
        }
    }
    
    /**
     * Processa todos os produtos em uma única página (quando há menos de 10.000 produtos).
     * 
     * @param document Documento PDF
     * @param produtosOrdenados Lista completa de produtos ordenados
     * @throws IOException Se ocorrer erro ao processar
     */
    private static void processarLoteUnico(PDDocument document, List<Produto> produtosOrdenados) throws IOException {
        PDRectangle a4Landscape = criarA4Paisagem();
        PDPage page = new PDPage(a4Landscape);
        document.addPage(page);
        
        processarLoteNaPagina(document, page, produtosOrdenados, 0);
    }
    
    /**
     * Processa um lote de produtos em uma página específica.
     * 
     * @param document Documento PDF
     * @param page Página onde processar o lote
     * @param produtosLote Lista de produtos do lote
     * @param numeroLote Número do lote (para logging, começa em 0)
     * @throws IOException Se ocorrer erro ao processar
     */
    private static void processarLoteNaPagina(PDDocument document, PDPage page, 
                                             List<Produto> produtosLote, int numeroLote) throws IOException {
        float pageWidth = page.getMediaBox().getWidth();
        float pageHeight = page.getMediaBox().getHeight();
        float tableWidth = pageWidth - (2 * MARGIN);
        
        // Calcular se deve incluir datas baseado em espaço disponível
        boolean incluirDatas = calcularSeIncluirDatas(produtosLote, tableWidth);
        
        // Calcular larguras proporcionais baseadas no conteúdo real
        float[] columnWidths = calcularLargurasColunas(tableWidth, produtosLote, incluirDatas);
        
        // Verificar se cabeçalhos cabem sem sobreposição
        PDType1Font fontBold = getFontBold();
        String[] headersParaUsar = incluirDatas ? PDF_HEADERS : obterCabecalhosSemDatas();
        if (!verificarCabecalhosCabem(headersParaUsar, columnWidths, fontBold, HEADER_FONT_SIZE)) {
            // Se ainda não cabem mesmo sem datas, recalcular sem datas
            incluirDatas = false;
            headersParaUsar = obterCabecalhosSemDatas();
            columnWidths = calcularLargurasColunas(tableWidth, produtosLote, false);
        }
        
        // Criar configuração de layout inicial
        ConfiguracaoLayout config = new ConfiguracaoLayout();
        config.incluirDatas = incluirDatas;
        config.larguraDisponivel = tableWidth;
        config.alturaDisponivel = pageHeight - (2 * MARGIN) - HEADER_HEIGHT;
        
        // Otimizar layout se necessário (reduzir fonte/espaçamento)
        float larguraNecessaria = calcularLarguraTotal(columnWidths);
        config.otimizar(larguraNecessaria, config.alturaDisponivel);
        
        // Se otimização mudou incluirDatas, recalcular larguras
        if (config.incluirDatas != incluirDatas) {
            incluirDatas = config.incluirDatas;
            headersParaUsar = incluirDatas ? PDF_HEADERS : obterCabecalhosSemDatas();
            columnWidths = calcularLargurasColunas(tableWidth, produtosLote, incluirDatas);
        }
        
        config.largurasColunas = columnWidths;
        
        // Desenhar página
        float yPosition = pageHeight - MARGIN;
        
        PDPageContentStream contentStream = new PDPageContentStream(document, page);
        // Desenhar título centralizado antes do cabeçalho da tabela
        yPosition = desenharTitulo(contentStream, yPosition, pageWidth);
        // Desenhar cabeçalho da tabela (sempre em cada página)
        yPosition = desenharCabecalho(contentStream, yPosition, columnWidths, tableWidth, incluirDatas);
        
        // Desenhar linhas de dados com suporte a múltiplas páginas
        // O método desenharLinhasDadosComPaginacao fecha o stream quando cria nova página
        desenharLinhasDadosComPaginacao(document, contentStream, produtosLote, 
                                       yPosition, columnWidths, incluirDatas, config);
        
        // Fechar stream se ainda estiver aberto (caso não tenha criado nova página)
        if (contentStream != null) {
            try {
                contentStream.close();
            } catch (IOException e) {
                // Stream já pode estar fechado, ignorar
            }
        }
    }
    
    /**
     * Calcula largura média necessária para cada coluna baseado no conteúdo real dos dados.
     * 
     * Este método analisa o conteúdo real de cada produto para determinar a largura média
     * necessária para cada coluna. Para cada coluna, calcula a largura média de todos os
     * valores usando a fonte especificada. Se não houver dados, usa a largura do cabeçalho
     * como referência.
     * 
     * @param produtos Lista de produtos para calcular larguras médias
     * @param font Fonte a ser usada para cálculo de largura de texto
     * @param fontSize Tamanho da fonte em pontos
     * @return Array com larguras médias necessárias para cada coluna (em pontos)
     * @throws IOException Se houver erro ao calcular larguras usando a fonte
     */
    private static float[] calcularLargurasMedias(List<Produto> produtos, PDType1Font font, int fontSize) throws IOException {
        float[] largurasMedias = new float[PDF_HEADERS.length];
        
        // Calcular largura média para cada coluna baseado no conteúdo dos produtos
        for (int i = 0; i < PDF_HEADERS.length; i++) {
            float soma = 0;
            int count = 0;
            
            for (Produto produto : produtos) {
                String valor = obterValorColuna(produto, i);
                if (valor != null && !valor.isEmpty()) {
                    float larguraTexto = font.getStringWidth(valor) / 1000f * fontSize;
                    soma += larguraTexto;
                    count++;
                }
            }
            
            // Largura média ou largura do cabeçalho se não houver dados
            if (count > 0) {
                largurasMedias[i] = soma / count;
            } else {
                largurasMedias[i] = font.getStringWidth(PDF_HEADERS[i]) / 1000f * fontSize;
            }
            
            // Garantir que pelo menos a largura do cabeçalho seja considerada
            float larguraCabecalho = font.getStringWidth(PDF_HEADERS[i]) / 1000f * fontSize;
            if (largurasMedias[i] < larguraCabecalho) {
                largurasMedias[i] = larguraCabecalho;
            }
        }
        
        return largurasMedias;
    }
    
    /**
     * Obtém o valor de uma coluna específica de um produto.
     * Nota: Coluna "ID" foi removida. Coluna "Ativo" foi removida anteriormente.
     */
    private static String obterValorColuna(Produto produto, int indiceColuna) {
        return switch (indiceColuna) {
            case 0 -> produto.getNome() != null ? produto.getNome() : "";
            case 1 -> produto.getDescricao() != null ? produto.getDescricao() : "";
            case 2 -> formatarPreco(produto.getPreco());
            case 3 -> String.valueOf(produto.getQuantidadeEstoque());
            case 4 -> formatarData(produto.getDataCriacao());
            case 5 -> formatarData(produto.getDataAtualizacao());
            default -> "";
        };
    }
    
    /**
     * Aplica larguras mínimas garantidas para campos numéricos.
     * 
     * Garante que campos numéricos (Preço, Quantidade) tenham largura mínima suficiente
     * para legibilidade, mesmo que o conteúdo médio seja menor. Isso previne colunas muito
     * estreitas que dificultariam a leitura de números.
     * 
     * Larguras mínimas reduzidas para evitar estouro da página em orientação paisagem:
     * - Preço: 50f pontos (reduzido de 60f)
     * - Qtd Estoque: 40f pontos (reduzido de 50f)
     * 
     * @param largurasMedias Larguras médias calculadas baseadas no conteúdo
     * @return Array com larguras mínimas aplicadas (em pontos)
     */
    private static float[] aplicarLargurasMinimas(float[] largurasMedias) {
        float[] largurasComMinimos = largurasMedias.clone();
        
        // Preço (índice 2)
        if (largurasComMinimos[2] < MIN_WIDTH_PRECO) {
            largurasComMinimos[2] = MIN_WIDTH_PRECO;
        }
        
        // Quantidade (índice 3)
        if (largurasComMinimos[3] < MIN_WIDTH_QUANTIDADE) {
            largurasComMinimos[3] = MIN_WIDTH_QUANTIDADE;
        }
        
        return largurasComMinimos;
    }
    
    /**
     * Distribui espaço restante proporcionalmente para campos de texto (nome, descrição).
     * 
     * Após aplicar larguras mínimas para campos numéricos, distribui o espaço restante
     * proporcionalmente entre os campos de texto (nome e descrição) baseado em suas
     * larguras médias. Isso otimiza o uso do espaço horizontal disponível em paisagem.
     * 
     * @param largurasComMinimos Larguras com mínimos aplicados para campos numéricos
     * @param larguraTotal Largura total disponível na tabela (em pontos)
     * @return Array com larguras finais distribuídas, otimizando espaço para campos de texto
     */
    private static float[] distribuirEspacoRestante(float[] largurasComMinimos, float larguraTotal) {
        float[] largurasFinais = largurasComMinimos.clone();
        
        // Calcular largura total já usada
        float larguraUsada = 0;
        for (float largura : largurasFinais) {
            larguraUsada += largura;
        }
        
        // Se não há espaço restante, retornar como está
        if (larguraUsada >= larguraTotal) {
            return largurasFinais;
        }
        
        float espacoRestante = larguraTotal - larguraUsada;
        
        // Identificar campos de texto que podem receber espaço extra (Nome=0, Descrição=1)
        float somaTextos = largurasFinais[0] + largurasFinais[1];
        
        if (somaTextos > 0) {
            // Distribuir proporcionalmente ao tamanho atual
            float proporcaoNome = largurasFinais[0] / somaTextos;
            float proporcaoDescricao = largurasFinais[1] / somaTextos;
            
            largurasFinais[0] += espacoRestante * proporcaoNome;
            largurasFinais[1] += espacoRestante * proporcaoDescricao;
        } else {
            // Se não há textos, distribuir igualmente entre nome e descrição
            largurasFinais[0] += espacoRestante / 2;
            largurasFinais[1] += espacoRestante / 2;
        }
        
        return largurasFinais;
    }
    
    /**
     * Verifica se cabeçalhos cabem nas larguras calculadas sem sobreposição.
     * 
     * @param headers Array de cabeçalhos
     * @param largurasColunas Array de larguras das colunas
     * @param font Fonte a ser usada
     * @param fontSize Tamanho da fonte
     * @return true se todos os cabeçalhos cabem, false caso contrário
     */
    private static boolean verificarCabecalhosCabem(String[] headers, float[] largurasColunas, 
                                                     PDType1Font font, int fontSize) throws IOException {
        for (int i = 0; i < headers.length && i < largurasColunas.length; i++) {
            float larguraTexto = font.getStringWidth(headers[i]) / 1000f * fontSize;
            if (larguraTexto > largurasColunas[i]) {
                return false; // Cabeçalho não cabe na largura disponível
            }
        }
        return true;
    }
    
    /**
     * Verifica se largura total das colunas cabe na largura disponível.
     * 
     * @param largurasColunas Array com larguras das colunas
     * @param larguraDisponivel Largura disponível na página
     * @return true se todas as colunas cabem, false caso contrário
     */
    private static boolean calcularSeColunasCabem(float[] largurasColunas, float larguraDisponivel) {
        float larguraTotal = 0;
        for (float largura : largurasColunas) {
            larguraTotal += largura;
        }
        return larguraTotal <= larguraDisponivel;
    }
    
    /**
     * Calcula se deve incluir campos de data baseado em cálculo automático de espaço.
     * 
     * Este método implementa a lógica de decisão automática conforme FR-009:
     * 1. Calcula larguras médias necessárias para todas as colunas incluindo datas
     * 2. Aplica larguras mínimas para campos numéricos
     * 3. Verifica se cabeçalhos cabem sem sobreposição
     * 4. Verifica se largura total das colunas cabe na largura disponível
     * 
     * Se qualquer verificação falhar, retorna false para omitir campos de data,
     * garantindo que campos essenciais sejam exibidos completamente (FR-006).
     * 
     * @param produtos Lista de produtos para calcular necessidades de espaço
     * @param larguraDisponivel Largura disponível na página (largura da página - 2 * margem)
     * @return true se deve incluir datas (há espaço suficiente), false caso contrário
     * @throws IOException Se houver erro ao calcular larguras usando fontes
     */
    private static boolean calcularSeIncluirDatas(List<Produto> produtos, float larguraDisponivel) throws IOException {
        PDType1Font fontNormal = getFontNormal();
        PDType1Font fontBold = getFontBold();
        
        // Calcular larguras médias com todas as colunas (incluindo datas)
        float[] largurasMediasComDatas = calcularLargurasMedias(produtos, fontNormal, FONT_SIZE);
        
        // Aplicar mínimos
        float[] largurasComMinimos = aplicarLargurasMinimas(largurasMediasComDatas);
        
        // Verificar se cabeçalhos cabem
        if (!verificarCabecalhosCabem(PDF_HEADERS, largurasComMinimos, fontBold, HEADER_FONT_SIZE)) {
            return false; // Cabeçalhos não cabem, omitir datas
        }
        
        // Verificar se largura total cabe
        if (!calcularSeColunasCabem(largurasComMinimos, larguraDisponivel)) {
            return false; // Colunas não cabem, omitir datas
        }
        
        return true; // Tudo cabe, incluir datas
    }
    
    /**
     * Calcula larguras das colunas proporcionalmente baseado no conteúdo médio.
     * 
     * As colunas Nome (índice 0), Descrição (índice 1), Preço (índice 2) e Qtd Estoque (índice 3)
     * têm suas larguras reduzidas em 20% (fator 0.8) após o cálculo inicial de larguras médias.
     * O espaço liberado é redistribuído proporcionalmente para outras colunas através do método
     * distribuirEspacoRestante(), priorizando campos de texto como Descrição e campos de data
     * quando incluídos.
     * 
     * @param tableWidth Largura total disponível para a tabela
     * @param produtos Lista de produtos para calcular proporções
     * @param incluirDatas Se deve incluir campos de data
     * @return Array com larguras calculadas para cada coluna (sem datas se incluirDatas=false)
     */
    private static float[] calcularLargurasColunas(float tableWidth, List<Produto> produtos, boolean incluirDatas) throws IOException {
        PDType1Font fontNormal = getFontNormal();
        
        // Determinar quantas colunas vamos usar
        // PDF_HEADERS agora tem 6 elementos (sem "ID", sem "Ativo"): Nome, Descrição, Preço, Qtd Estoque, Data Criação, Data Atualização
        int numColunas = incluirDatas ? PDF_HEADERS.length : PDF_HEADERS.length - 2; // -2 para remover datas
        
        // 1. Calcular larguras médias baseadas no conteúdo real
        float[] largurasMediasCompletas = calcularLargurasMedias(produtos, fontNormal, FONT_SIZE);
        
        // 2. Filtrar colunas de data se necessário
        float[] largurasMedias;
        if (incluirDatas) {
            largurasMedias = largurasMediasCompletas;
        } else {
            // Remover últimas 2 colunas (datas)
            largurasMedias = new float[numColunas];
            System.arraycopy(largurasMediasCompletas, 0, largurasMedias, 0, numColunas);
        }
        
        // 3. Aplicar redução de 20% na coluna Nome (índice 0)
        // Conforme requisito: reduzir largura da coluna Nome em 20% para otimizar espaço
        float larguraNomeOriginal = largurasMedias[0];
        float larguraNomeReduzida = larguraNomeOriginal * 0.8f;
        float espacoLiberado = larguraNomeOriginal * 0.2f;
        largurasMedias[0] = larguraNomeReduzida;
        
        // 3.1. Aplicar redução de 20% nas colunas Descrição (índice 1), Preço (índice 2) e Qtd Estoque (índice 3)
        // Conforme requisito: deslocar essas colunas em 20% para a esquerda através da redução de suas larguras
        if (largurasMedias.length > 1) {
            largurasMedias[1] *= 0.8f;  // Descrição (índice 1)
        }
        if (largurasMedias.length > 2) {
            largurasMedias[2] *= 0.8f;  // Preço (índice 2)
        }
        if (largurasMedias.length > 3) {
            largurasMedias[3] *= 0.8f;  // Qtd Estoque (índice 3)
        }
        
        // 4. Aplicar larguras mínimas para campos numéricos
        float[] largurasComMinimos = aplicarLargurasMinimas(largurasMedias);
        
        // 5. Normalizar para caber na largura total disponível
        float somaAtual = 0;
        for (float largura : largurasComMinimos) {
            somaAtual += largura;
        }
        
        // Escalar proporcionalmente se necessário
        if (somaAtual > tableWidth) {
            float fatorEscala = tableWidth / somaAtual;
            for (int i = 0; i < largurasComMinimos.length; i++) {
                largurasComMinimos[i] *= fatorEscala;
            }
        }
        
        // 6. Distribuir espaço restante para campos de texto (incluindo espaço liberado da coluna Nome)
        float[] largurasFinais = distribuirEspacoRestante(largurasComMinimos, tableWidth);
        
        return largurasFinais;
    }
    
    /**
     * Calcula larguras das colunas proporcionalmente baseado no conteúdo médio (método sobrecarregado).
     * 
     * @param tableWidth Largura total disponível para a tabela
     * @param produtos Lista de produtos para calcular proporções
     * @return Array com larguras calculadas para cada coluna (incluindo datas por padrão)
     */
    private static float[] calcularLargurasColunas(float tableWidth, List<Produto> produtos) throws IOException {
        return calcularLargurasColunas(tableWidth, produtos, true);
    }
    
    /**
     * Calcula larguras das colunas proporcionalmente (método sobrecarregado para compatibilidade).
     * Mantido para não quebrar código existente que não passa lista de produtos.
     * Nota: Coluna "ID" foi removida. Coluna "Ativo" foi removida anteriormente.
     */
    private static float[] calcularLargurasColunas(float tableWidth) {
        // Proporções padrão: Nome (25%), Descrição (25%), Preço (15%), 
        // Qtd Estoque (15%), Data Criação (10%), Data Atualização (10%)
        // Espaço anteriormente usado por "ID" (12%) e "Ativo" (5%) foi redistribuído proporcionalmente
        return new float[]{
            tableWidth * 0.25f,  // Nome
            tableWidth * 0.25f,  // Descrição
            tableWidth * 0.15f,  // Preço
            tableWidth * 0.15f,  // Qtd Estoque
            tableWidth * 0.10f,  // Data Criação
            tableWidth * 0.10f   // Data Atualização
        };
    }
    
    /**
     * Obtém array de cabeçalhos sem campos de data.
     */
    private static String[] obterCabecalhosSemDatas() {
        // Retornar apenas os 4 primeiros cabeçalhos (sem Data Criação e Data Atualização, sem ID, sem Ativo)
        return new String[]{
            PDF_HEADERS[0], // Nome
            PDF_HEADERS[1], // Descrição
            PDF_HEADERS[2], // Preço
            PDF_HEADERS[3]  // Qtd Estoque
        };
    }
    
    /**
     * Obtém o alinhamento para um cabeçalho específico.
     * 
     * @param header Nome do cabeçalho
     * @return Alinhamento (ESQUERDA para "Nome", "Descrição", DIREITA para "Preço", "Qtd Estoque", ESQUERDA para outros)
     */
    private static Alinhamento obterAlinhamentoCabecalho(String header) {
        return switch (header) {
            case "Preço", "Qtd Estoque" -> Alinhamento.DIREITA;
            case "Nome", "Descrição" -> Alinhamento.ESQUERDA;
            default -> Alinhamento.ESQUERDA;
        };
    }
    
    /**
     * Calcula posição X para alinhamento à esquerda.
     * 
     * @param xInicioColuna Posição X do início da coluna
     * @param padding Padding esquerdo (padrão 5 pontos)
     * @return Posição X calculada para alinhamento à esquerda
     */
    private static float calcularXEsquerda(float xInicioColuna, float padding) {
        return xInicioColuna + padding;
    }
    
    /**
     * Calcula posição X para alinhamento à direita.
     * 
     * @param xInicioColuna Posição X do início da coluna
     * @param larguraColuna Largura total da coluna
     * @param larguraTexto Largura do texto a ser alinhado
     * @param padding Padding direito (padrão 5 pontos)
     * @return Posição X calculada para alinhamento à direita
     */
    private static float calcularXDireita(float xInicioColuna, float larguraColuna, 
                                          float larguraTexto, float padding) {
        return xInicioColuna + larguraColuna - larguraTexto - padding;
    }
    
    /**
     * Trunca texto com sufixo "..." quando excede largura disponível.
     * 
     * Este método calcula a largura do texto usando a fonte especificada e trunca o texto
     * adicionando sufixo "..." quando necessário. O truncamento é baseado em cálculo preciso
     * de largura de texto para garantir que o texto truncado mais "..." caiba exatamente na
     * largura disponível.
     * 
     * @param texto Texto a ser truncado
     * @param larguraColuna Largura disponível para a coluna (em pontos)
     * @param font Fonte a ser usada para cálculo de largura
     * @param fontSize Tamanho da fonte em pontos (padrão 10pt)
     * @return Texto truncado com "..." se necessário, ou texto original se couber
     * @throws IOException Se houver erro ao calcular largura usando a fonte
     */
    private static String truncarTexto(String texto, float larguraColuna, PDType1Font font, int fontSize) throws IOException {
        if (texto == null || texto.isEmpty()) {
            return texto;
        }
        
        float larguraDisponivel = larguraColuna - 10; // Padding
        float larguraTexto = font.getStringWidth(texto) / 1000f * fontSize;
        
        // Se cabe completamente, retornar sem truncamento
        if (larguraTexto <= larguraDisponivel) {
            return texto;
        }
        
        // Calcular largura do sufixo "..."
        float larguraSufixo = font.getStringWidth("...") / 1000f * fontSize;
        float larguraDisponivelParaTexto = larguraDisponivel - larguraSufixo;
        
        // Encontrar posição de truncamento usando iteração binária
        int posicaoMaxima = texto.length();
        for (int i = texto.length(); i > 0; i--) {
            String textoTeste = texto.substring(0, i);
            float larguraTeste = font.getStringWidth(textoTeste) / 1000f * fontSize;
            if (larguraTeste <= larguraDisponivelParaTexto) {
                posicaoMaxima = i;
                break;
            }
        }
        
        return texto.substring(0, posicaoMaxima) + "...";
    }
    
    /**
     * Desenha título centralizado "Relatório de Produtos" no topo do PDF.
     * 
     * O título é desenhado usando fonte Helvetica Bold 14pt, centralizado horizontalmente
     * na página. Após desenhar o título, retorna a posição Y ajustada para acomodar o título
     * e o espaçamento de 20 pontos antes do cabeçalho da tabela.
     * 
     * @param contentStream Stream de conteúdo do PDF
     * @param yPosition Posição Y inicial (geralmente pageHeight - MARGIN)
     * @param pageWidth Largura total da página (em pontos)
     * @return Nova posição Y após desenhar título e espaçamento (yPosition - fontSize - 20)
     * @throws IOException Se houver erro ao desenhar o título
     */
    private static float desenharTitulo(PDPageContentStream contentStream, float yPosition, 
                                        float pageWidth) throws IOException {
        String titulo = "Relatório de Produtos";
        PDType1Font fontBold = getFontBold();
        int fontSize = 14;
        
        // Calcular largura do texto para centralização
        float textWidth = fontBold.getStringWidth(titulo) / 1000f * fontSize;
        float textX = (pageWidth - textWidth) / 2; // Centralizar horizontalmente
        
        // Desenhar título
        contentStream.setFont(fontBold, fontSize);
        contentStream.setNonStrokingColor(0, 0, 0);
        contentStream.beginText();
        contentStream.newLineAtOffset(textX, yPosition);
        contentStream.showText(titulo);
        contentStream.endText();
        
        // Retornar posição Y após título + espaçamento de 20 pontos
        return yPosition - fontSize - 20;
    }
    
    /**
     * Desenha cabeçalho da tabela.
     * 
     * @param contentStream Stream de conteúdo do PDF
     * @param yPosition Posição Y inicial
     * @param columnWidths Larguras das colunas
     * @param tableWidth Largura total da tabela
     * @param incluirDatas Se deve incluir cabeçalhos de data
     * @return Nova posição Y após desenhar cabeçalho
     */
    private static float desenharCabecalho(PDPageContentStream contentStream, float yPosition, 
                                          float[] columnWidths, float tableWidth, boolean incluirDatas) throws IOException {
        float xPosition = MARGIN;
        
        // Desenhar fundo do cabeçalho
        contentStream.setNonStrokingColor(0.8f, 0.8f, 0.8f);
        contentStream.addRect(MARGIN, yPosition - HEADER_HEIGHT, tableWidth, HEADER_HEIGHT);
        contentStream.fill();
        
        // Desenhar texto dos cabeçalhos
        PDType1Font fontBold = getFontBold();
        contentStream.setFont(fontBold, HEADER_FONT_SIZE);
        contentStream.setNonStrokingColor(0, 0, 0);
        
        String[] headersParaUsar = incluirDatas ? PDF_HEADERS : obterCabecalhosSemDatas();
        int numColunas = headersParaUsar.length;
        
        for (int i = 0; i < numColunas && i < columnWidths.length; i++) {
            String header = headersParaUsar[i];
            float textWidth = fontBold.getStringWidth(header) / 1000f * HEADER_FONT_SIZE;
            
            // Verificar se cabeçalho cabe na largura disponível antes de desenhar
            if (textWidth > columnWidths[i]) {
                // Se não cabe, ajustar largura da coluna para acomodar o cabeçalho
                // Isso garante que não haverá sobreposição
                columnWidths[i] = textWidth + 10; // Adicionar pequeno padding
            }
            
            // Calcular posição X baseado em alinhamento usando métodos auxiliares
            Alinhamento alinhamento = obterAlinhamentoCabecalho(header);
            float padding = 5f;
            float textX;
            
            if (alinhamento == Alinhamento.DIREITA) {
                textX = calcularXDireita(xPosition, columnWidths[i], textWidth, padding);
            } else {
                textX = calcularXEsquerda(xPosition, padding);
            }
            
            contentStream.beginText();
            contentStream.newLineAtOffset(textX, yPosition - 15);
            contentStream.showText(header);
            contentStream.endText();
            
            xPosition += columnWidths[i];
        }
        
        // Desenhar linha separadora
        contentStream.setStrokingColor(0, 0, 0);
        contentStream.setLineWidth(1);
        contentStream.moveTo(MARGIN, yPosition - HEADER_HEIGHT);
        contentStream.lineTo(MARGIN + tableWidth, yPosition - HEADER_HEIGHT);
        contentStream.stroke();
        
        return yPosition - HEADER_HEIGHT;
    }
    
    /**
     * Verifica se há altura suficiente para próxima linha.
     * 
     * @param yPosition Posição Y atual
     * @param alturaNecessaria Altura necessária para a linha
     * @return true se há altura suficiente, false caso contrário
     */
    private static boolean verificarAlturaDisponivel(float yPosition, float alturaNecessaria) {
        return (yPosition - alturaNecessaria) >= MARGIN;
    }
    
    /**
     * Desenha linhas de dados com suporte a múltiplas páginas.
     * 
     * @param document Documento PDF
     * @param contentStream Stream de conteúdo da página atual (será fechado e recriado se necessário)
     * @param produtos Lista de produtos
     * @param yPosition Posição Y inicial
     * @param columnWidths Larguras das colunas
     * @param incluirDatas Se deve incluir valores de data
     * @param config Configuração de layout
     */
    private static void desenharLinhasDadosComPaginacao(PDDocument document, PDPageContentStream contentStream,
                                                       List<Produto> produtos, float yPosition, float[] columnWidths,
                                                       boolean incluirDatas, ConfiguracaoLayout config) throws IOException {
        PDType1Font fontNormal = getFontNormal();
        contentStream.setFont(fontNormal, config.fontSize);
        // Altura da página A4 paisagem: 595.28 pontos
        float pageHeight = 595.28f;
        float tableWidth = calcularLarguraTotal(columnWidths);
        PDPage paginaAtual = document.getPage(document.getNumberOfPages() - 1);
        
        for (Produto produto : produtos) {
            String[] valores = prepararValoresProduto(produto, incluirDatas, columnWidths, fontNormal, config.fontSize);
            
            // Calcular altura máxima necessária para esta linha
            float alturaMaximaLinha = 0;
            for (int i = 0; i < valores.length && i < columnWidths.length; i++) {
                float alturaColuna = calcularAlturaLinha(valores[i], columnWidths[i] - 10, 
                                                         fontNormal, config.fontSize, config.lineSpacing);
                if (alturaColuna > alturaMaximaLinha) {
                    alturaMaximaLinha = alturaColuna;
                }
            }
            
            // Verificar se há espaço suficiente na página atual
            if (!verificarAlturaDisponivel(yPosition, alturaMaximaLinha)) {
                // Fechar página atual e criar nova
                try {
                    contentStream.close();
                } catch (IOException e) {
                    // Ignorar se já estiver fechado
                }
                PDPage novaPagina = criarNovaPagina(document);
                contentStream = new PDPageContentStream(document, novaPagina);
                contentStream.setFont(fontNormal, config.fontSize);
                paginaAtual = novaPagina;
                yPosition = pageHeight - MARGIN;
                
                // Redesenhar cabeçalho na nova página
                yPosition = desenharCabecalho(contentStream, yPosition, columnWidths, tableWidth, incluirDatas);
            }
            
            // Desenhar linha de dados
            float xPosition = MARGIN;
            float yInicialLinha = yPosition;
            String[] headersParaUsar = incluirDatas ? PDF_HEADERS : obterCabecalhosSemDatas();
            
            for (int i = 0; i < valores.length && i < columnWidths.length; i++) {
                String valor = valores[i];
                float larguraDisponivel = columnWidths[i] - 10;
                float padding = 5f;
                
                // Determinar alinhamento baseado no cabeçalho correspondente
                Alinhamento alinhamento = (i < headersParaUsar.length) 
                    ? obterAlinhamentoCabecalho(headersParaUsar[i]) 
                    : Alinhamento.ESQUERDA;
                
                // Usar fonte padrão para todas as colunas (truncamento já foi aplicado em prepararValoresProduto)
                int fontSizeParaUsar = config.fontSize;
                
                // Calcular posição X baseado em alinhamento
                float textX;
                if (alinhamento == Alinhamento.DIREITA) {
                    // Para alinhamento à direita, precisamos calcular largura do texto primeiro
                    // Como pode ter quebra de linha, vamos alinhar cada linha individualmente
                    // Por enquanto, alinhar à direita da coluna menos padding
                    textX = xPosition + columnWidths[i] - larguraDisponivel - padding;
                } else {
                    // Alinhar à esquerda
                    textX = xPosition + padding;
                }
                
                // Desenhar texto com quebra de linha e alinhamento
                desenharTextoComQuebraAlinhado(contentStream, valor, textX, yInicialLinha - 15,
                                              larguraDisponivel, fontNormal, fontSizeParaUsar, 
                                              config.lineSpacing, alinhamento, columnWidths[i], xPosition);
                
                xPosition += columnWidths[i];
            }
            
            // Desenhar linha separadora
            float yLinhaSeparadora = yInicialLinha - alturaMaximaLinha;
            contentStream.setStrokingColor(0.7f, 0.7f, 0.7f);
            contentStream.setLineWidth(0.5f);
            contentStream.moveTo(MARGIN, yLinhaSeparadora);
            contentStream.lineTo(MARGIN + tableWidth, yLinhaSeparadora);
            contentStream.stroke();
            
            yPosition = yLinhaSeparadora;
        }
        
        // Fechar stream da última página
        if (contentStream != null) {
            try {
                contentStream.close();
            } catch (IOException e) {
                // Ignorar se já estiver fechado
            }
        }
    }
    
    /**
     * Cria nova página em paisagem e retorna a página criada.
     * 
     * @param document Documento PDF
     * @return Nova página criada
     */
    private static PDPage criarNovaPagina(PDDocument document) throws IOException {
        PDRectangle a4Landscape = criarA4Paisagem();
        PDPage novaPagina = new PDPage(a4Landscape);
        document.addPage(novaPagina);
        return novaPagina;
    }
    
    /**
     * Prepara array de valores do produto (com ou sem datas).
     * Nota: Coluna "ID" foi removida. Coluna "Ativo" foi removida anteriormente.
     * Aplica truncamento em todas as colunas quando necessário.
     */
    private static String[] prepararValoresProduto(Produto produto, boolean incluirDatas, 
                                                   float[] largurasColunas, PDType1Font font, int fontSize) throws IOException {
        String[] valores;
        if (incluirDatas) {
            valores = new String[]{
                produto.getNome() != null ? produto.getNome() : "",
                produto.getDescricao() != null ? produto.getDescricao() : "",
                formatarPreco(produto.getPreco()),
                String.valueOf(produto.getQuantidadeEstoque()),
                formatarData(produto.getDataCriacao()),
                formatarData(produto.getDataAtualizacao())
            };
        } else {
            valores = new String[]{
                produto.getNome() != null ? produto.getNome() : "",
                produto.getDescricao() != null ? produto.getDescricao() : "",
                formatarPreco(produto.getPreco()),
                String.valueOf(produto.getQuantidadeEstoque())
            };
        }
        
        // Aplicar truncamento em todas as colunas quando necessário
        for (int i = 0; i < valores.length && i < largurasColunas.length; i++) {
            valores[i] = truncarTexto(valores[i], largurasColunas[i], font, fontSize);
        }
        
        return valores;
    }
    
    /**
     * Desenha linhas de dados da tabela com quebra de linha automática.
     * 
     * Células expandem verticalmente conforme necessário para acomodar texto quebrado.
     * 
     * @deprecated Use desenharLinhasDadosComPaginacao para suporte a múltiplas páginas
     */
    @Deprecated
    private static float desenharLinhasDados(PDPageContentStream contentStream, List<Produto> produtos,
                                            float yPosition, float[] columnWidths, boolean incluirDatas) throws IOException {
        PDType1Font fontNormal = getFontNormal();
        contentStream.setFont(fontNormal, FONT_SIZE);
        float lineSpacing = 1.2f; // Espaçamento entre linhas
        
        for (Produto produto : produtos) {
            // Preparar valores das colunas (com ou sem datas)
            String[] valores;
            if (incluirDatas) {
                valores = new String[]{
                    produto.getId().toString(),
                    produto.getNome() != null ? produto.getNome() : "",
                    produto.getDescricao() != null ? produto.getDescricao() : "",
                    formatarPreco(produto.getPreco()),
                    String.valueOf(produto.getQuantidadeEstoque()),
                    produto.getAtivo() ? "Sim" : "Não",
                    formatarData(produto.getDataCriacao()),
                    formatarData(produto.getDataAtualizacao())
                };
            } else {
                // Sem campos de data
                valores = new String[]{
                    produto.getId().toString(),
                    produto.getNome() != null ? produto.getNome() : "",
                    produto.getDescricao() != null ? produto.getDescricao() : "",
                    formatarPreco(produto.getPreco()),
                    String.valueOf(produto.getQuantidadeEstoque()),
                    produto.getAtivo() ? "Sim" : "Não"
                };
            }
            
            // Calcular altura máxima necessária para esta linha (considerando quebra de texto)
            float alturaMaximaLinha = 0;
            for (int i = 0; i < valores.length; i++) {
                float alturaColuna = calcularAlturaLinha(valores[i], columnWidths[i], fontNormal, FONT_SIZE, lineSpacing);
                if (alturaColuna > alturaMaximaLinha) {
                    alturaMaximaLinha = alturaColuna;
                }
            }
            
            // Verificar se ainda há espaço na página
            if (yPosition - alturaMaximaLinha < MARGIN) {
                // Para MVP, parar se não houver mais espaço
                // Em versão futura, pode-se adicionar suporte a múltiplas páginas
                break;
            }
            
            // Desenhar cada coluna com quebra de linha automática
            float xPosition = MARGIN;
            float yInicialLinha = yPosition;
            
            for (int i = 0; i < valores.length; i++) {
                float textX = xPosition + 5; // Padding esquerdo
                float larguraDisponivel = columnWidths[i] - 10; // Largura menos padding
                
                // Desenhar texto com quebra de linha
                float yFinal = desenharTextoComQuebra(contentStream, valores[i], textX, yInicialLinha - 15,
                                                     larguraDisponivel, fontNormal, FONT_SIZE, lineSpacing);
                
                xPosition += columnWidths[i];
            }
            
            // Desenhar linha separadora na parte inferior da linha (altura máxima)
            float yLinhaSeparadora = yInicialLinha - alturaMaximaLinha;
            contentStream.setStrokingColor(0.7f, 0.7f, 0.7f);
            contentStream.setLineWidth(0.5f);
            contentStream.moveTo(MARGIN, yLinhaSeparadora);
            contentStream.lineTo(MARGIN + calcularLarguraTotal(columnWidths), yLinhaSeparadora);
            contentStream.stroke();
            
            yPosition = yLinhaSeparadora;
        }
        
        return yPosition;
    }
    
    /**
     * Calcula largura total da tabela.
     */
    private static float calcularLarguraTotal(float[] columnWidths) {
        float total = 0;
        for (float width : columnWidths) {
            total += width;
        }
        return total;
    }
    
    /**
     * Quebra texto em múltiplas linhas baseado em largura máxima.
     * 
     * Algoritmo de quebra de linha inteligente:
     * 1. Tenta quebrar em espaços (limites de palavras) quando possível
     * 2. Se uma palavra individual excede a largura disponível, quebra no meio da palavra
     * 3. Garante que nenhum texto seja truncado - todas as palavras são incluídas
     * 
     * Este método é essencial para evitar truncamento de dados conforme FR-003 e FR-005.
     * 
     * @param texto Texto a ser quebrado em múltiplas linhas
     * @param larguraMaxima Largura máxima disponível em pontos (considerando padding)
     * @param font Fonte a ser usada para cálculo preciso de largura de texto
     * @param fontSize Tamanho da fonte em pontos
     * @return Lista de linhas que cabem na largura disponível, sem truncamento
     * @throws IOException Se houver erro ao calcular largura usando a fonte
     */
    private static List<String> quebrarTexto(String texto, float larguraMaxima, PDType1Font font, int fontSize) throws IOException {
        List<String> linhas = new ArrayList<>();
        
        if (texto == null || texto.isEmpty()) {
            linhas.add("");
            return linhas;
        }
        
        float maxWidth = larguraMaxima - 10; // Padding
        
        String[] palavras = texto.split("\\s+");
        StringBuilder linhaAtual = new StringBuilder();
        
        for (String palavra : palavras) {
            String testeLinha = linhaAtual.length() > 0 
                ? linhaAtual.toString() + " " + palavra 
                : palavra;
            
            float larguraTeste = font.getStringWidth(testeLinha) / 1000f * fontSize;
            
            if (larguraTeste <= maxWidth) {
                // Palavra cabe na linha atual
                if (linhaAtual.length() > 0) {
                    linhaAtual.append(" ");
                }
                linhaAtual.append(palavra);
            } else {
                // Palavra não cabe, começar nova linha
                if (linhaAtual.length() > 0) {
                    linhas.add(linhaAtual.toString());
                    linhaAtual = new StringBuilder();
                }
                
                // Se palavra individual é muito longa, quebrar no meio
                float larguraPalavra = font.getStringWidth(palavra) / 1000f * fontSize;
                if (larguraPalavra > maxWidth) {
                    // Quebrar palavra em caracteres
                    int pos = 0;
                    while (pos < palavra.length()) {
                        StringBuilder partePalavra = new StringBuilder();
                        while (pos < palavra.length()) {
                            char c = palavra.charAt(pos);
                            String testeParte = partePalavra.toString() + c;
                            float larguraParte = font.getStringWidth(testeParte) / 1000f * fontSize;
                            
                            if (larguraParte <= maxWidth) {
                                partePalavra.append(c);
                                pos++;
                            } else {
                                break;
                            }
                        }
                        if (partePalavra.length() > 0) {
                            linhas.add(partePalavra.toString());
                        } else {
                            // Se nem um caractere cabe, adicionar mesmo assim para evitar loop infinito
                            linhas.add(String.valueOf(palavra.charAt(pos)));
                            pos++;
                        }
                    }
                } else {
                    linhaAtual.append(palavra);
                }
            }
        }
        
        // Adicionar última linha se houver conteúdo
        if (linhaAtual.length() > 0) {
            linhas.add(linhaAtual.toString());
        }
        
        // Se nenhuma linha foi criada, retornar pelo menos uma linha vazia
        if (linhas.isEmpty()) {
            linhas.add("");
        }
        
        return linhas;
    }
    
    /**
     * Calcula altura necessária para uma linha considerando quebra de texto.
     * 
     * @param texto Texto a ser exibido
     * @param larguraMaxima Largura máxima disponível
     * @param font Fonte a ser usada
     * @param fontSize Tamanho da fonte
     * @param lineSpacing Espaçamento entre linhas (multiplicador)
     * @return Altura total necessária em pontos
     */
    private static float calcularAlturaLinha(String texto, float larguraMaxima, PDType1Font font, 
                                            int fontSize, float lineSpacing) throws IOException {
        List<String> linhas = quebrarTexto(texto, larguraMaxima, font, fontSize);
        return linhas.size() * fontSize * lineSpacing;
    }
    
    /**
     * Desenha texto com quebra de linha automática dentro de uma célula.
     * 
     * @param stream Stream de conteúdo do PDF
     * @param texto Texto a ser desenhado
     * @param x Posição X inicial
     * @param y Posição Y inicial
     * @param larguraMaxima Largura máxima disponível
     * @param font Fonte a ser usada
     * @param fontSize Tamanho da fonte
     * @param lineSpacing Espaçamento entre linhas
     * @return Nova posição Y após desenhar o texto
     */
    private static float desenharTextoComQuebra(PDPageContentStream stream, String texto, float x, float y,
                                               float larguraMaxima, PDType1Font font, int fontSize, 
                                               float lineSpacing) throws IOException {
        List<String> linhas = quebrarTexto(texto, larguraMaxima, font, fontSize);
        float alturaLinha = fontSize * lineSpacing;
        float yAtual = y;
        
        for (String linha : linhas) {
            stream.beginText();
            stream.newLineAtOffset(x, yAtual);
            stream.showText(linha);
            stream.endText();
            yAtual -= alturaLinha;
        }
        
        return yAtual;
    }
    
    /**
     * Desenha texto com quebra de linha automática e alinhamento dentro de uma célula.
     * 
     * @param stream Stream de conteúdo do PDF
     * @param texto Texto a ser desenhado
     * @param x Posição X inicial (para alinhamento à esquerda)
     * @param y Posição Y inicial
     * @param larguraMaxima Largura máxima disponível
     * @param font Fonte a ser usada
     * @param fontSize Tamanho da fonte
     * @param lineSpacing Espaçamento entre linhas
     * @param alinhamento Alinhamento do texto (ESQUERDA ou DIREITA)
     * @param larguraColuna Largura total da coluna (para cálculo de alinhamento à direita)
     * @param xInicioColuna Posição X do início da coluna (para cálculo de alinhamento à direita)
     * @return Nova posição Y após desenhar o texto
     */
    private static float desenharTextoComQuebraAlinhado(PDPageContentStream stream, String texto, float x, float y,
                                                        float larguraMaxima, PDType1Font font, int fontSize, 
                                                        float lineSpacing, Alinhamento alinhamento,
                                                        float larguraColuna, float xInicioColuna) throws IOException {
        List<String> linhas = quebrarTexto(texto, larguraMaxima, font, fontSize);
        float alturaLinha = fontSize * lineSpacing;
        float yAtual = y;
        float padding = 5f;
        
        for (String linha : linhas) {
            float textX;
            
            // Calcular posição X baseado em alinhamento usando métodos auxiliares
            if (alinhamento == Alinhamento.DIREITA) {
                float textWidth = font.getStringWidth(linha) / 1000f * fontSize;
                textX = calcularXDireita(xInicioColuna, larguraColuna, textWidth, padding);
            } else {
                textX = calcularXEsquerda(x, padding);
            }
            
            stream.beginText();
            stream.newLineAtOffset(textX, yAtual);
            stream.showText(linha);
            stream.endText();
            yAtual -= alturaLinha;
        }
        
        return yAtual;
    }
    
    /**
     * Formata preço BigDecimal para String.
     */
    private static String formatarPreco(BigDecimal preco) {
        if (preco == null) {
            return "";
        }
        return preco.toString();
    }
    
    /**
     * Formata LocalDateTime para formato brasileiro (DD/MM/YYYY HH:mm).
     * 
     * Quando datas são incluídas no relatório PDF, são formatadas no padrão brasileiro
     * para melhor legibilidade por usuários brasileiros.
     */
    private static String formatarData(LocalDateTime data) {
        if (data == null) {
            return "";
        }
        return data.format(BRASIL_FORMATTER);
    }
}
