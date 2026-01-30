# Feature Specification: Relatório de Produtos em CSV e PDF

**Feature Branch**: `002-relatorio-produtos-csv`  
**Created**: 2026-01-27  
**Status**: Draft  
**Input**: User description: "adicionar endpoint para solicitar relatório de produtos e endpoint para solicitar o download do relatorio em formato CSV"

## Clarifications

### Session 2026-01-27

- Q: Quais campos específicos do Produto devem aparecer como colunas no arquivo CSV gerado? → A: Todos os campos principais: id, nome, descricao, preco, quantidadeEstoque, ativo, dataCriacao, dataAtualizacao
- Q: Quando não há produtos que atendem aos critérios de filtro, o sistema deve gerar CSV vazio (apenas cabeçalhos) ou retornar erro informativo? → A: Gerar CSV vazio (apenas cabeçalhos) - sempre retorna arquivo CSV válido
- Q: Qual deve ser o timeout máximo para geração de relatórios e como o sistema deve se comportar quando o timeout é excedido? → A: Timeout de 60 segundos - após exceder, relatório fica com status ERRO e pode ser consultado
- Q: Como os produtos devem ser ordenados no arquivo CSV gerado? → A: Ordenação alfabética por nome (A-Z) usando locale pt-BR - consistente com listagem existente
- Q: Qual formato deve ser usado para campos de data (dataCriacao, dataAtualizacao) no arquivo CSV? → A: ISO 8601 com timezone UTC (ex: "2026-01-27T10:30:00Z") - consistente com respostas da API
- Q: Os endpoints de relatórios requerem autenticação/autorização ou são públicos? → A: Não requer autenticação/autorização (API pública interna ou ambiente isolado)
- Q: Qual formato deve ser usado para logs de auditoria (geração e download de relatórios)? → A: Logs estruturados em JSON (campos: timestamp, level, relatorioId, action, status, etc.)
- Q: Como mensurar "sem degradação" para requisições concorrentes de relatórios? → A: Latência p95 < 2x da latência em carga única (ex: se único request leva 1s, p95 com 10 concorrentes < 2s)
- Q: Como o sistema deve lidar com relatórios muito grandes (milhares de produtos)? → A: Gerar normalmente sem aviso adicional (cliente verifica status via endpoint)
- Q: Os endpoints de relatórios devem ter rate limiting ou throttling? → A: Sem rate limiting (ambiente controlado, não necessário para MVP)
- Q: Quais condições de teste específicas devem ser usadas para validar NFR-002 (concurrent requests sem degradação)? → A: 10 requests concorrentes, duração mínima 30 segundos, carga base de 1 request isolado medido primeiro
- Q: Qual estrutura exata deve ser usada para logs estruturados JSON conforme NFR-003? → A: Um objeto JSON por linha (JSONL/NDJSON), cada objeto contém todos os campos especificados como propriedades de primeiro nível
- Q: Quais condições de teste específicas devem ser usadas para validar SC-007 (95% success rate)? → A: 100 requisições sequenciais cobrindo todas operações CRUD de relatórios (POST solicitar, GET status, GET download), período de observação durante execução do teste, excluir erros 400 esperados de validação
- Q: O sistema deve suportar apenas CSV ou também PDF para download de relatórios? → A: Adicionar suporte a PDF além de CSV (ambos os formatos disponíveis)
- Q: Como o usuário deve especificar o formato (CSV ou PDF) ao solicitar a geração do relatório? → A: Query parameter na URL (ex: POST /api/produtos/relatorios?formato=csv ou ?formato=pdf)
- Q: Quando o usuário solicita um relatório sem especificar o query parameter formato, qual deve ser o comportamento padrão? → A: Usar CSV como formato padrão (compatibilidade retroativa)
- Q: Quais valores exatos devem ser aceitos para o query parameter formato e o sistema deve ser case-sensitive ou case-insensitive? → A: Valores `csv` e `pdf` case-insensitive (aceita CSV, PDF, Csv, Pdf, etc.)
- Q: O relatório PDF deve ter a mesma estrutura de dados que o CSV (mesmos campos, mesma ordenação alfabética) ou pode ter uma formatação diferente? → A: Mesma estrutura de dados (mesmos campos, mesma ordenação alfabética), mas com formatação otimizada para PDF (tabela formatada, possivelmente cabeçalho/rodapé)

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Solicitar Geração de Relatório de Produtos (Priority: P1)

Como usuário da API, quero solicitar a geração de um relatório de produtos em formato CSV ou PDF para que eu possa obter uma visão consolidada dos produtos do sistema para análise ou exportação.

**Why this priority**: A solicitação de geração do relatório é o primeiro passo necessário. Sem esta funcionalidade, não há relatório para baixar. É o MVP mínimo necessário para demonstrar valor.

**Independent Test**: Pode ser testado independentemente enviando uma requisição POST para solicitar a geração do relatório e verificando que:
- O sistema aceita a solicitação e retorna um identificador único do relatório
- A resposta inclui links para ações relacionadas (HATEOAS)
- O sistema valida parâmetros de filtro e formato quando fornecidos
- O sistema aceita query parameter `formato` com valores `csv` ou `pdf`

**Acceptance Scenarios**:

1. **Given** que existem produtos no sistema, **When** eu envio uma requisição POST para solicitar geração de relatório sem filtros, **Then** o sistema aceita a solicitação, retorna status 202 (Accepted) com identificador do relatório, e inclui links HATEOAS para verificar status e baixar o relatório quando pronto
2. **Given** que existem produtos ativos e inativos no sistema, **When** eu envio uma requisição POST solicitando relatório apenas de produtos ativos, **Then** o sistema aceita a solicitação e o relatório gerado contém apenas produtos ativos
3. **Given** que envio uma requisição com parâmetros de filtro ou formato inválidos, **When** o sistema valida os dados, **Then** retorna erro 400 (Bad Request) informando quais parâmetros são inválidos
4. **Given** que envio uma requisição POST com query parameter `formato=csv` (ou variações case-insensitive como `CSV`, `Csv`), **When** o sistema processa a solicitação, **Then** o relatório é gerado em formato CSV
5. **Given** que envio uma requisição POST com query parameter `formato=pdf` (ou variações case-insensitive como `PDF`, `Pdf`), **When** o sistema processa a solicitação, **Then** o relatório é gerado em formato PDF
6. **Given** que solicito um relatório sem especificar formato via query parameter, **When** o sistema processa a solicitação, **Then** o sistema usa CSV como formato padrão e gera o relatório em CSV

---

### User Story 2 - Baixar Relatório CSV ou PDF Gerado (Priority: P2)

Como usuário da API, quero baixar um relatório CSV ou PDF que foi previamente solicitado para que eu possa obter o arquivo com os dados dos produtos para análise ou importação em outras ferramentas.

**Why this priority**: Após solicitar a geração do relatório, a capacidade de baixá-lo é essencial para completar o fluxo de uso. Permite que o usuário obtenha o arquivo CSV com os dados solicitados.

**Independent Test**: Pode ser testado independentemente fazendo uma requisição GET para baixar um relatório usando seu identificador, verificando que:
- O sistema retorna o arquivo no formato solicitado (CSV ou PDF) quando o relatório está pronto
- O arquivo contém os dados corretos dos produtos
- O sistema retorna erro apropriado quando o relatório não existe ou ainda não está pronto
- O cabeçalho Content-Type indica o formato correto (text/csv ou application/pdf)

**Acceptance Scenarios**:

1. **Given** que um relatório foi gerado e está pronto, **When** eu faço uma requisição GET para baixar o relatório usando seu identificador, **Then** o sistema retorna o arquivo no formato solicitado (CSV ou PDF) com status 200, cabeçalho Content-Type correto (text/csv ou application/pdf), e o arquivo contém todas as informações dos produtos solicitados
2. **Given** que um relatório ainda está sendo processado, **When** eu faço uma requisição GET para baixar o relatório, **Then** o sistema retorna status 202 (Accepted) indicando que o relatório ainda está sendo processado
3. **Given** que não existe relatório com o identificador fornecido, **When** eu faço uma requisição GET para baixar o relatório, **Then** o sistema retorna erro 404 (Not Found)
4. **Given** que um relatório foi gerado, **When** eu faço o download do arquivo, **Then** o arquivo contém cabeçalhos apropriados (nome das colunas para CSV ou cabeçalho de tabela para PDF) e dados formatados corretamente no formato solicitado

---

### Edge Cases

- **Relatório vazio**: Quando não há produtos que atendem aos critérios de filtro, o sistema deve gerar relatório vazio contendo apenas cabeçalhos (nomes das colunas para CSV ou cabeçalho de tabela para PDF), mantendo consistência e sempre retornando arquivo válido no formato solicitado
- **Relatório muito grande**: Sistema deve gerar o relatório normalmente mesmo para grandes volumes (até 10.000 produtos conforme NFR-001). Cliente pode verificar status via endpoint de status. Não há aviso adicional sobre tempo de processamento estimado
- **Solicitação duplicada**: O que acontece quando o mesmo usuário solicita múltiplos relatórios com os mesmos parâmetros? Sistema deve gerar novos relatórios ou reutilizar existentes? Assumir que cada solicitação gera um novo relatório (mesmo com mesmos filtros e formato)
- **Formato não especificado**: Quando o usuário solicita um relatório sem especificar o formato via query parameter, o sistema usa CSV como formato padrão para manter compatibilidade retroativa
- **Timeout de processamento**: Sistema deve ter timeout máximo de 60 segundos para geração de relatórios. Se o timeout for excedido, o relatório fica com status ERRO e pode ser consultado posteriormente para identificar a falha
- **Download múltiplo**: Um relatório pode ser baixado múltiplas vezes? Assumir que sim, permitindo downloads repetidos até expiração
- **Expiração de relatório**: Por quanto tempo um relatório gerado permanece disponível para download? Assumir período padrão (ex: 24 horas) após geração

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST allow users to request generation of a product report in CSV or PDF format
- **FR-002**: System MUST return a unique report identifier when a report generation is requested
- **FR-003**: System MUST support filtering products by status (active/inactive) when generating reports
- **FR-004**: System MUST validate filter parameters and format parameter, returning error 400 with specific details if invalid
- **FR-005**: System MUST allow users to download a generated report file (CSV or PDF) using the report identifier
- **FR-006**: System MUST return the report file with appropriate Content-Type header (text/csv for CSV or application/pdf for PDF) when report is ready
- **FR-007**: System MUST return status 202 (Accepted) when report is still being processed
- **FR-008**: System MUST return error 404 (Not Found) when report identifier does not exist
- **FR-009**: System MUST include headers (column names for CSV or table headers for PDF) in the generated report file
- **FR-010**: System MUST format product data correctly in the requested format (CSV: proper escaping, delimiters, encoding per RFC 4180; PDF: properly formatted table with all product fields)
- **FR-011**: System MUST include HATEOAS links in report request responses for navigation (status check, download)
- **FR-012**: System MUST return appropriate HTTP status codes (202 for accepted, 200 for ready, 400 for validation errors, 404 for not found, 500 for server errors)
- **FR-013**: System MUST handle report generation asynchronously to avoid blocking the API request
- **FR-014**: System MUST support downloading the same report multiple times until expiration
- **FR-015**: System MUST expire reports after a reasonable period (default: 24 hours) and return 404 for expired reports
- **FR-016**: System MUST generate report file with headers only (no data rows) when no products match the filter criteria, ensuring a valid file is always returned in the requested format
- **FR-017**: System MUST enforce a maximum timeout of 60 seconds for report generation. If timeout is exceeded, report status MUST be set to ERRO and the error can be queried via status endpoint
- **FR-018**: System MUST order products alphabetically by name (A-Z) using locale pt-BR in the generated report file (CSV or PDF), consistent with existing product listing behavior
- **FR-019**: System MUST format date fields (dataCriacao, dataAtualizacao) using ISO 8601 format with UTC timezone (e.g., "2026-01-27T10:30:00Z") in both CSV and PDF formats, consistent with API responses
- **FR-020**: System MUST allow users to specify the desired report format (CSV or PDF) via query parameter `formato` when requesting report generation (e.g., `POST /api/produtos/relatorios?formato=csv`). The parameter value MUST be case-insensitive (accepts `csv`, `CSV`, `Csv`, `pdf`, `PDF`, `Pdf`, etc.)
- **FR-021**: System MUST validate the `formato` query parameter and return error 400 if an unsupported format is specified. If the parameter is missing, system MUST use CSV as the default format
- **FR-022**: System MUST generate PDF reports with proper table formatting, including all product fields (id, nome, descricao, preco, quantidadeEstoque, ativo, dataCriacao, dataAtualizacao) in a readable table layout. PDF reports MUST contain the same data structure as CSV (same fields, same alphabetical ordering by name using locale pt-BR), but with formatting optimized for PDF (formatted table, possibly header/footer)

### Non-Functional Requirements

- **NFR-001**: System MUST generate reports for up to 10,000 products within 30 seconds (measured from request acceptance to report ready)
- **NFR-002**: System MUST support concurrent report generation requests without degradation. Latency p95 MUST be less than 2x the latency under single request load (e.g., if single request takes 1s, p95 with 10 concurrent requests MUST be < 2s). **Test conditions**: 10 concurrent requests, minimum test duration 30 seconds, baseline load measured first with 1 isolated request
- **NFR-003**: System MUST log all report generation requests and downloads for audit purposes in structured JSON format (fields: timestamp, level, relatorioId, action, status, etc.). **Format**: One JSON object per line (JSONL/NDJSON format), each object contains all specified fields as first-level properties

### Key Entities *(include if feature involves data)*

- **Relatório**: Representa um relatório de produtos solicitado e gerado pelo sistema com as seguintes características principais:
  - Identificador único (ID) gerado automaticamente
  - Status do relatório (pendente, processando, pronto, expirado, erro)
  - Formato do relatório (CSV ou PDF)
  - Parâmetros de filtro utilizados na geração (status ativo/inativo, etc.)
  - Data e hora de solicitação
  - Data e hora de conclusão (quando pronto)
  - Data de expiração
  - Caminho ou referência para o arquivo gerado (CSV ou PDF)
  - Regras de negócio: relatório expira após período determinado, relatório pode ser baixado múltiplas vezes até expiração

- **Produto**: Entidade existente que será incluída no relatório (CSV ou PDF) com todos os campos principais: id, nome, descricao, preco, quantidadeEstoque, ativo, dataCriacao, dataAtualizacao

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Users can request a product report generation and receive confirmation with report identifier within 1 second
- **SC-002**: Users can download a generated report file (CSV or PDF) within 2 seconds of request when report is ready
- **SC-003**: System generates reports (CSV or PDF) containing up to 10,000 products within 30 seconds from request acceptance
- **SC-004**: Report files downloaded contain all requested product data with correct formatting (CSV: proper headers, escaping, encoding per RFC 4180; PDF: properly formatted table with optimized layout, possibly including header/footer) and products ordered alphabetically by name (A-Z) using locale pt-BR. Both CSV and PDF formats MUST contain the same data structure (same fields, same ordering)
- **SC-005**: System handles validation errors and returns appropriate error messages within 500 milliseconds
- **SC-006**: System maintains data integrity by ensuring reports (CSV or PDF) reflect current product data at time of generation
- **SC-007**: 95% of report generation requests complete successfully without errors (excluding expected validation errors from user input). **Validation conditions**: 100 sequential requests covering all report CRUD operations (POST request, GET status, GET download), observation period during test execution, exclude expected 400 validation errors
- **SC-008**: System provides discoverable API navigation through HATEOAS links in report request responses

## Assumptions

- Relatórios são gerados de forma assíncrona (não bloqueiam a requisição inicial)
- Relatórios incluem todos os campos principais dos produtos: id, nome, descricao, preco, quantidadeEstoque, ativo, dataCriacao, dataAtualizacao
- Formato CSV segue padrão RFC 4180 (delimitador vírgula, aspas para campos com vírgulas, encoding UTF-8)
- Formato PDF deve ser gerado com tabela formatada contendo todos os campos dos produtos, mantendo a mesma estrutura de dados do CSV (mesmos campos, mesma ordenação alfabética), mas com formatação otimizada para PDF (layout de tabela formatada, possivelmente incluindo cabeçalho/rodapé)
- Campos de data em ambos os formatos (CSV e PDF) usam formato ISO 8601 com timezone UTC (ex: "2026-01-27T10:30:00Z"), consistente com respostas da API
- Relatórios expiram após 24 horas da geração (período padrão)
- Sistema suporta filtros básicos por status (ativo/inativo) na solicitação inicial
- Formato padrão é CSV quando o query parameter `formato` não é especificado (compatibilidade retroativa)
- Query parameter `formato` aceita valores case-insensitive (`csv`, `CSV`, `Csv`, `pdf`, `PDF`, `Pdf`, etc.)
- Relatórios podem ser baixados múltiplas vezes até expiração
- Sistema mantém histórico de relatórios gerados para auditoria
- Endpoints de relatórios não requerem autenticação/autorização (API pública interna ou ambiente isolado)
- Endpoints de relatórios não implementam rate limiting ou throttling (ambiente controlado, não necessário para MVP)
