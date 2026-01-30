# Quick Start: Relatórios de Produtos em CSV e PDF

**Feature**: Endpoints para solicitar e baixar relatórios de produtos em formato CSV ou PDF  
**Date**: 2026-01-27

## Visão Geral

Este guia rápido descreve como usar os endpoints para solicitar geração e baixar relatórios de produtos em formato CSV ou PDF. Os relatórios são gerados de forma assíncrona e podem ser filtrados por status ativo/inativo. O formato é especificado via query parameter `formato` (case-insensitive, padrão CSV).

## Endpoints

### 1. Solicitar Geração de Relatório

```
POST /api/produtos/relatorios
```

### 2. Verificar Status do Relatório

```
GET /api/produtos/relatorios/{id}/status
```

### 3. Baixar Relatório (CSV ou PDF)

```
GET /api/produtos/relatorios/{id}/download
```

## Fluxo de Uso

### Passo 1: Solicitar Geração

**Requisição**:
```bash
curl -X POST http://localhost:8080/api/produtos/relatorios \
  -H "Content-Type: application/json" \
  -d '{
    "ativo": true
  }'
```

**Resposta** (202 Accepted):
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "status": "PROCESSANDO",
  "filtroAtivo": true,
  "dataSolicitacao": "2026-01-27T10:00:00Z",
  "dataConclusao": null,
  "dataExpiracao": null,
  "mensagemErro": null,
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000"
    },
    "status": {
      "href": "http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000/status"
    },
    "download": {
      "href": "http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000/download"
    }
  }
}
```

### Passo 2: Verificar Status (Opcional)

**Requisição**:
```bash
curl http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000/status
```

**Resposta** (200 OK - Relatório Pronto):
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "status": "PRONTO",
  "formato": "CSV",
  "filtroAtivo": true,
  "dataSolicitacao": "2026-01-27T10:00:00Z",
  "dataConclusao": "2026-01-27T10:00:05Z",
  "dataExpiracao": "2026-01-28T10:00:05Z",
  "mensagemErro": null,
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000"
    },
    "status": {
      "href": "http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000/status"
    },
    "download": {
      "href": "http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000/download"
    }
  }
}
```

**Resposta** (202 Accepted - Ainda Processando):
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "status": "PROCESSANDO",
  "filtroAtivo": true,
  "dataSolicitacao": "2026-01-27T10:00:00Z",
  "dataConclusao": null,
  "dataExpiracao": null,
  "mensagemErro": null,
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000"
    },
    "status": {
      "href": "http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000/status"
    },
    "download": {
      "href": "http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000/download"
    }
  }
}
```

### Passo 3: Baixar Relatório CSV

**Requisição**:
```bash
curl -O -J http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000/download
```

**Resposta** (200 OK):
```
Content-Type: text/csv
Content-Disposition: attachment; filename="relatorio-produtos-550e8400-e29b-41d4-a716-446655440000.csv"

id,nome,descricao,preco,quantidadeEstoque,ativo,dataCriacao,dataAtualizacao
"550e8400-e29b-41d4-a716-446655440000","Produto A","Descrição do produto A",100.00,10,true,"2026-01-27T10:00:00Z","2026-01-27T10:00:00Z"
"660e8400-e29b-41d4-a716-446655440001","Produto B","Descrição do produto B",200.50,20,true,"2026-01-27T10:05:00Z","2026-01-27T10:05:00Z"
```

## Exemplos de Uso

### Exemplo 1: Relatório de Todos os Produtos

**Requisição**:
```bash
curl -X POST http://localhost:8080/api/produtos/relatorios \
  -H "Content-Type: application/json" \
  -d '{}'
```

**Resposta**: Retorna ID do relatório para todos os produtos (ativos e inativos)

### Exemplo 2: Relatório Apenas de Produtos Ativos

**Requisição**:
```bash
curl -X POST http://localhost:8080/api/produtos/relatorios \
  -H "Content-Type: application/json" \
  -d '{
    "ativo": true
  }'
```

**Resposta**: Retorna ID do relatório para produtos ativos apenas

### Exemplo 3: Relatório Apenas de Produtos Inativos

**Requisição**:
```bash
curl -X POST http://localhost:8080/api/produtos/relatorios \
  -H "Content-Type: application/json" \
  -d '{
    "ativo": false
  }'
```

**Resposta**: Retorna ID do relatório para produtos inativos apenas

### Exemplo 4: Tentar Baixar Relatório Ainda Processando

**Requisição**:
```bash
curl http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000/download
```

**Resposta** (202 Accepted):
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "status": "PROCESSANDO",
  "filtroAtivo": true,
  "dataSolicitacao": "2026-01-27T10:00:00Z",
  "dataConclusao": null,
  "dataExpiracao": null,
  "mensagemErro": null,
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000"
    },
    "status": {
      "href": "http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000/status"
    },
    "download": {
      "href": "http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000/download"
    }
  }
}
```

### Exemplo 5: Relatório Não Encontrado

**Requisição**:
```bash
curl http://localhost:8080/api/produtos/relatorios/00000000-0000-0000-0000-000000000000/download
```

**Resposta** (404 Not Found):
```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Relatório não encontrado",
  "instance": "/api/produtos/relatorios/00000000-0000-0000-0000-000000000000/download"
}
```

## Comportamento

### Processamento Assíncrono

- Relatórios são gerados em background após solicitação
- Requisição retorna imediatamente com status 202 (Accepted)
- Cliente pode verificar status ou tentar download (que retornará 202 se ainda processando)
- **Timeout**: Processamento tem timeout máximo de 60 segundos. Se excedido, relatório fica com status ERRO

### Formato CSV

- **Padrão**: RFC 4180
- **Encoding**: UTF-8
- **Delimitador**: Vírgula (,)
- **Aspas**: Campos com vírgulas, aspas ou quebras de linha são envolvidos em aspas duplas
- **Cabeçalhos**: Primeira linha contém nomes das colunas: `id, nome, descricao, preco, quantidadeEstoque, ativo, dataCriacao, dataAtualizacao`
- **Ordenação**: Produtos ordenados alfabeticamente por nome (A-Z) usando locale pt-BR
- **Datas**: Campos de data (dataCriacao, dataAtualizacao) em formato ISO 8601 UTC (ex: "2026-01-27T10:30:00Z")
- **Relatório Vazio**: Se não houver produtos, retorna CSV com apenas cabeçalhos (arquivo válido)

### Expiração

- Relatórios expiram 24 horas após conclusão
- Após expiração, download retorna 404 Not Found
- Relatórios expirados são removidos automaticamente por job agendado

### Downloads Múltiplos

- Relatório pode ser baixado múltiplas vezes enquanto não expirado
- Cada download retorna o mesmo arquivo CSV

## Navegação HATEOAS

As respostas incluem links HATEOAS para navegação:

- `self`: Link para o próprio recurso do relatório
- `status`: Link para verificar status do relatório
- `download`: Link para baixar o relatório CSV (quando pronto)

## Observabilidade

### Logging

A operação gera logs estruturados em JSON contendo:
- ID do relatório
- Status do relatório
- Filtros aplicados
- Total de produtos processados
- Tempo de processamento
- Correlation ID

**Exemplo de log**:
```json
{
  "level": "INFO",
  "message": "Relatório gerado com sucesso",
  "relatorioId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "PRONTO",
  "totalProdutos": 150,
  "tempoProcessamentoMs": 5234,
  "correlationId": "660e8400-e29b-41d4-a716-446655440001"
}
```

## Documentação Completa

Para documentação completa da API, acesse:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI Spec: `http://localhost:8080/v3/api-docs`

## Próximos Passos

Após baixar o relatório CSV:
1. Abrir arquivo CSV em planilha (Excel, Google Sheets, etc.)
2. Analisar dados dos produtos
3. Importar em outras ferramentas se necessário
4. Relatório permanece disponível para download até expiração (24 horas)
