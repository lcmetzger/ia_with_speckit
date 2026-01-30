# Data Model: CRUD de Produtos com Upload/Download de Imagens

**Feature**: API CRUD de Produtos com funcionalidade de upload/download de imagens  
**Date**: 2026-01-27  
**Status**: Complete

## Entidades de Domínio

### Produto (Atualizada)

A entidade `Produto` existe no sistema e será estendida com campo para armazenar caminho da imagem.

**Campos Existentes**:
- `id` (UUID): Identificador único do produto
- `nome` (String): Nome do produto (obrigatório, único, 3-100 caracteres)
- `descricao` (String): Descrição opcional (máximo 500 caracteres)
- `preco` (BigDecimal): Preço atual do produto (precision=10, scale=2)
- `quantidadeEstoque` (Integer): Quantidade em estoque
- `ativo` (Boolean): Status do produto (ativo/inativo)
- `dataCriacao` (LocalDateTime): Timestamp de criação
- `dataAtualizacao` (LocalDateTime): Timestamp de última atualização

**Novo Campo**:
- `caminhoImagem` (String, opcional): Caminho do arquivo de imagem no filesystem (ex: "images/550e8400-e29b-41d4-a716-446655440000.jpg")

**Tabela**: `produtos` (coluna `caminho_imagem` será adicionada)

**Localização**: `com.example.produtos.domain.produto.model.Produto`

**Exemplo**:
```java
Produto {
  id: UUID("550e8400-e29b-41d4-a716-446655440000")
  nome: "Notebook Dell"
  descricao: "Notebook Dell Inspiron 15"
  preco: 3499.99
  quantidadeEstoque: 10
  ativo: true
  caminhoImagem: "images/550e8400-e29b-41d4-a716-446655440000.jpg"
  dataCriacao: 2026-01-27T10:00:00Z
  dataAtualizacao: 2026-01-27T10:00:00Z
}
```

**Operações com Imagem**:
- Campo `caminhoImagem` será atualizado quando imagem for enviada via upload
- Campo `caminhoImagem` será null se produto não tiver imagem
- Substituição de imagem atualiza `caminhoImagem` e remove arquivo anterior do filesystem (se remoção falhar, continua upload e registra aviso no log)
- Campo `dataAtualizacao` será atualizado automaticamente quando imagem for alterada
- Quando produto é desativado (soft delete), campo `caminhoImagem` e arquivo de imagem permanecem preservados (histórico mantido)

## DTOs (Data Transfer Objects)

### ProdutoResponse (Atualizado)

DTO de resposta de produto será atualizado para incluir link para download de imagem quando disponível.

**Campos Existentes**:
- `id` (UUID): Identificador único
- `nome` (String): Nome do produto
- `descricao` (String): Descrição
- `preco` (BigDecimal): Preço
- `quantidadeEstoque` (Integer): Quantidade em estoque
- `ativo` (Boolean): Status ativo/inativo
- `dataCriacao` (String): Data de criação em ISO 8601
- `dataAtualizacao` (String): Data de atualização em ISO 8601
- `_links` (HATEOAS): Links para navegação

**Novo Comportamento**:
- Link `imagem` será incluído em `_links` quando `caminhoImagem` não for null
- Link aponta para `/api/produtos/{id}/imagem`

**Localização**: `com.example.produtos.application.dto.ProdutoResponse`

### AumentoPrecoRequest (Existente)

DTO para receber o percentual de aumento na requisição.

**Campos**:
- `percentual` (BigDecimal): Percentual de aumento a ser aplicado

**Validações**:
- `@NotNull`: Campo obrigatório
- `@DecimalMin(value = "0.01", inclusive = false)`: Deve ser maior que zero
- Escala máxima: 2 casas decimais (ex: 10.50%)

**Localização**: `com.example.produtos.application.dto.AumentoPrecoRequest`

**Exemplo**:
```json
{
  "percentual": 10.5
}
```

### AumentoPrecoResponse (Novo)

DTO para resposta do endpoint de aumento de preços.

**Campos**:
- `totalProdutosAtualizados` (Long): Quantidade de produtos que receberam o aumento
- `percentualAplicado` (BigDecimal): Percentual que foi aplicado
- `mensagem` (String): Mensagem descritiva da operação
- `_links` (HATEOAS): Links para navegação da API

**Localização**: `com.example.produtos.application.dto.AumentoPrecoResponse`

**Exemplo**:
```json
{
  "totalProdutosAtualizados": 150,
  "percentualAplicado": 10.5,
  "mensagem": "Aumento de 10.5% aplicado com sucesso a 150 produtos",
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/produtos/aumento-precos"
    },
    "produtos": {
      "href": "http://localhost:8080/api/produtos"
    }
  }
}
```

## Relacionamentos

### Nenhum Relacionamento Novo

A operação de aumento de preços não cria novos relacionamentos. Utiliza apenas a entidade `Produto` existente através do `ProdutoRepository`.

## Regras de Negócio

### RN-001: Upload de Imagem
- **Regra**: Apenas formatos JPEG e PNG são aceitos
- **Validação**: Content-Type, extensão de arquivo e magic bytes (assinatura do arquivo) devem ser validados
- **Tamanho máximo**: 5MB
- **Comportamento**: Novo upload substitui imagem anterior (arquivo antigo removido). Se remoção falhar, continua upload e registra aviso no log

### RN-002: Armazenamento de Imagem
- **Regra**: Imagem armazenada em diretório `images/` com nome `{produtoId}.{extensao}`
- **Caminho**: Armazenado no campo `caminhoImagem` da entidade Produto
- **Comportamento**: Caminho relativo ao diretório raiz da aplicação
- **Criação de diretório**: Sistema cria diretório `images/` automaticamente se não existir (na inicialização ou primeiro upload)

### RN-003: Download de Imagem
- **Regra**: Retorna arquivo de imagem com Content-Type apropriado (image/jpeg ou image/png)
- **Comportamento**: Se produto não tem imagem, retorna 404 (Not Found)
- **Content-Type**: Baseado na extensão do arquivo

### RN-004: Substituição de Imagem
- **Regra**: Novo upload remove arquivo anterior do filesystem antes de salvar novo
- **Comportamento**: Garante apenas uma imagem por produto
- **Fallback**: Se remoção do arquivo anterior falhar (permissões, arquivo bloqueado), sistema continua com novo upload e registra aviso no log
- **Atualização**: Campo `dataAtualizacao` atualizado automaticamente

### RN-009: Preservação em Soft Delete
- **Regra**: Quando produto é desativado (soft delete), imagem associada permanece preservada
- **Comportamento**: Campo `caminhoImagem` e arquivo de imagem permanecem no filesystem
- **Justificativa**: Mantém histórico completo para possível reativação e auditoria

### RN-005: Cálculo do Novo Preço (Existente)
- **Regra**: Novo preço = preço atual × (1 + percentual / 100)
- **Validação**: Percentual deve ser maior que zero
- **Precisão**: Resultado arredondado para 2 casas decimais (escala de preço)
- **Tipo**: BigDecimal para garantir precisão decimal exata

### RN-006: Escopo da Operação (Aumento de Preços)
- **Regra**: Aumento aplicado a TODOS os produtos (ativos e inativos)
- **Justificativa**: Requisito explícito do usuário

### RN-007: Transacionalidade (Aumento de Preços)
- **Regra**: Operação deve ser transacional (tudo ou nada)
- **Implementação**: `@Transactional` no método do Application Service
- **Comportamento**: Em caso de erro, rollback de todas as atualizações

### RN-008: Atualização de Timestamp
- **Regra**: Campo `dataAtualizacao` atualizado automaticamente
- **Implementação**: Spring Data JPA `@LastModifiedDate` annotation

## Validações

### Validação de Upload de Imagem
1. **Formato de arquivo**: Apenas JPEG (image/jpeg) e PNG (image/png)
2. **Validação tripla**: Content-Type, extensão de arquivo e magic bytes (assinatura do arquivo)
3. **Tamanho máximo**: 5MB (5.242.880 bytes)
4. **Produto existe**: Produto com ID fornecido deve existir
5. **Retorno**: Erro 400 (Bad Request) com detalhes específicos se validação falhar
6. **Erro de storage**: Erro 507 (Insufficient Storage) se filesystem estiver cheio ou sem espaço

### Validação de Entrada (Aumento de Preços)
1. **Campo `percentual` obrigatório**: `@NotNull`
2. **Percentual positivo**: `@DecimalMin(value = "0.01", inclusive = false)`
3. **Formato**: BigDecimal com até 2 casas decimais

### Validação de Negócio (Service)
1. **Percentual válido**: Verificação adicional no service (redundante com DTO, mas garante segurança)
2. **Produtos existentes**: Operação só executa se houver produtos no sistema (não é erro se não houver)

## Persistência

### Operação de Atualização

**Método**: `ProdutoRepository.saveAll(List<Produto> produtos)`

**Comportamento**:
- Atualiza todos os produtos em uma única transação
- Spring Data JPA gerencia a persistência
- Timestamps atualizados automaticamente

**Performance**:
- Para volumes pequenos/médios (< 1000 produtos): adequado
- Para volumes maiores: pode ser otimizado com batch updates no futuro

## Estado e Transições

### Estado do Produto Após Aumento

**Antes**:
```
Produto {
  preco: 100.00
  dataAtualizacao: 2026-01-27T10:00:00Z
}
```

**Depois (aumento de 10%)**:
```
Produto {
  preco: 110.00  // 100.00 * 1.10
  dataAtualizacao: 2026-01-27T10:05:00Z  // atualizado automaticamente
}
```

### Transições de Estado

Não há transições de estado específicas. A operação apenas atualiza o campo `preco` e o timestamp `dataAtualizacao`. O campo `ativo` não é modificado.

## Índices e Performance

### Índices Existentes (Reutilizados)
- `idx_produto_ativo`: Índice no campo `ativo` (não utilizado nesta operação, mas presente)
- `idx_produto_nome`: Índice no campo `nome` (não utilizado nesta operação)

### Operação de Leitura
- `findAll()`: Busca todos os produtos sem filtros
- Não utiliza índices específicos (scan completo)

### Operação de Escrita
- `saveAll()`: Atualiza múltiplos registros
- Operação transacional garante consistência

## Migrações de Banco de Dados

### Migração Necessária para Imagens

**Adicionar coluna `caminho_imagem` na tabela `produtos`**:

```sql
ALTER TABLE produtos ADD COLUMN caminho_imagem VARCHAR(500);
```

**Nota**: Com `hibernate.ddl-auto: update`, Hibernate adicionará a coluna automaticamente. Para produção, migração manual é recomendada.

### Migração para Aumento de Preços

Nenhuma migração necessária - utiliza apenas campos existentes da entidade `Produto`.

## Considerações de Integridade

### Integridade Referencial
- Nenhuma violação: operação apenas atualiza campo `preco`
- Não há relacionamentos que possam ser afetados

### Integridade de Dados
- Transação garante atomicidade
- Validação de percentual garante valores válidos
- BigDecimal garante precisão em cálculos monetários

### Concorrência
- Operação transacional previne inconsistências
- Last-write-wins: se houver atualização simultânea de produto específico, última escrita prevalece
- Operação em massa não bloqueia outras operações individuais (depende do isolamento do banco)
