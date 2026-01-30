# Feature Specification: API CRUD de Produtos

**Feature Branch**: `001-produtos-crud`  
**Created**: 2026-01-27  
**Last Updated**: 2026-01-27  
**Status**: Draft  
**Input**: User description: "Projeto para aprendizado de springboot e java 21. Será desenvolvido uma API para CRUD de Produtos" + "adicione upload/download de imagens à feature 001-produtos-crud existente"

## Clarifications

### Session 2026-01-27

- Q: A API requer autenticação/autorização ou é pública para este projeto de aprendizado? → A: API pública - sem autenticação/autorização (simples para aprendizado)
- Q: Como o sistema deve lidar com atualizações simultâneas do mesmo produto? → A: Last-write-wins - última atualização sobrescreve a anterior (simples, adequado para aprendizado)
- Q: A API deve implementar rate limiting ou proteção contra abuso de requisições? → A: Sem rate limiting - API aceita requisições ilimitadas (adequado para aprendizado)
- Q: Qual tipo de identificador único será usado para produtos? → A: UUID v7 - ordenável por tempo, adequado para sistemas distribuídos e aprendizado de boas práticas modernas
- Q: Produtos inativos podem ser atualizados normalmente ou apenas reativados? → A: Produtos inativos podem ser atualizados normalmente via PUT/PATCH (qualquer campo), incluindo reativação
- Q: Como o sistema deve responder quando uma página inexistente é solicitada na paginação? → A: Retorna lista vazia com metadados de paginação corretos (totalElements=0, totalPages calculado) e status 200
- Q: Qual é a ordenação padrão na listagem de produtos? → A: Ordenar por nome (alfabética A-Z)
- Q: Qual é o tamanho máximo de página permitido na listagem? → A: 20 itens por página (valor máximo)
- Q: O campo 'ativo' pode ser fornecido na criação de produto ou sempre será true por padrão? → A: Campo 'ativo' é opcional na criação (POST); se omitido, padrão é true
- Q: A paginação deve começar em 0 ou em 1? → A: Página deve começar em 1 e não em 0 como está atualmente
- Q: FR-015 sobre prevenir redução de estoque em produtos inativos aplica-se a PUT, PATCH ou ambos? E o que significa exatamente "reduction"? → A: Aplica-se a PUT e PATCH. Produtos inativos podem ter estoque aumentado ou mantido igual, mas não podem ter estoque reduzido (novo valor < valor atual)
- Q: Qual formato JSON deve ser usado para respostas de erro da API? → A: Padrão RFC 7807 (Problem Details for HTTP APIs) com campos: type, title, status, detail, instance
- Q: Quais requisitos de observabilidade (logging, métricas, tracing) devem ser implementados? → A: Logging detalhado incluindo request/response completo, tempos de execução, e IDs de correlação para rastreamento
- Q: Como o sistema deve lidar com violações de tamanho de campos (nome 3-100 caracteres, descrição máximo 500)? → A: Retornar erro 400 com detalhes específicos do campo violado no formato RFC 7807 Problem Details
- Q: A API deve suportar ordenação customizada na listagem de produtos (por preço, data, etc.) ou apenas ordenação padrão por nome? → A: Apenas ordenação padrão por nome (A-Z), sem parâmetros de ordenação customizada (simplicidade para aprendizado)
- Q: Qual locale deve ser usado para ordenação alfabética de produtos por nome? → A: pt-BR (Português Brasil) - ordenação considerando acentos e caracteres especiais do português
- Q: Em que condições os Success Criteria de performance devem ser validados? → A: Ambiente local (desenvolvimento) - sem carga adicional, apenas requisições isoladas
- Q: Qual tipo de dados deve ser usado para representar o preço do produto? → A: BigDecimal - precisão decimal exata, recomendado para valores monetários
- Q: Qual nível de log deve ser usado para o logging detalhado especificado em NFR-001? → A: INFO para requisições/respostas e tempos, DEBUG para payloads completos
- Q: Qual formato deve ser usado para timestamps (dataCriacao, dataAtualizacao) nas respostas da API? → A: ISO 8601 com timezone UTC (ex: "2026-01-27T10:30:00Z")
- Q: SC-009 sobre 95% de operações bem-sucedidas precisa especificar período de observação e condições de teste? → A: Sim - especificar período de observação e condições de teste para tornar o critério testável e mensurável
- Q: Qual formato deve ser usado para logging estruturado especificado em NFR-001? → A: JSON estruturado (um objeto JSON por linha) para facilitar parsing e análise
- Q: Onde deve ocorrer a validação do tamanho máximo de página (20 itens)? → A: Validação no controller (antes de chamar o service) - retorna erro 400 imediatamente
- Q: Como o sistema deve tratar erros 500 (server errors) em termos de nível de detalhe da mensagem? → A: Detalhes completos em desenvolvimento (stack trace), mensagem genérica em produção
- Q: Qual formato e origem dos correlation IDs mencionados em NFR-001? → A: Servidor gera UUID v4 automaticamente se header X-Correlation-ID ausente; cliente pode fornecer via header X-Correlation-ID
- Q: Como o sistema deve responder quando o filesystem está cheio ou sem espaço durante upload de imagem? → A: Retornar erro 507 (Insufficient Storage) seguindo padrão HTTP
- Q: Como o sistema deve se comportar quando não é possível remover a imagem anterior durante substituição? → A: Continuar com o novo upload e registrar aviso no log (arquivo anterior permanece no filesystem)
- Q: O sistema deve validar conteúdo real do arquivo (magic bytes) além de Content-Type e extensão? → A: Sim, validar magic bytes para garantir segurança adicional
- Q: O sistema deve criar automaticamente o diretório de imagens se não existir? → A: Sim, criar automaticamente se não existir (na inicialização ou primeiro upload)
- Q: Quando um produto é desativado (soft delete), o que deve acontecer com a imagem associada? → A: Manter imagem no filesystem e campo caminhoImagem no produto (histórico preservado)

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Criar Produto (Priority: P1)

Como usuário da API, quero criar novos produtos no sistema para que eu possa gerenciar meu catálogo de produtos.

**Why this priority**: Criar produtos é a operação fundamental do CRUD. Sem esta funcionalidade, não há dados para gerenciar. É o MVP mínimo necessário para demonstrar valor.

**Independent Test**: Pode ser testado independentemente enviando uma requisição POST para criar um produto e verificando que:
- O produto é criado com sucesso (status 201)
- Os dados fornecidos são persistidos corretamente
- A resposta inclui links para ações relacionadas (HATEOAS)
- Validações de domínio são aplicadas (nome único, preço positivo)

**Acceptance Scenarios**:

1. **Given** que não existe produto com nome "Notebook Dell" no sistema, **When** eu envio uma requisição POST com dados válidos (nome, preço, quantidade de estoque), **Then** o sistema cria o produto, retorna status 201, e inclui links HATEOAS na resposta
2. **Given** que já existe um produto com nome "Notebook Dell", **When** eu tento criar outro produto com o mesmo nome, **Then** o sistema retorna erro 409 (Conflito) informando que o nome já existe
3. **Given** que envio uma requisição com preço zero ou negativo, **When** o sistema valida os dados, **Then** retorna erro 400 (Bad Request) informando que o preço deve ser maior que zero
4. **Given** que envio uma requisição sem campos obrigatórios (nome ou preço), **When** o sistema valida os dados, **Then** retorna erro 400 listando os campos obrigatórios ausentes

---

### User Story 2 - Listar e Buscar Produtos (Priority: P2)

Como usuário da API, quero listar produtos existentes e buscar um produto específico por ID para que eu possa visualizar o catálogo e acessar detalhes de produtos individuais.

**Why this priority**: Após criar produtos, a capacidade de visualizá-los é essencial para validar que os dados foram persistidos corretamente e para navegar pelo catálogo. É a segunda operação mais importante do CRUD.

**Independent Test**: Pode ser testado independentemente fazendo requisições GET para listar produtos e buscar por ID, verificando que:
- A listagem retorna produtos com paginação, ordenados alfabeticamente por nome (A-Z)
- A busca por ID retorna o produto correto ou erro 404 se não existir
- As respostas incluem links HATEOAS para navegação
- Produtos inativos não aparecem na listagem padrão (mas podem ser filtrados)

**Acceptance Scenarios**:

1. **Given** que existem 25 produtos no sistema, **When** eu faço uma requisição GET para listar produtos com página 1 e tamanho de página 20 (padrão e máximo), **Then** o sistema retorna a primeira página com 20 produtos, informações de paginação, e links HATEOAS para próxima/anterior
2. **Given** que existe um produto com ID 5 no sistema, **When** eu faço uma requisição GET para buscar produto por ID 5, **Then** o sistema retorna os dados completos do produto com links HATEOAS
3. **Given** que não existe produto com ID 999, **When** eu faço uma requisição GET para buscar produto por ID 999, **Then** o sistema retorna erro 404 (Not Found)
4. **Given** que existem produtos ativos e inativos no sistema, **When** eu faço uma requisição GET para listar produtos sem filtro, **Then** o sistema retorna apenas produtos ativos por padrão
5. **Given** que existem produtos ativos e inativos, **When** eu faço uma requisição GET com parâmetro ativo=false, **Then** o sistema retorna apenas produtos inativos

---

### User Story 3 - Atualizar Produtos (Priority: P3)

Como usuário da API, quero atualizar informações de produtos existentes (completamente ou parcialmente) para que eu possa manter os dados do catálogo atualizados.

**Why this priority**: Atualização é essencial para manutenção de dados, mas depende de produtos já criados. Permite correção de erros e ajustes de preços/estoque sem necessidade de recriar produtos.

**Independent Test**: Pode ser testado independentemente fazendo requisições PUT e PATCH para atualizar produtos, verificando que:
- PUT atualiza todos os campos fornecidos
- PATCH atualiza apenas campos fornecidos
- Validações de domínio são mantidas (nome único, preço positivo)
- Produtos inativos podem ser reativados
- Respostas incluem links HATEOAS

**Acceptance Scenarios**:

1. **Given** que existe um produto com ID 3 e preço 100.00, **When** eu faço uma requisição PUT atualizando o preço para 150.00, **Then** o sistema atualiza o produto, retorna os dados atualizados com links HATEOAS, e a data de atualização é modificada
2. **Given** que existe um produto com ID 3, **When** eu faço uma requisição PATCH atualizando apenas o campo quantidadeEstoque para 50, **Then** o sistema atualiza apenas esse campo, mantendo os demais inalterados
3. **Given** que existe um produto com nome "Produto A" e outro com nome "Produto B", **When** eu tento atualizar "Produto B" para ter nome "Produto A", **Then** o sistema retorna erro 409 (Conflito) informando que o nome já existe
4. **Given** que existe um produto ativo, **When** eu faço uma requisição PATCH atualizando o campo ativo para false, **Then** o sistema desativa o produto e ele não aparece mais em listagens padrão
5. **Given** que existe um produto inativo, **When** eu faço uma requisição PATCH atualizando o campo ativo para true, **Then** o sistema reativa o produto e ele volta a aparecer em listagens

---

### User Story 4 - Desativar Produto (Priority: P4)

Como usuário da API, quero desativar produtos sem removê-los fisicamente do sistema para que eu possa manter histórico de produtos que não estão mais disponíveis.

**Why this priority**: Desativação (soft delete) é importante para manter histórico e auditoria, mas é menos crítica que as operações de criação, leitura e atualização. Permite "remover" produtos sem perder dados históricos.

**Independent Test**: Pode ser testado independentemente fazendo uma requisição DELETE para desativar um produto, verificando que:
- O produto é marcado como inativo (não removido fisicamente)
- O produto não aparece mais em listagens padrão
- O produto ainda pode ser acessado diretamente por ID se necessário
- A resposta retorna status 204 (No Content)

**Acceptance Scenarios**:

1. **Given** que existe um produto ativo com ID 7, **When** eu faço uma requisição DELETE para desativar o produto, **Then** o sistema marca o produto como inativo (ativo=false), retorna status 204, e o produto não aparece mais em listagens padrão
2. **Given** que um produto foi desativado, **When** eu faço uma requisição GET para listar produtos, **Then** o produto desativado não aparece na lista (a menos que eu filtre explicitamente por ativo=false)
3. **Given** que não existe produto com ID 999, **When** eu faço uma requisição DELETE para desativar produto 999, **Then** o sistema retorna erro 404 (Not Found)

---

### User Story 5 - Upload de Imagem de Produto (Priority: P5)

Como usuário da API, quero fazer upload de uma imagem para um produto existente para que eu possa associar uma imagem visual ao produto no catálogo.

**Why this priority**: Upload de imagem complementa o CRUD básico, permitindo enriquecer produtos com imagens. É uma funcionalidade adicional que melhora a experiência do usuário, mas não é crítica para o funcionamento básico do CRUD.

**Independent Test**: Pode ser testado independentemente fazendo uma requisição POST para fazer upload de imagem de um produto existente, verificando que:
- A imagem é salva no sistema
- O produto é atualizado com referência à imagem
- A resposta inclui link para download da imagem
- Validações de formato e tamanho são aplicadas

**Acceptance Scenarios**:

1. **Given** que existe um produto com ID válido, **When** eu faço upload de uma imagem válida (JPEG, PNG) para esse produto, **Then** o sistema salva a imagem, atualiza o produto com referência à imagem, e retorna link para download
2. **Given** que envio uma imagem com formato inválido (ex: PDF), **When** o sistema valida o arquivo, **Then** retorna erro 400 informando formatos aceitos
3. **Given** que envio uma imagem com tamanho maior que o permitido, **When** o sistema valida o arquivo, **Then** retorna erro 400 informando o tamanho máximo permitido
4. **Given** que não existe produto com o ID fornecido, **When** eu tento fazer upload de imagem, **Then** o sistema retorna erro 404 (Not Found)

---

### User Story 6 - Download de Imagem de Produto (Priority: P6)

Como usuário da API, quero baixar a imagem de um produto para que eu possa visualizar a imagem associada ao produto.

**Why this priority**: Após fazer upload de imagem, a capacidade de baixá-la é essencial para completar o fluxo. Permite visualização das imagens dos produtos.

**Independent Test**: Pode ser testado independentemente fazendo uma requisição GET para baixar a imagem de um produto, verificando que:
- O sistema retorna a imagem quando existe
- O Content-Type correto é retornado (image/jpeg, image/png)
- O sistema retorna erro 404 quando produto não tem imagem ou não existe

**Acceptance Scenarios**:

1. **Given** que um produto tem imagem associada, **When** eu faço uma requisição GET para baixar a imagem do produto, **Then** o sistema retorna a imagem com Content-Type correto e status 200
2. **Given** que um produto não tem imagem associada, **When** eu faço uma requisição GET para baixar a imagem, **Then** o sistema retorna erro 404 (Not Found)
3. **Given** que não existe produto com o ID fornecido, **When** eu tento baixar a imagem, **Then** o sistema retorna erro 404 (Not Found)

---

### Edge Cases

- **API pública**: A API não requer autenticação ou autorização. Qualquer cliente pode realizar operações CRUD sem credenciais. Esta decisão simplifica o projeto de aprendizado focando em CRUD e DDD sem complexidade adicional de segurança.
- **Sem rate limiting**: A API não implementa limites de taxa ou throttling. Requisições são aceitas sem restrições, adequado para ambiente de aprendizado e desenvolvimento.
- **Nome duplicado**: O que acontece quando dois usuários tentam criar produtos com o mesmo nome simultaneamente? Sistema deve garantir unicidade através de constraint de banco de dados e retornar erro 409
- **Preço zero ou negativo**: Como o sistema lida com tentativas de criar ou atualizar produto com preço inválido? Sistema deve validar e retornar erro 400 antes de persistir, seguindo formato RFC 7807 Problem Details
- **Produto não encontrado**: Como o sistema responde quando busca/atualiza/desativa produto inexistente? Retorna erro 404 com formato RFC 7807 Problem Details contendo mensagem clara no campo "detail"
- **Campos obrigatórios ausentes**: O que acontece quando requisição não inclui campos obrigatórios? Sistema valida e retorna erro 400 no formato RFC 7807 Problem Details, listando campos faltantes no campo "detail" ou em extensão "validationErrors"
- **Violação de tamanho de campos**: Como o sistema lida com nome muito curto (< 3 caracteres), nome muito longo (> 100 caracteres), ou descrição muito longa (> 500 caracteres)? Sistema valida e retorna erro 400 no formato RFC 7807 Problem Details com detalhes específicos do campo e limite violado
- **Estoque negativo**: Como o sistema previne estoque negativo? Validação garante quantidadeEstoque >= 0
- **Atualização de produto inativo**: Produtos inativos podem ser atualizados normalmente via PUT/PATCH (qualquer campo pode ser modificado), exceto redução de estoque. A reativação é feita atualizando o campo `ativo` para `true` via PATCH ou PUT. Tentativas de reduzir estoque de produto inativo retornam erro 400
- **Atualizações simultâneas**: Como o sistema lida com dois clientes atualizando o mesmo produto simultaneamente? Sistema usa estratégia last-write-wins - a última atualização sobrescreve a anterior, sem detecção de conflitos ou versionamento
- **Paginação com página inexistente**: Ao solicitar página que excede o total de páginas disponíveis, o sistema retorna lista vazia (`[]`) com metadados de paginação corretos (totalElements=0, totalPages calculado) e status HTTP 200, seguindo padrões REST
- **Tamanho de página muito grande**: O sistema limita o tamanho máximo de página a 20 itens. Validação ocorre no controller (antes de chamar o service). Requisições com tamanho de página maior que 20 retornam erro 400 (Bad Request) no formato RFC 7807 Problem Details
- **Upload de imagem com formato inválido**: Sistema valida formato de arquivo (apenas JPEG e PNG são aceitos) através de Content-Type, extensão e magic bytes (assinatura do arquivo). Retorna erro 400 se formato inválido
- **Upload de imagem com tamanho excessivo**: Sistema valida tamanho máximo de 5MB e retorna erro 400 se exceder limite
- **Download de imagem inexistente**: Quando produto não tem imagem associada, sistema retorna erro 404
- **Substituição de imagem**: Novo upload de imagem substitui imagem anterior (arquivo antigo é removido do filesystem). Se remoção do arquivo anterior falhar (permissões, arquivo bloqueado), sistema continua com novo upload e registra aviso no log, mantendo arquivo anterior no filesystem
- **Filesystem sem espaço**: Quando filesystem está cheio ou sem espaço durante upload, sistema retorna erro 507 (Insufficient Storage) seguindo padrão HTTP
- **Produto desativado com imagem**: Quando produto é desativado (soft delete), imagem associada permanece no filesystem e campo caminhoImagem permanece no produto (histórico preservado para possível reativação)

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST allow creation of new products with required fields (nome, preco, quantidadeEstoque). Campo `ativo` é opcional (padrão: true) e campo `descricao` é opcional
- **FR-002**: System MUST validate that product name is unique across all products and has length between 3-100 characters. Violations MUST return error 400 with specific field details in RFC 7807 format
- **FR-003**: System MUST validate that product price is greater than zero
- **FR-004**: System MUST validate that product stock quantity is non-negative (>= 0)
- **FR-005**: System MUST allow listing all active products with pagination support (default page size: 20 items, maximum page size: 20 items), ordered alphabetically by name (A-Z) using locale pt-BR for proper Portuguese character sorting. No custom sorting parameters are supported - only default alphabetical ordering by name. Maximum page size validation MUST occur in the controller layer, returning error 400 (Bad Request) in RFC 7807 format if exceeded
- **FR-006**: System MUST allow searching for a specific product by its unique identifier (ID)
- **FR-007**: System MUST allow complete update of product information (PUT operation)
- **FR-008**: System MUST allow partial update of product information (PATCH operation)
- **FR-009**: System MUST allow deactivation of products without physical deletion (soft delete)
- **FR-010**: System MUST include HATEOAS links in all API responses for resource navigation
- **FR-011**: System MUST return appropriate HTTP status codes (201 for creation, 200 for success, 204 for deletion, 400 for validation errors, 404 for not found, 409 for conflicts, 500 for server errors, 507 for insufficient storage). Error responses MUST follow RFC 7807 Problem Details format with fields: type (URI), title (string), status (integer), detail (string), instance (URI). For 500 errors: detailed error information (including stack traces) in development environment, generic error message in production environment to protect sensitive information
- **FR-012**: System MUST filter inactive products from default listings (only show active products unless explicitly filtered)
- **FR-013**: System MUST automatically set creation and update timestamps for products
- **FR-014**: System MUST create products as active by default (campo `ativo` é opcional na requisição de criação; se omitido, valor padrão é `true`)
- **FR-015**: System MUST prevent stock quantity reduction for inactive products. This rule applies to both PUT and PATCH operations. Inactive products may have stock increased or kept equal, but stock reduction (new value < current value) is blocked and must return error 400
- **FR-016**: System MUST operate as a public API without authentication or authorization requirements (simplified for learning purposes)
- **FR-017**: System MUST handle concurrent updates using last-write-wins strategy (latest update overwrites previous changes, no versioning or locking required)
- **FR-018**: System MUST operate without rate limiting or request throttling (simplified for learning purposes, accepts unlimited requests)
- **FR-019**: System MUST allow uploading an image file for an existing product via POST endpoint
- **FR-020**: System MUST validate image file format (JPEG, PNG) through Content-Type, file extension, and magic bytes (file signature) and return error 400 if format is invalid
- **FR-021**: System MUST validate image file size (maximum 5MB) and return error 400 if size exceeds limit
- **FR-022**: System MUST allow downloading product image via GET endpoint returning image with appropriate Content-Type
- **FR-023**: System MUST return error 404 when product has no image associated
- **FR-024**: System MUST store image files in filesystem (local directory) with unique naming based on product ID. System MUST create images directory automatically if it does not exist (during application initialization or first upload)
- **FR-025**: System MUST update product entity with image path/reference when image is uploaded
- **FR-026**: System MUST allow replacing existing product image (new upload overwrites previous image)
- **FR-027**: System MUST return error 507 (Insufficient Storage) when filesystem is full or lacks sufficient space during image upload, following HTTP standard
- **FR-028**: System MUST attempt to remove previous image file during replacement. If removal fails (permissions, locked file), system MUST continue with new upload and log a warning, leaving previous file in filesystem
- **FR-029**: System MUST validate image file format using magic bytes (file signature) in addition to Content-Type and file extension to prevent file type spoofing
- **FR-030**: System MUST automatically create images directory if it does not exist during application initialization or first image upload attempt
- **FR-031**: System MUST preserve image file and caminhoImagem field when product is deactivated (soft delete), maintaining historical data for potential reactivation

### Non-Functional Requirements

- **NFR-001**: System MUST implement detailed logging for all API requests and responses, including: full request/response payloads, execution times (latency), and correlation IDs for request tracking. Correlation ID: Server generates UUID v4 automatically if X-Correlation-ID header is absent; client may provide correlation ID via X-Correlation-ID header. Logging levels: INFO for request/response metadata and execution times, DEBUG for full payloads. Logging format: JSON structured (one JSON object per line) to facilitate parsing and analysis. Logging should support debugging and operational monitoring.

### Key Entities *(include if feature involves data)*

- **Produto**: Representa um produto no catálogo com as seguintes características principais:
  - Identificador único (ID) gerado automaticamente como UUID v7 (ordenável por tempo)
  - Nome do produto (obrigatório, único, 3-100 caracteres)
  - Descrição opcional (máximo 500 caracteres)
  - Preço em reais (obrigatório, maior que zero, escala de 2 casas decimais, tipo BigDecimal para precisão decimal exata em valores monetários)
  - Quantidade disponível em estoque (obrigatório, não-negativo)
  - Status ativo/inativo (obrigatório, padrão: ativo)
  - Caminho da imagem (opcional, string com caminho do arquivo de imagem no filesystem)
  - Data e hora de criação (gerado automaticamente, formato ISO 8601 com timezone UTC nas respostas da API)
  - Data e hora da última atualização (atualizado automaticamente, formato ISO 8601 com timezone UTC nas respostas da API)
  - Regras de negócio: nome deve ser único, preço deve ser positivo, produtos inativos não podem ter estoque reduzido (aplicável a PUT e PATCH - aumento ou manutenção do valor são permitidos, apenas redução é bloqueada)

## Success Criteria *(mandatory)*

### Measurable Outcomes

**Validation Context**: All performance criteria (SC-001 through SC-006) are validated in local development environment without additional load, using isolated requests.

- **SC-001**: Users can create a new product successfully in under 2 seconds from request submission to receiving confirmation response (validated in local environment, isolated requests)
- **SC-002**: Users can retrieve a list of products with pagination in under 1 second for pages with up to 20 products (validated in local environment, isolated requests)
- **SC-003**: Users can search for a specific product by ID and receive response in under 500 milliseconds (validated in local environment, isolated requests)
- **SC-004**: Users can update product information (complete or partial) and receive confirmation in under 1.5 seconds (validated in local environment, isolated requests)
- **SC-005**: Users can deactivate a product and receive confirmation in under 500 milliseconds (validated in local environment, isolated requests)
- **SC-006**: System handles validation errors and returns appropriate error messages within 500 milliseconds (validated in local environment, isolated requests)
- **SC-007**: System maintains data integrity by preventing duplicate product names and invalid data (price <= 0, stock < 0)
- **SC-008**: System provides discoverable API navigation through HATEOAS links in all responses, enabling clients to navigate resources without hardcoding URLs
- **SC-009**: 95% of API operations complete successfully without errors (excluding expected validation errors from user input). Validation: Measured over a test suite of 100 sequential API requests in local development environment, covering all CRUD operations (POST, GET, PUT, PATCH, DELETE) with valid and invalid inputs. Success rate calculated as (successful operations / total operations) * 100, excluding expected validation errors (400 status codes from invalid user input)
- **SC-010**: System supports pagination allowing users to navigate through product catalogs of any size efficiently
- **SC-011**: Users can upload product image successfully in under 1 second (validated in local environment, isolated requests)
- **SC-012**: Users can download product image and receive response in under 500 milliseconds (validated in local environment, isolated requests)
