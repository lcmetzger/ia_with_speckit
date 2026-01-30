# Research: Upload/Download de Imagens de Produtos

**Feature**: Adicionar upload e download de imagens para produtos  
**Date**: 2026-01-27  
**Status**: Complete

## Decisões Técnicas

### 1. Estrutura dos Endpoints REST

**Decision**: Implementar dois endpoints:
- `POST /api/produtos/{id}/imagem` - Upload de imagem para produto
- `GET /api/produtos/{id}/imagem` - Download de imagem do produto

**Rationale**: 
- Segue padrão REST para recursos aninhados (imagem é recurso subordinado ao produto)
- POST é apropriado para upload de arquivo
- GET é apropriado para download de arquivo
- Mantém consistência com endpoints existentes (`/api/produtos/{id}`)
- Path `/imagem` é descritivo e segue convenções RESTful

**Alternatives Considered**:
- `POST /api/produtos/{id}/upload-imagem` - Rejeitado: verbo na URL não segue REST
- `PUT /api/produtos/{id}/imagem` - Considerado equivalente, mas POST é mais comum para uploads
- `GET /api/produtos/{id}/download-imagem` - Rejeitado: GET não deve ter verbo na URL
- Endpoint separado `/api/imagens/{produtoId}` - Rejeitado: quebra relacionamento REST entre produto e imagem

### 2. Armazenamento de Imagens

**Decision**: Armazenar imagens no sistema de arquivos local (diretório `images/`). Sistema deve criar diretório automaticamente se não existir durante inicialização da aplicação ou primeiro upload.

**Rationale**:
- Simples e direto para MVP
- Não requer configuração adicional de infraestrutura
- Adequado para volumes pequenos/médios
- Metadados (caminho) no banco de dados, arquivo no filesystem
- Fácil de implementar e testar
- Criação automática melhora experiência de uso e reduz erros de configuração
- YAGNI: não requer armazenamento em nuvem (S3, Azure Blob) para aprendizado

**Alternatives Considered**:
- Armazenar imagem como BLOB no banco de dados - Rejeitado: ineficiente para arquivos grandes, aumenta tamanho do banco
- Armazenamento em nuvem (S3, Azure Blob) - Rejeitado: complexidade desnecessária para MVP, requer configuração adicional
- Armazenamento em memória - Rejeitado: não persiste entre reinicializações
- Requerer criação manual do diretório - Rejeitado: aumenta chance de erro de configuração, pior experiência de uso

### 3. Formato e Validação de Imagens

**Decision**: Aceitar apenas formatos JPEG e PNG, com tamanho máximo de 5MB

**Rationale**:
- JPEG e PNG são formatos amplamente suportados e adequados para imagens de produtos
- Tamanho máximo de 5MB é razoável para imagens de produtos (permite boa qualidade sem excesso)
- Validação de formato usando Content-Type e extensão de arquivo
- Validação de tamanho usando MultipartFile.getSize()
- Retorna erro 400 com detalhes específicos se validação falhar

**Alternatives Considered**:
- Aceitar mais formatos (GIF, WebP, etc.) - Rejeitado: YAGNI - JPEG e PNG são suficientes
- Tamanho máximo maior (10MB+) - Rejeitado: pode causar problemas de performance e armazenamento
- Tamanho máximo menor (< 1MB) - Rejeitado: pode limitar qualidade de imagens de produtos
- Validação apenas por extensão - Rejeitado: inseguro, Content-Type também deve ser validado

### 4. Nomeação de Arquivos

**Decision**: Nomear arquivo como `{produtoId}.{extensao}` (ex: `550e8400-e29b-41d4-a716-446655440000.jpg`)

**Rationale**:
- ID do produto garante unicidade
- Extensão preservada do arquivo original
- Formato simples facilita identificação
- Evita conflitos de nomeação
- Fácil de associar arquivo ao produto

**Alternatives Considered**:
- Nome aleatório com UUID - Rejeitado: dificulta associação visual entre arquivo e produto
- Nome baseado em timestamp - Rejeitado: menos direto que usar ID do produto
- Nome fixo `imagem.jpg` - Rejeitado: sobrescreveria arquivos de diferentes produtos

### 5. Substituição de Imagem

**Decision**: Novo upload substitui imagem anterior (arquivo antigo é removido do filesystem). Se remoção do arquivo anterior falhar (permissões, arquivo bloqueado), sistema continua com novo upload e registra aviso no log, mantendo arquivo anterior no filesystem.

**Rationale**:
- Evita acúmulo de arquivos antigos
- Mantém apenas uma imagem por produto (requisito)
- Libera espaço em disco automaticamente
- Comportamento esperado pelo usuário (substituir imagem)
- Fallback gracioso: se remoção falhar, não bloqueia operação de upload

**Alternatives Considered**:
- Manter histórico de imagens - Rejeitado: complexidade desnecessária, não requisitado
- Versionamento de imagens - Rejeitado: over-engineering para MVP
- Manter arquivo antigo com nome diferente - Rejeitado: acumula arquivos desnecessariamente
- Falhar upload se remoção anterior falhar - Rejeitado: muito restritivo, pode bloquear operação válida

### 6. Campo na Entidade Produto

**Decision**: Adicionar campo opcional `caminhoImagem` (String) na entidade Produto

**Rationale**:
- Campo opcional permite produtos sem imagem (backward compatible)
- String armazena caminho relativo ou absoluto do arquivo
- Simples e direto
- Não requer tabela separada (relacionamento 1:1 com produto)

**Alternatives Considered**:
- Tabela separada para imagens - Rejeitado: complexidade desnecessária para relacionamento 1:1
- Campo BLOB na entidade - Rejeitado: ineficiente para arquivos grandes
- Campo URL externa - Rejeitado: não atende requisito de armazenamento local

### 7. Content-Type para Download

**Decision**: Retornar Content-Type apropriado baseado na extensão do arquivo (image/jpeg ou image/png)

**Rationale**:
- Permite que navegadores exibam imagem corretamente
- Padrão HTTP para downloads de arquivos
- Melhora experiência do usuário
- Facilita integração com frontend

**Alternatives Considered**:
- Sempre retornar application/octet-stream - Rejeitado: navegador não exibe imagem corretamente
- Content-Type genérico image/* - Rejeitado: menos específico, pode causar problemas em alguns clientes

### 8. Tratamento de Erros

**Decision**: 
- Produto não encontrado: 404 (Not Found)
- Formato inválido: 400 (Bad Request) com detalhes
- Tamanho excessivo: 400 (Bad Request) com detalhes
- Produto sem imagem: 404 (Not Found) no download
- Filesystem sem espaço: 507 (Insufficient Storage) seguindo padrão HTTP
- Erros de I/O gerais: 500 (Internal Server Error)

**Rationale**:
- Consistente com tratamento de erros existente (RFC 7807)
- Mensagens claras ajudam usuário a corrigir problemas
- Códigos HTTP apropriados facilitam tratamento no cliente
- Erro 507 é padrão HTTP específico para falta de espaço em storage

**Alternatives Considered**:
- Retornar erro 500 para filesystem cheio - Rejeitado: 507 é mais específico e segue padrão HTTP
- Retornar erro 400 para filesystem cheio - Rejeitado: não é erro de validação do cliente

### 9. Validação de Arquivo

**Decision**: Validar formato usando:
- Content-Type do MultipartFile
- Extensão do nome do arquivo
- Magic bytes (assinatura do arquivo) para garantir segurança adicional
- Tamanho do arquivo

**Rationale**:
- Validação em múltiplas camadas aumenta segurança
- Content-Type pode ser manipulado, então extensão também é verificada
- Magic bytes garantem que arquivo é realmente do tipo declarado (previne file type spoofing)
- Tamanho validado antes de salvar no filesystem
- Validação no controller antes de processar

**Alternatives Considered**:
- Validação apenas por extensão - Rejeitado: inseguro
- Validação apenas por Content-Type - Rejeitado: pode ser manipulado
- Validação sem magic bytes - Rejeitado: permite file type spoofing, risco de segurança

### 10. HATEOAS Links

**Decision**: Incluir link para download de imagem nas respostas de produto quando imagem existe

**Rationale**:
- Mantém consistência com outros endpoints (HATEOAS)
- Permite descoberta de recurso de imagem
- Facilita navegação da API
- Link apenas presente quando imagem existe

**Alternatives Considered**:
- Sempre incluir link mesmo sem imagem - Rejeitado: link quebrado se imagem não existe
- Sem incluir link - Rejeitado: quebra padrão HATEOAS do projeto

### 11. Preservação de Imagem em Soft Delete

**Decision**: Quando produto é desativado (soft delete), imagem associada permanece no filesystem e campo caminhoImagem permanece no produto.

**Rationale**:
- Mantém histórico completo do produto
- Permite reativação sem perda de dados
- Consistente com estratégia de soft delete (dados preservados)
- Imagem pode ser útil para auditoria e histórico

**Alternatives Considered**:
- Remover arquivo de imagem e limpar campo - Rejeitado: perde histórico, inconsistente com soft delete
- Manter campo mas remover arquivo - Rejeitado: campo aponta para arquivo inexistente, inconsistente

## Dependências e Integrações

### Dependências Existentes (Reutilizadas)
- Spring Boot 3.2.0
- Spring Data JPA (para persistência)
- Spring HATEOAS (para links nas respostas)
- Jakarta Validation (para validação)
- SpringDoc OpenAPI (para documentação)
- Spring Web (MultipartFile para upload)

### Novas Dependências Necessárias
- Nenhuma - Spring Boot já inclui suporte para MultipartFile

### Integrações
- Sistema de arquivos local (armazenamento de imagens)
- Content-Type detection (usando extensão de arquivo)
- Magic bytes validation (validação de assinatura de arquivo)

## Padrões e Boas Práticas

### Padrões Aplicados
1. **RESTful API**: Endpoints seguem convenções REST
2. **DDD**: Estende entidade Produto existente, Application Service coordena casos de uso
3. **SOLID**: Separação de responsabilidades (Service, Controller, Validator)
4. **TDD**: Testes escritos antes da implementação
5. **File Upload**: MultipartFile do Spring para receber arquivos
6. **File Storage**: Filesystem local com validações

### Boas Práticas
- Validação de formato e tamanho antes de salvar (incluindo magic bytes)
- Substituição de imagem remove arquivo antigo (com fallback gracioso se falhar)
- Criação automática de diretório se não existir
- Content-Type correto para download
- HATEOAS para descoberta de API
- Logging para auditoria de uploads/downloads
- Tratamento de erros consistente (RFC 7807, incluindo erro 507 para storage)
- Preservação de imagem em soft delete (histórico mantido)

## Resolução de NEEDS CLARIFICATION

Todos os pontos foram resolvidos através das decisões acima. Não há dependências externas desconhecidas ou integrações complexas. A implementação utiliza tecnologias já presentes no projeto (Spring Boot) sem adição de bibliotecas externas.
