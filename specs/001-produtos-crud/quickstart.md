# Quick Start: Endpoint de Aumento de Preços em Massa

**Feature**: Aplicar aumento percentual de preços em todos os produtos  
**Date**: 2026-01-27

## Visão Geral

Este guia rápido descreve como usar o novo endpoint para aplicar aumento percentual de preços em todos os produtos do sistema.

## Endpoint

```
POST /api/produtos/aumento-precos
```

## Requisição

### Headers
```
Content-Type: application/json
X-Correlation-ID: <opcional> (UUID para rastreamento)
```

### Body
```json
{
  "percentual": 10.5
}
```

**Parâmetros**:
- `percentual` (BigDecimal, obrigatório): Percentual de aumento a ser aplicado
  - Deve ser maior que zero
  - Aceita valores decimais (ex: 10.5 para 10,5%)
  - Máximo 2 casas decimais

## Resposta de Sucesso (200 OK)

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

## Respostas de Erro

### 400 Bad Request - Percentual Inválido

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "O percentual deve ser maior que zero",
  "instance": "/api/produtos/aumento-precos"
}
```

### 400 Bad Request - Campo Obrigatório Ausente

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "O campo 'percentual' é obrigatório",
  "instance": "/api/produtos/aumento-precos"
}
```

### 500 Internal Server Error

```json
{
  "type": "about:blank",
  "title": "Internal Server Error",
  "status": 500,
  "detail": "Ocorreu um erro ao processar a requisição",
  "instance": "/api/produtos/aumento-precos"
}
```

## Exemplos de Uso

### Exemplo 1: Aumento de 10%

**Requisição**:
```bash
curl -X POST http://localhost:8080/api/produtos/aumento-precos \
  -H "Content-Type: application/json" \
  -d '{
    "percentual": 10.0
  }'
```

**Resposta**:
```json
{
  "totalProdutosAtualizados": 150,
  "percentualAplicado": 10.0,
  "mensagem": "Aumento de 10.0% aplicado com sucesso a 150 produtos",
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

### Exemplo 2: Aumento de 15,5%

**Requisição**:
```bash
curl -X POST http://localhost:8080/api/produtos/aumento-precos \
  -H "Content-Type: application/json" \
  -d '{
    "percentual": 15.5
  }'
```

**Resposta**:
```json
{
  "totalProdutosAtualizados": 150,
  "percentualAplicado": 15.5,
  "mensagem": "Aumento de 15.5% aplicado com sucesso a 150 produtos",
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

### Exemplo 3: Erro - Percentual Inválido

**Requisição**:
```bash
curl -X POST http://localhost:8080/api/produtos/aumento-precos \
  -H "Content-Type: application/json" \
  -d '{
    "percentual": 0
  }'
```

**Resposta** (400 Bad Request):
```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "O percentual deve ser maior que zero",
  "instance": "/api/produtos/aumento-precos"
}
```

## Comportamento

### Cálculo do Novo Preço

A fórmula aplicada é:
```
novoPreco = precoAtual × (1 + percentual / 100)
```

**Exemplo**:
- Preço atual: R$ 100,00
- Percentual: 10%
- Cálculo: 100.00 × (1 + 10 / 100) = 100.00 × 1.10 = 110.00
- Novo preço: R$ 110,00

### Escopo da Operação

- **Aplicado a**: TODOS os produtos (ativos e inativos)
- **Transacional**: Operação é atômica (todos ou nenhum)
- **Timestamp**: Campo `dataAtualizacao` atualizado automaticamente

### Performance

- Operação completa em menos de 2 segundos para até 1000 produtos (ambiente local)
- Operação transacional garante consistência

## Navegação HATEOAS

A resposta inclui links HATEOAS para navegação:

- `self`: Link para o próprio endpoint de aumento de preços
- `produtos`: Link para listagem de produtos (para verificar resultados)

## Observabilidade

### Logging

A operação gera logs estruturados em JSON contendo:
- Percentual aplicado
- Total de produtos atualizados
- Tempo de execução
- Correlation ID (se fornecido)

**Exemplo de log**:
```json
{
  "level": "INFO",
  "message": "Aumento de preços aplicado",
  "percentual": 10.5,
  "totalProdutosAtualizados": 150,
  "executionTimeMs": 234,
  "correlationId": "550e8400-e29b-41d4-a716-446655440000"
}
```

## Documentação Completa

Para documentação completa da API, acesse:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI Spec: `http://localhost:8080/v3/api-docs`

## Próximos Passos

Após aplicar o aumento de preços:
1. Verificar produtos atualizados: `GET /api/produtos`
2. Verificar produto específico: `GET /api/produtos/{id}`
3. Consultar logs para auditoria

---

# Quick Start: Upload/Download de Imagens de Produtos

**Feature**: Upload e download de imagens para produtos  
**Date**: 2026-01-27

## Visão Geral

Este guia rápido descreve como fazer upload e download de imagens para produtos existentes.

## Endpoints

### Upload de Imagem
```
POST /api/produtos/{id}/imagem
```

### Download de Imagem
```
GET /api/produtos/{id}/imagem
```

## Upload de Imagem

### Requisição

**Headers**:
```
Content-Type: multipart/form-data
```

**Body** (multipart/form-data):
- Campo: `arquivo`
- Tipo: Arquivo de imagem (JPEG ou PNG)
- Tamanho máximo: 5MB

**Exemplo com curl**:
```bash
curl -X POST http://localhost:8080/api/produtos/550e8400-e29b-41d4-a716-446655440000/imagem \
  -F "arquivo=@/caminho/para/imagem.jpg" \
  -H "Content-Type: multipart/form-data"
```

### Resposta de Sucesso (201 Created)

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "nome": "Notebook Dell",
  "preco": 3499.99,
  "caminhoImagem": "images/550e8400-e29b-41d4-a716-446655440000.jpg",
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/produtos/550e8400-e29b-41d4-a716-446655440000"
    },
    "imagem": {
      "href": "http://localhost:8080/api/produtos/550e8400-e29b-41d4-a716-446655440000/imagem"
    }
  }
}
```

### Respostas de Erro

#### 400 Bad Request - Formato Inválido

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Formato de arquivo inválido. Apenas JPEG e PNG são aceitos.",
  "instance": "/api/produtos/550e8400-e29b-41d4-a716-446655440000/imagem"
}
```

#### 400 Bad Request - Tamanho Excessivo

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Tamanho de arquivo excede o limite máximo de 5MB.",
  "instance": "/api/produtos/550e8400-e29b-41d4-a716-446655440000/imagem"
}
```

#### 404 Not Found - Produto Não Existe

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Produto não encontrado: 550e8400-e29b-41d4-a716-446655440000",
  "instance": "/api/produtos/550e8400-e29b-41d4-a716-446655440000/imagem"
}
```

## Download de Imagem

### Requisição

```bash
curl -O http://localhost:8080/api/produtos/550e8400-e29b-41d4-a716-446655440000/imagem
```

### Resposta de Sucesso (200 OK)

**Headers**:
```
Content-Type: image/jpeg (ou image/png)
Content-Disposition: inline; filename="550e8400-e29b-41d4-a716-446655440000.jpg"
```

**Body**: Arquivo binário da imagem

### Resposta de Erro (404 Not Found)

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Produto não possui imagem associada",
  "instance": "/api/produtos/550e8400-e29b-41d4-a716-446655440000/imagem"
}
```

## Exemplos de Uso

### Exemplo 1: Upload de Imagem JPEG

**Requisição**:
```bash
curl -X POST http://localhost:8080/api/produtos/550e8400-e29b-41d4-a716-446655440000/imagem \
  -F "arquivo=@produto.jpg" \
  -H "Content-Type: multipart/form-data"
```

**Resposta** (201 Created):
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "nome": "Notebook Dell",
  "caminhoImagem": "images/550e8400-e29b-41d4-a716-446655440000.jpg",
  "_links": {
    "imagem": {
      "href": "http://localhost:8080/api/produtos/550e8400-e29b-41d4-a716-446655440000/imagem"
    }
  }
}
```

### Exemplo 2: Download de Imagem

**Requisição**:
```bash
curl http://localhost:8080/api/produtos/550e8400-e29b-41d4-a716-446655440000/imagem \
  -o imagem-produto.jpg
```

**Resposta**: Arquivo de imagem salvo como `imagem-produto.jpg`

### Exemplo 3: Substituição de Imagem

**Requisição** (produto já tem imagem):
```bash
curl -X POST http://localhost:8080/api/produtos/550e8400-e29b-41d4-a716-446655440000/imagem \
  -F "arquivo=@nova-imagem.png"
```

**Comportamento**: Arquivo anterior é removido e substituído pelo novo

### Exemplo 4: Erro - Formato Inválido

**Requisição** (arquivo PDF):
```bash
curl -X POST http://localhost:8080/api/produtos/550e8400-e29b-41d4-a716-446655440000/imagem \
  -F "arquivo=@documento.pdf"
```

**Resposta** (400 Bad Request):
```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Formato de arquivo inválido. Apenas JPEG e PNG são aceitos.",
  "instance": "/api/produtos/550e8400-e29b-41d4-a716-446655440000/imagem"
}
```

## Comportamento

### Validações
- **Formato**: Apenas JPEG (image/jpeg) e PNG (image/png)
- **Tamanho máximo**: 5MB (5.242.880 bytes)
- **Validação dupla**: Content-Type e extensão de arquivo

### Armazenamento
- **Diretório**: `images/` (configurável em application.yml)
- **Nome do arquivo**: `{produtoId}.{extensao}` (ex: `550e8400-e29b-41d4-a716-446655440000.jpg`)
- **Caminho no banco**: Armazenado no campo `caminhoImagem` da entidade Produto

### Substituição
- Novo upload substitui imagem anterior
- Arquivo antigo é removido do filesystem antes de salvar novo
- Garante apenas uma imagem por produto

### HATEOAS
- Link `imagem` incluído nas respostas de produto quando imagem existe
- Link aponta para endpoint de download: `/api/produtos/{id}/imagem`

## Observabilidade

### Logging

A operação gera logs estruturados contendo:
- ID do produto
- Nome do arquivo
- Tamanho do arquivo
- Tipo de conteúdo
- Tempo de execução
- Correlation ID

**Exemplo de log**:
```json
{
  "level": "INFO",
  "message": "Imagem enviada com sucesso",
  "produtoId": "550e8400-e29b-41d4-a716-446655440000",
  "nomeArquivo": "550e8400-e29b-41d4-a716-446655440000.jpg",
  "tamanhoBytes": 245678,
  "contentType": "image/jpeg",
  "executionTimeMs": 156,
  "correlationId": "660e8400-e29b-41d4-a716-446655440001"
}
```

## Documentação Completa

Para documentação completa da API, acesse:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI Spec: `http://localhost:8080/v3/api-docs`
