# Quickstart: Implementação do Ajuste de Layout do Relatório PDF em Paisagem

**Feature**: 003-relatorio-pdf-paisagem  
**Date**: 2026-01-29

## Visão Geral

Esta feature modifica o `PdfGenerator.java` existente para implementar os requisitos de layout em paisagem conforme especificado. O código já possui estrutura básica, mas precisa de ajustes para:

1. Garantir orientação paisagem correta
2. Omitir colunas ID e "Ativo"
3. Implementar truncamento com "..." quando necessário
4. Alinhar cabeçalhos e dados corretamente
5. Omitir datas condicionalmente
6. Processar em lotes quando >10.000 produtos
7. Tratar erros com HTTP 500

## Estrutura de Arquivos

```
src/main/java/com/example/produtos/shared/util/
├── PdfGenerator.java          # Modificar: ajustes de layout
└── ...

src/test/java/com/example/produtos/shared/util/
├── PdfGeneratorTest.java      # Modificar: novos testes TDD
└── ...

src/main/java/com/example/produtos/infrastructure/web/controller/
├── RelatorioController.java   # Modificar: tratamento de erros HTTP 500
└── ...
```

## Passo a Passo de Implementação

### Step 1: Verificar Orientação Paisagem

**Arquivo**: `PdfGenerator.java`

**Objetivo**: Garantir que PDF é gerado em orientação paisagem (largura > altura).

**Ação**:
1. Localizar criação de `PDPage` no método `gerarPdf()`
2. Verificar se usa `PDRectangle.A4.rotate()` ou cria `PDRectangle` com largura > altura
3. Se não estiver em paisagem, alterar para:
   ```java
   PDPage page = new PDPage(PDRectangle.A4.rotate());
   // ou
   PDPage page = new PDPage(new PDRectangle(595.28f, 841.89f)); // paisagem A4
   ```

**Teste**: Criar teste que verifica que PDF gerado tem largura > altura.

---

### Step 2: Remover Colunas ID e "Ativo"

**Arquivo**: `PdfGenerator.java`

**Objetivo**: Garantir que colunas ID e "Ativo" não aparecem no PDF.

**Ação**:
1. Verificar array `PDF_HEADERS` - remover "ID" se existir
2. Verificar lógica de renderização de dados - garantir que campos `id` e `ativo` não são incluídos
3. Atualizar cálculo de larguras para não incluir coluna ID

**Teste**: Criar teste que verifica que PDF não contém texto "ID" ou "Ativo" nos cabeçalhos ou dados.

---

### Step 3: Implementar Truncamento com "..."

**Arquivo**: `PdfGenerator.java`

**Objetivo**: Truncar texto quando excede largura disponível, adicionando sufixo "...".

**Ação**:
1. Criar método auxiliar `truncarTexto()`:
   ```java
   private static String truncarTexto(String texto, float larguraMaxima, 
                                      PDType1Font font, int fontSize) throws IOException {
       if (texto == null) return "";
       
       float larguraTexto = font.getStringWidth(texto) / 1000f * fontSize;
       float larguraEllipsis = font.getStringWidth("...") / 1000f * fontSize;
       
       if (larguraTexto <= larguraMaxima) {
           return texto;
       }
       
       // Truncar texto até que texto + "..." caiba
       for (int i = texto.length() - 1; i > 0; i--) {
           String textoTruncado = texto.substring(0, i);
           float larguraTruncado = font.getStringWidth(textoTruncado) / 1000f * fontSize;
           if (larguraTruncado + larguraEllipsis <= larguraMaxima) {
               return textoTruncado + "...";
           }
       }
       
       return "...";
   }
   ```
2. Aplicar truncamento ao renderizar dados de cada célula

**Teste**: Criar teste com texto muito longo e verificar que é truncado com "..."

---

### Step 4: Implementar Alinhamento de Cabeçalhos e Dados

**Arquivo**: `PdfGenerator.java`

**Objetivo**: Alinhar cabeçalhos e dados conforme especificado (texto à esquerda, numéricos à direita).

**Ação**:
1. Criar métodos auxiliares para calcular posição X:
   ```java
   private static float calcularXEsquerda(float xInicioColuna, float margem) {
       return xInicioColuna + margem;
   }
   
   private static float calcularXDireita(float xInicioColuna, float larguraColuna, 
                                         String texto, PDType1Font font, int fontSize) throws IOException {
       float larguraTexto = font.getStringWidth(texto) / 1000f * fontSize;
       return xInicioColuna + larguraColuna - larguraTexto - 5f; // 5f = margem pequena
   }
   ```
2. Aplicar alinhamento ao renderizar cabeçalhos:
   - "Nome", "Descrição": alinhamento à esquerda
   - "Preço", "Qtd. Estoque": alinhamento à direita
3. Aplicar mesmo alinhamento aos dados nas células

**Teste**: Criar teste que verifica posicionamento de cabeçalhos e dados.

---

### Step 5: Implementar Omissão Condicional de Datas

**Arquivo**: `PdfGenerator.java`

**Objetivo**: Omitir campos de data quando necessário para evitar truncamento excessivo.

**Ação**:
1. Modificar método `calcularLargurasColunas()` para calcular largura total necessária
2. Se largura total > largura disponível, marcar `incluirDatas = false`
3. Recalcular larguras sem campos de data
4. Aplicar lógica ao renderizar cabeçalhos e dados

**Teste**: Criar teste que verifica omissão de datas quando necessário.

---

### Step 6: Implementar Processamento em Lotes

**Arquivo**: `PdfGenerator.java`

**Objetivo**: Processar produtos em lotes de até 10.000 quando há mais produtos.

**Ação**:
1. Modificar método `gerarPdf()` para dividir produtos em lotes:
   ```java
   int tamanhoLote = 10000;
   int totalProdutos = produtosOrdenados.size();
   
   for (int inicio = 0; inicio < totalProdutos; inicio += tamanhoLote) {
       int fim = Math.min(inicio + tamanhoLote, totalProdutos);
       List<Produto> lote = produtosOrdenados.subList(inicio, fim);
       
       // Criar nova página para cada lote
       PDPage page = new PDPage(PDRectangle.A4.rotate());
       document.addPage(page);
       
       // Renderizar lote na página
       renderizarPagina(document, page, lote, ...);
   }
   ```

**Teste**: Criar teste com >10.000 produtos e verificar múltiplas páginas.

---

### Step 7: Implementar Formato Brasileiro de Data

**Arquivo**: `PdfGenerator.java`

**Objetivo**: Formatar datas como DD/MM/YYYY HH:mm quando incluídas.

**Ação**:
1. Criar novo `DateTimeFormatter`:
   ```java
   private static final DateTimeFormatter BRASIL_FORMATTER = 
       DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.forLanguageTag("pt-BR"));
   ```
2. Substituir uso de `ISO_8601_FORMATTER` por `BRASIL_FORMATTER` ao formatar datas para exibição

**Teste**: Criar teste que verifica formato de data brasileiro.

---

### Step 8: Implementar Tratamento de Erros HTTP 500

**Arquivo**: `RelatorioController.java` ou `GlobalExceptionHandler.java`

**Objetivo**: Retornar HTTP 500 com mensagem descritiva quando geração de PDF falha.

**Ação**:
1. Adicionar `@ExceptionHandler` para `IOException` e outras exceções relacionadas a PDF:
   ```java
   @ExceptionHandler(IOException.class)
   public ResponseEntity<ErrorResponse> handlePdfGenerationError(IOException e) {
       log.error("Erro ao gerar PDF", e);
       ErrorResponse error = new ErrorResponse(
           HttpStatus.INTERNAL_SERVER_ERROR.value(),
           "Erro ao gerar PDF: " + e.getMessage(),
           "/api/relatorios/{id}/download"
       );
       return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
   }
   ```

**Teste**: Criar teste que simula erro e verifica resposta HTTP 500.

---

## Ordem de Implementação Recomendada (TDD)

1. **Testes primeiro** (Red):
   - Teste para orientação paisagem
   - Teste para remoção de colunas ID e "Ativo"
   - Teste para truncamento
   - Teste para alinhamento
   - Teste para omissão de datas
   - Teste para processamento em lotes
   - Teste para formato de data
   - Teste para tratamento de erros

2. **Implementação** (Green):
   - Implementar cada funcionalidade para fazer testes passarem
   - Seguir ordem dos Steps acima

3. **Refatoração** (Refactor):
   - Extrair métodos auxiliares quando necessário
   - Melhorar legibilidade do código
   - Manter testes passando

---

## Validação Final

Após implementação, validar:

- ✅ PDF gerado em orientação paisagem (largura > altura)
- ✅ Colunas ID e "Ativo" não aparecem
- ✅ Dados truncados com "..." quando necessário
- ✅ Cabeçalhos e dados alinhados corretamente
- ✅ Datas omitidas quando necessário
- ✅ Processamento em lotes funciona para >10.000 produtos
- ✅ Datas formatadas como DD/MM/YYYY HH:mm
- ✅ Erros retornam HTTP 500 com mensagem descritiva
- ✅ Todos os testes passam
- ✅ Performance mantida (≤30s por página)

---

## Notas

- Seguir princípios TDD: escrever testes antes da implementação
- Manter compatibilidade com código existente
- Documentar mudanças com JavaDoc
- Commitar após cada funcionalidade implementada e testada
