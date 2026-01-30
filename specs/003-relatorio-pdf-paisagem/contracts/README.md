# API Contracts: Ajuste de Layout do Relatório PDF em Paisagem

**Feature**: 003-relatorio-pdf-paisagem  
**Date**: 2026-01-29

## Summary

Esta feature **não altera** os contratos de API existentes. Apenas modifica a geração interna do PDF, mantendo a mesma interface REST.

## Endpoints Afetados

### GET /api/relatorios/{id}/download

**Status**: ✅ Sem mudanças no contrato

**Descrição**: Endpoint existente para download de relatório em formato PDF.

**Request**:
- **Method**: `GET`
- **Path**: `/api/relatorios/{id}/download`
- **Path Parameters**:
  - `id` (UUID): ID do relatório

**Response**:
- **Status Code**: `200 OK`
- **Content-Type**: `application/pdf`
- **Body**: Arquivo PDF (agora em orientação paisagem)

**Mudanças Internas** (não afetam contrato):
- PDF gerado em orientação paisagem (ao invés de retrato)
- Layout ajustado para evitar sobreposição de cabeçalhos
- Dados truncados com "..." quando necessário
- Colunas ID e "Ativo" omitidas
- Campos de data condicionalmente omitidos quando necessário

**Tratamento de Erros**:

| Status Code | Descrição |
|-------------|-----------|
| `404 Not Found` | Relatório não encontrado |
| `500 Internal Server Error` | Erro durante geração do PDF (novo comportamento conforme NFR-004) |

**Exemplo de Resposta de Erro (500)**:

```json
{
  "timestamp": "2026-01-29T14:30:00Z",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Erro ao gerar PDF: [mensagem descritiva do erro]",
  "path": "/api/relatorios/{id}/download"
}
```

---

## Notas de Implementação

### Compatibilidade

- ✅ **Backward Compatible**: Endpoint mantém mesma URL e parâmetros
- ✅ **Content-Type**: Mantém `application/pdf`
- ✅ **Status Codes**: Mantém códigos existentes, adiciona tratamento explícito de erro 500

### Mudanças Visuais (não afetam contrato)

As seguintes mudanças são apenas visuais e não alteram o contrato da API:

1. **Orientação**: PDF agora em paisagem
2. **Colunas**: ID e "Ativo" não aparecem mais
3. **Truncamento**: Dados truncados com "..." quando necessário
4. **Alinhamento**: Cabeçalhos e dados alinhados conforme especificado
5. **Datas**: Formato brasileiro (DD/MM/YYYY HH:mm) quando incluídas

---

## Validação

Para validar que o contrato não foi quebrado:

1. ✅ Endpoint mantém mesma URL
2. ✅ Request mantém mesmos parâmetros
3. ✅ Response mantém mesmo Content-Type (`application/pdf`)
4. ✅ Status codes mantidos (200, 404)
5. ✅ Novo status code 500 documentado para erros de geração

---

## Conclusão

**Status**: ✅ Nenhuma mudança de contrato necessária

Esta feature é uma melhoria interna de layout do PDF que não requer alterações nos contratos de API. O endpoint continua funcionando da mesma forma, apenas o conteúdo visual do PDF é melhorado.
