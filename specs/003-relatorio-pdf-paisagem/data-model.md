# Data Model: Ajuste de Layout do Relatório PDF em Paisagem

**Feature**: 003-relatorio-pdf-paisagem  
**Date**: 2026-01-29

## Entities

### Relatório PDF (Modificado)

**Descrição**: Entidade que representa um relatório de produtos em formato PDF. Esta feature modifica as características de layout do relatório.

**Campos Exibidos no PDF**:

| Campo | Tipo | Sempre Incluído? | Alinhamento | Truncamento |
|-------|------|------------------|-------------|-------------|
| Nome | String | ✅ Sim | Esquerda | Sim (com "...") |
| Descrição | String | ✅ Sim | Esquerda | Sim (com "...") |
| Preço | BigDecimal | ✅ Sim | Direita | Sim (com "...") |
| Qtd. Estoque | Integer | ✅ Sim | Direita | Sim (com "...") |
| Data Criação | LocalDateTime | ⚠️ Condicional | Esquerda | Sim (com "...") |
| Data Atualização | LocalDateTime | ⚠️ Condicional | Esquerda | Sim (com "...") |
| ID | UUID | ❌ Não | N/A | N/A (campo omitido) |
| Ativo | Boolean | ❌ Não | N/A | N/A (campo omitido) |

**Regras de Layout**:

1. **Orientação**: Paisagem (largura > altura)
2. **Formato de Data**: Quando incluídas, datas são exibidas como `DD/MM/YYYY HH:mm` (ex: `29/01/2026 14:30`)
3. **Truncamento**: Todas as colunas são truncadas com sufixo "..." quando conteúdo excede largura disponível
4. **Cálculo de Larguras**: 
   - Campos numéricos (Preço, Qtd. Estoque): largura fixa mínima
   - Campos de texto (Nome, Descrição): espaço proporcional ao conteúdo médio
   - Datas: incluídas apenas se todas as colunas cabem sem truncamento excessivo
5. **Processamento em Lotes**: Quando há mais de 10.000 produtos, processar em lotes de até 10.000 por página

**Validações**:

- PDF deve ser gerado em orientação paisagem (largura > altura)
- Cabeçalhos não devem sobrepor
- Dados devem ser truncados quando excedem largura disponível
- Datas devem ser omitidas quando necessário para evitar truncamento excessivo

---

### Produto (Existente - Não Modificado)

**Descrição**: Entidade de domínio existente que será incluída no relatório PDF.

**Campos Relevantes para PDF**:

| Campo | Tipo | Uso no PDF |
|-------|------|------------|
| id | UUID | ❌ Omitido do relatório |
| nome | String | ✅ Sempre incluído |
| descricao | String | ✅ Sempre incluído |
| preco | BigDecimal | ✅ Sempre incluído |
| quantidadeEstoque | Integer | ✅ Sempre incluído |
| ativo | Boolean | ❌ Omitido do relatório |
| dataCriacao | LocalDateTime | ⚠️ Condicionalmente incluído |
| dataAtualizacao | LocalDateTime | ⚠️ Condicionalmente incluído |

**Nota**: A entidade Produto não é modificada por esta feature. Apenas a forma como seus dados são exibidos no PDF é alterada.

---

## State Transitions

### Processamento de Relatório PDF

```
[Início] 
  ↓
[Calcular Larguras Necessárias]
  ↓
{Todas as colunas cabem?}
  ├─ Sim → [Incluir Datas]
  └─ Não → [Omitir Datas]
  ↓
[Distribuir Larguras Proporcionalmente]
  ↓
{Produtos > 10.000?}
  ├─ Sim → [Processar em Lotes]
  └─ Não → [Processar Todos]
  ↓
[Gerar PDF em Paisagem]
  ↓
[Truncar Dados Quando Necessário]
  ↓
[Fim]
```

---

## Relationships

- **Relatório PDF** contém múltiplos **Produtos** (1:N)
- **Relatório PDF** é gerado a partir de dados de **Produto**
- Não há relacionamentos de persistência - PDF é gerado sob demanda

---

## Constraints

### Layout Constraints

1. **Larguras Mínimas**:
   - Preço: mínimo 50 pontos
   - Qtd. Estoque: mínimo 40 pontos

2. **Margens**:
   - Margem padrão: 50 pontos (mantida do formato retrato)

3. **Fonte**:
   - Fonte padrão: 10pt
   - Fonte cabeçalho: 11pt
   - Fonte mínima legível: 8pt (fallback)

4. **Performance**:
   - Limite: 30 segundos por página
   - Lote máximo: 10.000 produtos por página

5. **Tamanho de Arquivo**:
   - Não mais que 20% maior que relatório em retrato para mesmo dataset

---

## Data Formatting Rules

### Formato de Data

- **Padrão**: `DD/MM/YYYY HH:mm`
- **Exemplo**: `29/01/2026 14:30`
- **Locale**: `pt-BR`
- **Formatter**: `DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")`

### Formato de Números

- **Preço**: Formatação monetária brasileira (ex: `R$ 1.234,56`)
- **Quantidade**: Número inteiro sem formatação especial

### Truncamento

- **Sufixo**: `"..."`
- **Cálculo**: Baseado em largura de texto usando fonte padrão (10pt)
- **Aplicação**: Todas as colunas quando conteúdo excede largura disponível

---

## Notes

- Esta feature não modifica o modelo de dados persistido
- Apenas a representação visual dos dados no PDF é alterada
- Todas as validações de dados permanecem as mesmas
- A ordenação alfabética por nome (pt-BR) é mantida
