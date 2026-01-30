# Research: Ajuste de Layout do Relatório PDF em Paisagem

**Feature**: 003-relatorio-pdf-paisagem  
**Date**: 2026-01-29  
**Status**: Complete

## Research Tasks

### 1. Orientação Paisagem com Apache PDFBox

**Task**: Como configurar orientação paisagem no PDF usando Apache PDFBox 3.0.6?

**Decision**: Usar `PDRectangle.A4.rotate()` ou criar `PDRectangle` customizado com largura maior que altura.

**Rationale**: 
- Apache PDFBox fornece `PDRectangle.A4.rotate()` que inverte largura e altura automaticamente
- Alternativa: criar `new PDRectangle(height, width)` explicitamente
- A rotação é mais idiomática e garante compatibilidade com padrões PDF

**Alternatives Considered**:
- Criar PDRectangle customizado manualmente: mais verboso, mas mais explícito
- Usar transformações de página: desnecessariamente complexo para mudança de orientação

**Implementation Note**: Verificar se código existente já usa orientação retrato e substituir por paisagem.

---

### 2. Cálculo de Largura de Texto para Truncamento

**Task**: Como calcular precisamente a largura de texto para determinar truncamento com sufixo "..."?

**Decision**: Usar `PDFont.getStringWidth()` com fonte padrão (10pt) para calcular largura exata do texto antes de truncar.

**Rationale**:
- `PDFont.getStringWidth()` retorna largura em unidades de espaço de texto (1/1000 de unidade de fonte)
- Permite cálculo preciso de quanto texto cabe antes de adicionar "..."
- Fonte padrão (10pt) garante consistência no cálculo

**Alternatives Considered**:
- Estimativa baseada em caracteres: imprecisa, varia com fonte e caracteres
- Medição após renderização: muito custoso computacionalmente

**Implementation Note**: Calcular largura do texto + largura de "..." antes de truncar. Se texto + "..." excede largura da coluna, truncar texto até que texto_truncado + "..." caiba.

---

### 3. Alinhamento de Texto em PDFBox

**Task**: Como implementar alinhamento à esquerda e à direita para cabeçalhos e dados nas colunas?

**Decision**: Usar `PDPageContentStream.showTextAt()` com coordenada X calculada baseada no alinhamento desejado.

**Rationale**:
- Para alinhamento à esquerda: X = início da coluna + margem pequena
- Para alinhamento à direita: X = início da coluna + largura_coluna - largura_texto - margem pequena
- Permite controle preciso do posicionamento

**Alternatives Considered**:
- Usar tabelas do PDFBox: mais complexo, menos controle sobre layout customizado
- Usar bibliotecas de tabela terceiras: adiciona dependência desnecessária

**Implementation Note**: Criar métodos auxiliares `calcularXEsquerda()` e `calcularXDireita()` para simplificar código.

---

### 4. Omissão Condicional de Campos de Data

**Task**: Como implementar cálculo automático para decidir quando omitir campos de data?

**Decision**: Calcular largura total necessária para todas as colunas (incluindo datas) e comparar com largura disponível da página. Se exceder, omitir datas.

**Rationale**:
- Cálculo baseado em larguras reais de texto + cabeçalhos garante decisão precisa
- Evita truncamento excessivo ou sobreposição de cabeçalhos
- Decisão automática mantém simplicidade (sem parâmetros de usuário)

**Alternatives Considered**:
- Sempre incluir datas: pode causar truncamento excessivo
- Parâmetro de usuário: adiciona complexidade desnecessária
- Heurística baseada em número de colunas: menos preciso que cálculo real

**Implementation Note**: 
1. Calcular larguras necessárias para todas as colunas incluindo datas
2. Se soma excede largura disponível (página - margens), omitir datas
3. Recalcular larguras sem datas e distribuir espaço proporcionalmente

---

### 5. Processamento em Lotes para >10.000 Produtos

**Task**: Como implementar processamento em lotes mantendo limite de 30 segundos por página?

**Decision**: Dividir produtos em lotes de até 10.000, gerar uma página por lote, adicionar todas as páginas ao mesmo `PDDocument`.

**Rationale**:
- Mantém limite de performance (30s por página)
- Permite relatórios grandes sem degradação
- `PDDocument` suporta múltiplas páginas nativamente

**Alternatives Considered**:
- Gerar PDFs separados: complica download e gerenciamento
- Processar todos de uma vez: pode exceder limite de 30s
- Streaming: complexo, não necessário para requisitos atuais

**Implementation Note**:
- Iterar produtos em lotes de 10.000
- Para cada lote, criar nova página e gerar conteúdo
- Manter cabeçalhos em cada página
- Adicionar todas as páginas ao mesmo documento antes de retornar

---

### 6. Formato de Data Brasileiro (DD/MM/YYYY HH:mm)

**Task**: Como formatar datas no formato brasileiro padrão para exibição no PDF?

**Decision**: Usar `DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")` com `Locale.forLanguageTag("pt-BR")`.

**Rationale**:
- `DateTimeFormatter` é padrão Java e thread-safe
- Formato "dd/MM/yyyy HH:mm" é padrão brasileiro legível
- Locale pt-BR garante formatação consistente

**Alternatives Considered**:
- Formato ISO 8601: menos legível para usuários brasileiros
- Formato longo com nome do mês: ocupa muito espaço na coluna
- Formato apenas data: perde informação de hora

**Implementation Note**: Substituir `ISO_8601_FORMATTER` existente por novo formatter brasileiro quando datas forem incluídas no relatório.

---

### 7. Tratamento de Erros com HTTP 500

**Task**: Como implementar tratamento de erros durante geração de PDF retornando HTTP 500?

**Decision**: Capturar exceções em `RelatorioController` ou `RelatorioApplicationService`, logar detalhes internamente, retornar resposta HTTP 500 com mensagem descritiva.

**Rationale**:
- Alinha com práticas REST (500 para erros internos do servidor)
- Mensagem descritiva permite que cliente trate erro adequadamente
- Logging interno facilita debugging sem expor detalhes sensíveis

**Alternatives Considered**:
- Retornar erro genérico: menos útil para debugging
- Expor stack trace: risco de segurança, não apropriado para produção
- Retornar diferentes códigos HTTP por tipo de erro: pode ser útil mas não especificado

**Implementation Note**:
- Usar `@ExceptionHandler` no `GlobalExceptionHandler` ou método específico no controller
- Capturar `IOException`, `OutOfMemoryError`, e outras exceções relacionadas a PDF
- Retornar `ResponseEntity.status(500)` com mensagem descritiva

---

## Summary

Todas as decisões técnicas foram tomadas baseadas em:
- Boas práticas com Apache PDFBox 3.0.6
- Requisitos funcionais e não-funcionais do spec
- Princípios da constituição (simplicidade, SOLID, arquitetura em camadas)
- Compatibilidade com código existente

**Status**: ✅ Ready for Phase 1 (Design & Contracts)
