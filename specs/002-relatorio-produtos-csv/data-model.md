# Data Model: Relatório de Produtos em CSV e PDF

**Feature**: Endpoints para solicitar e baixar relatórios de produtos em formato CSV ou PDF  
**Date**: 2026-01-27  
**Status**: Complete

## Entidades de Domínio

### Relatório (Nova)

Entidade que representa um relatório de produtos solicitado e gerado pelo sistema.

**Campos**:
- `id` (UUID): Identificador único do relatório (gerado automaticamente)
- `status` (StatusRelatorio enum): Status atual do relatório (PENDENTE, PROCESSANDO, PRONTO, EXPIRADO, ERRO)
- `formato` (FormatoRelatorio enum): Formato do relatório (CSV ou PDF)
- `filtroAtivo` (Boolean): Filtro por status ativo/inativo aplicado (null = todos)
- `dataSolicitacao` (LocalDateTime): Data e hora em que o relatório foi solicitado
- `dataConclusao` (LocalDateTime): Data e hora em que o relatório foi concluído (null se ainda não concluído)
- `dataExpiracao` (LocalDateTime): Data e hora em que o relatório expira (24 horas após conclusão)
- `caminhoArquivo` (String): Caminho do arquivo CSV ou PDF no sistema de arquivos (null se ainda não gerado)
- `mensagemErro` (String): Mensagem de erro se status for ERRO (null caso contrário)

**Tabela**: `relatorios`

**Índices**:
- `idx_relatorio_status`: Índice no campo `status` (para consultas por status)
- `idx_relatorio_data_expiracao`: Índice no campo `dataExpiracao` (para job de limpeza)

**Localização**: `com.example.produtos.domain.relatorio.model.Relatorio`

**Exemplo**:
```java
Relatorio {
  id: UUID("550e8400-e29b-41d4-a716-446655440000")
  status: PRONTO
  formato: CSV
  filtroAtivo: true
  dataSolicitacao: 2026-01-27T10:00:00Z
  dataConclusao: 2026-01-27T10:00:05Z
  dataExpiracao: 2026-01-28T10:00:05Z
  caminhoArquivo: "reports/relatorio-produtos-550e8400-e29b-41d4-a716-446655440000.csv"
  mensagemErro: null
}
```

### Produto (Existente)

A entidade `Produto` já existe no sistema e será utilizada para gerar o conteúdo do relatório CSV.

**Campos Relevantes para CSV**:
- `id` (UUID): Identificador único
- `nome` (String): Nome do produto
- `descricao` (String): Descrição (pode ser null)
- `preco` (BigDecimal): Preço do produto
- `quantidadeEstoque` (Integer): Quantidade em estoque
- `ativo` (Boolean): Status ativo/inativo
- `dataCriacao` (LocalDateTime): Data de criação
- `dataAtualizacao` (LocalDateTime): Data de última atualização

**Operação de Leitura**:
- Produtos são lidos do banco usando `ProdutoRepository` com filtros opcionais
- Ordenação alfabética por nome (A-Z) usando locale pt-BR

## Enum: StatusRelatorio

Enum que representa os possíveis status de um relatório.

**Valores**:
- `PENDENTE`: Relatório foi solicitado mas ainda não iniciou processamento
- `PROCESSANDO`: Relatório está sendo gerado
- `PRONTO`: Relatório foi gerado com sucesso e está disponível para download
- `EXPIRADO`: Relatório expirou (24 horas após conclusão) e não está mais disponível
- `ERRO`: Erro ocorreu durante a geração do relatório (timeout ou outro erro)

**Localização**: `com.example.produtos.domain.relatorio.model.StatusRelatorio`

## Enum: FormatoRelatorio

Enum que representa os formatos disponíveis para relatórios.

**Valores**:
- `CSV`: Formato CSV (RFC 4180)
- `PDF`: Formato PDF (tabela formatada)

**Localização**: `com.example.produtos.domain.relatorio.model.FormatoRelatorio`

**Nota**: O formato é especificado via query parameter `formato` na solicitação (case-insensitive, padrão CSV).

**Transições de Estado**:
```
PENDENTE → PROCESSANDO → PRONTO → EXPIRADO
                ↓
              ERRO
```

## DTOs (Data Transfer Objects)

### RelatorioRequest (Novo)

DTO para solicitar geração de relatório.

**Campos**:
- `ativo` (Boolean, opcional): Filtro por status ativo/inativo (true = apenas ativos, false = apenas inativos, null = todos)

**Nota**: O formato é especificado via query parameter `formato` na URL, não no body.

**Validações**:
- Campo opcional (sem validações obrigatórias)
- Se não fornecido ou null, gera relatório de todos os produtos

**Localização**: `com.example.produtos.application.dto.RelatorioRequest`

**Exemplo**:
```json
{
  "ativo": true
}
```

ou

```json
{}
```

### RelatorioResponse (Novo)

DTO para resposta da solicitação de relatório e verificação de status.

**Campos**:
- `id` (UUID): Identificador único do relatório
- `status` (String): Status atual do relatório (enum convertido para string)
- `formato` (String): Formato do relatório (CSV ou PDF)
- `filtroAtivo` (Boolean): Filtro aplicado (null se não especificado)
- `dataSolicitacao` (String): Data de solicitação em ISO 8601
- `dataConclusao` (String, opcional): Data de conclusão em ISO 8601 (null se ainda não concluído)
- `dataExpiracao` (String, opcional): Data de expiração em ISO 8601 (null se ainda não concluído)
- `mensagemErro` (String, opcional): Mensagem de erro se status for ERRO
- `_links` (HATEOAS): Links para navegação da API (self, status, download quando pronto)

**Localização**: `com.example.produtos.application.dto.RelatorioResponse`

**Exemplo**:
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
      "href": "http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000/status"
    },
    "download": {
      "href": "http://localhost:8080/api/produtos/relatorios/550e8400-e29b-41d4-a716-446655440000/download"
    }
  }
}
```

## Relacionamentos

### Relatório → Produto (Leitura)

**Tipo**: Leitura unidirecional (Relatório não referencia Produto diretamente)

**Comportamento**:
- Relatório não mantém referência direta a produtos
- Produtos são lidos dinamicamente do banco durante geração do CSV
- Filtros são aplicados na consulta ao `ProdutoRepository`
- Relacionamento é temporal: produtos são lidos no momento da geração

**Justificativa**:
- Produtos podem mudar após geração do relatório
- Relatório é snapshot no momento da geração
- Não requer relacionamento persistente

## Regras de Negócio

### RN-001: Geração de Relatório Vazio
- **Regra**: Se não há produtos que atendem aos filtros, gerar relatório com apenas cabeçalhos (CSV ou PDF)
- **Implementação**: Verificar se lista de produtos está vazia antes de escrever dados
- **Comportamento**: Arquivo válido sempre é gerado no formato solicitado (mesmo que vazio)

### RN-002: Ordenação de Produtos
- **Regra**: Produtos devem ser ordenados alfabeticamente por nome (A-Z) usando locale pt-BR (aplicado tanto para CSV quanto PDF)
- **Implementação**: Usar `Collator.getInstance(new Locale("pt", "BR"))` para ordenação
- **Comportamento**: Ordenação trata corretamente acentos e caracteres especiais, garantindo consistência entre formatos

### RN-003: Formato de Datas no Relatório
- **Regra**: Campos de data (dataCriacao, dataAtualizacao) devem usar formato ISO 8601 com UTC tanto em CSV quanto PDF
- **Implementação**: Converter `LocalDateTime` para `ZonedDateTime` com UTC e formatar como ISO 8601
- **Formato**: "2026-01-27T10:30:00Z"
- **Comportamento**: Garante consistência de formato de data entre CSV e PDF

### RN-004: Timeout de Processamento
- **Regra**: Timeout máximo de 60 segundos para geração de relatório
- **Implementação**: Usar `CompletableFuture.get(60, TimeUnit.SECONDS)` ou executor com timeout
- **Comportamento**: Se timeout excedido, relatório fica com status ERRO e mensagem de erro

### RN-005: Expiração de Relatórios
- **Regra**: Relatórios expiram 24 horas após conclusão
- **Implementação**: Calcular `dataExpiracao = dataConclusao + 24 horas` ao concluir geração
- **Comportamento**: Após expiração, status muda para EXPIRADO e download retorna 404

### RN-006: Limpeza Automática
- **Regra**: Job agendado remove relatórios expirados periodicamente
- **Implementação**: `@Scheduled` executando a cada hora, removendo arquivos e registros expirados
- **Comportamento**: Limpeza remove arquivo CSV do filesystem e registro do banco

### RN-007: Múltiplos Downloads
- **Regra**: Relatório pode ser baixado múltiplas vezes até expiração
- **Implementação**: Endpoint de download verifica apenas status PRONTO e não expirado
- **Comportamento**: Não há limite de downloads, apenas verificação de expiração

## Validações

### Validação de Entrada (Request)
1. **Campo `ativo` opcional**: Sem validações obrigatórias
2. **Tipo**: Boolean ou null (aceita ambos)

### Validação de Negócio (Service)
1. **Relatório existe**: Verificar se ID existe antes de download ou verificação de status
2. **Relatório não expirado**: Verificar `dataExpiracao` antes de permitir download
3. **Status válido**: Verificar status antes de operações (ex: download só se PRONTO)

## Persistência

### Operação de Criação

**Método**: `RelatorioRepository.save(Relatorio relatorio)`

**Comportamento**:
- Cria novo registro com status PENDENTE
- ID gerado automaticamente (UUID)
- `dataSolicitacao` definida como momento atual
- `dataConclusao` e `dataExpiracao` inicialmente null

### Operação de Atualização

**Método**: `RelatorioRepository.save(Relatorio relatorio)`

**Comportamento**:
- Atualiza status durante processamento (PENDENTE → PROCESSANDO → PRONTO/ERRO)
- Atualiza `dataConclusao` quando concluído
- Atualiza `dataExpiracao` quando concluído (dataConclusao + 24h)
- Atualiza `caminhoArquivo` quando arquivo é gerado
- Atualiza `mensagemErro` se status for ERRO

### Operação de Leitura

**Métodos**:
- `findById(UUID id)`: Busca relatório por ID
- `findByStatusAndDataExpiracaoBefore(StatusRelatorio status, LocalDateTime data)`: Para job de limpeza

**Performance**:
- Índices em `status` e `dataExpiracao` otimizam consultas

### Operação de Exclusão

**Método**: `RelatorioRepository.delete(Relatorio relatorio)`

**Comportamento**:
- Usado pelo job de limpeza para remover relatórios expirados
- Remove registro do banco e arquivo do filesystem

## Estado e Transições

### Estados do Relatório

**PENDENTE**:
```
Relatorio {
  status: PENDENTE
  dataConclusao: null
  caminhoArquivo: null
}
```

**PROCESSANDO**:
```
Relatorio {
  status: PROCESSANDO
  dataConclusao: null
  caminhoArquivo: null
}
```

**PRONTO**:
```
Relatorio {
  status: PRONTO
  dataConclusao: 2026-01-27T10:00:05Z
  dataExpiracao: 2026-01-28T10:00:05Z
  caminhoArquivo: "reports/relatorio-produtos-{id}.csv"
}
```

**ERRO**:
```
Relatorio {
  status: ERRO
  dataConclusao: null (ou data do erro)
  mensagemErro: "Timeout excedido após 60 segundos"
  caminhoArquivo: null
}
```

**EXPIRADO**:
```
Relatorio {
  status: EXPIRADO
  dataConclusao: 2026-01-27T10:00:05Z
  dataExpiracao: 2026-01-28T10:00:05Z (passada)
  caminhoArquivo: "reports/relatorio-produtos-{id}.csv" (arquivo pode ter sido removido)
}
```

### Transições de Estado

```
1. Solicitação → PENDENTE
2. Início processamento → PROCESSANDO
3. Sucesso → PRONTO
4. Erro/Timeout → ERRO
5. Após 24h → EXPIRADO (automático ou verificação on-demand)
6. Limpeza → DELETED (removido do banco)
```

## Índices e Performance

### Índices Necessários

**Tabela `relatorios`**:
- `idx_relatorio_status`: Índice no campo `status` (para consultas por status)
- `idx_relatorio_data_expiracao`: Índice no campo `dataExpiracao` (para job de limpeza eficiente)

**Justificativa**:
- Consultas por status são frequentes (verificação de status, downloads)
- Job de limpeza precisa buscar relatórios expirados eficientemente

### Operações de Leitura

**Busca por ID**:
- `findById(UUID id)`: Usa índice primário (id), O(1)

**Busca para limpeza**:
- `findByStatusAndDataExpiracaoBefore(StatusRelatorio status, LocalDateTime data)`: Usa índices compostos

**Busca de produtos para CSV**:
- `ProdutoRepository.findAll()` ou com filtros: Pode usar índices existentes em `ativo` e `nome`

### Operações de Escrita

**Criação/Atualização**:
- `save()`: Operação padrão do Spring Data JPA
- Performance adequada para volumes esperados

## Migrações de Banco de Dados

### Migração Necessária

**Criação da tabela `relatorios`**:

```sql
CREATE TABLE relatorios (
    id VARCHAR(36) PRIMARY KEY,
    status VARCHAR(20) NOT NULL,
    formato VARCHAR(10) NOT NULL,
    filtro_ativo BOOLEAN,
    data_solicitacao TIMESTAMP NOT NULL,
    data_conclusao TIMESTAMP,
    data_expiracao TIMESTAMP,
    caminho_arquivo VARCHAR(500),
    mensagem_erro VARCHAR(1000),
    CONSTRAINT chk_status CHECK (status IN ('PENDENTE', 'PROCESSANDO', 'PRONTO', 'EXPIRADO', 'ERRO')),
    CONSTRAINT chk_formato CHECK (formato IN ('CSV', 'PDF'))
);

CREATE INDEX idx_relatorio_status ON relatorios(status);
CREATE INDEX idx_relatorio_data_expiracao ON relatorios(data_expiracao);
```

**Nota**: Com `hibernate.ddl-auto: update`, Hibernate criará a tabela automaticamente. Para produção, migração manual é recomendada.

## Considerações de Integridade

### Integridade Referencial
- Nenhuma violação: Relatório não referencia Produto diretamente
- Relacionamento é temporal (leitura no momento da geração)

### Integridade de Dados
- UUID garante unicidade de IDs
- Constraint CHECK garante valores válidos de status
- Validação de expiração previne downloads de relatórios expirados

### Concorrência
- Processamento assíncrono permite múltiplas solicitações simultâneas
- Status atualizado atomicamente durante transições
- Múltiplos downloads simultâneos são seguros (leitura apenas)

### Armazenamento de Arquivos
- Arquivos CSV e PDF armazenados em diretório configurável (`reports/`)
- Nome único baseado em ID e formato previne conflitos (ex: `relatorio-produtos-{id}.csv` ou `relatorio-produtos-{id}.pdf`)
- Limpeza automática previne acúmulo de arquivos
