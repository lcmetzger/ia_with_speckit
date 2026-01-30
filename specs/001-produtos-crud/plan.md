# Implementation Plan: Upload/Download de Imagens de Produtos

**Branch**: `001-produtos-crud` | **Date**: 2026-01-27 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/001-produtos-crud/spec.md` (atualizada com upload/download de imagens)

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/commands/plan.md` for the execution workflow.

## Summary

Adicionar funcionalidade de upload e download de imagens para produtos existentes. Produtos poderão ter uma imagem associada (JPEG ou PNG, máximo 5MB) armazenada no filesystem local. Endpoints REST permitirão upload (POST) e download (GET) de imagens, com validações de formato e tamanho. A entidade Produto será estendida com campo opcional para armazenar caminho da imagem.

**Technical Approach**: Estender entidade Produto com campo `caminhoImagem`, criar endpoints POST `/api/produtos/{id}/imagem` para upload e GET `/api/produtos/{id}/imagem` para download. Imagens serão armazenadas em diretório configurável (`images/` por padrão) no filesystem local com nome baseado no ID do produto.

## Technical Context

**Language/Version**: Java 21 (LTS)  
**Primary Dependencies**: Spring Boot 3.2.0, Spring Data JPA, Spring HATEOAS, Spring Web, Jakarta Validation, SpringDoc OpenAPI, MultipartFile (Spring)  
**Storage**: H2 Database (file-based) para persistência de produtos; Sistema de arquivos local para armazenamento de imagens  
**Testing**: JUnit 5, Mockito, Spring Boot Test, AssertJ  
**Target Platform**: JVM (Spring Boot web application)  
**Project Type**: Web application (backend REST API)  
**Performance Goals**: Upload de imagem em menos de 1 segundo (SC-011); Download de imagem em menos de 500ms (SC-012)  
**Constraints**: Formatos aceitos: JPEG, PNG (com validação de magic bytes); Tamanho máximo: 5MB; Armazenamento local no filesystem; Criação automática de diretório; Preservação de imagem em soft delete  
**Scale/Scope**: Um produto pode ter uma imagem associada; Substituição de imagem remove arquivo anterior

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

### I. Test-First (TDD) ✅
- **Status**: PASS
- **Compliance**: Testes serão escritos antes da implementação seguindo ciclo Red-Green-Refactor
- **Coverage**: Testes unitários para serviços e utilitários de imagem; Testes de integração para endpoints de upload/download

### II. API RESTful Nível 3 ✅
- **Status**: PASS
- **Compliance**: Endpoints seguem convenções REST; POST para upload, GET para download; Códigos de status apropriados (200, 201, 400, 404); HATEOAS links incluídos nas respostas
- **Evidence**: Endpoints `/api/produtos/{id}/imagem` seguem padrão REST

### III. Domain Driven Design (DDD) ✅
- **Status**: PASS
- **Compliance**: Estende entidade Produto existente; Application Service coordena casos de uso; Repository para abstração de persistência; Domain model independente de frameworks
- **Structure**: Campo `caminhoImagem` adicionado à entidade `Produto` existente

### IV. SOLID ✅
- **Status**: PASS
- **Compliance**: Single Responsibility - cada camada com responsabilidade clara; Dependency Inversion - dependências de abstrações; Open/Closed - extensão sem modificar código existente
- **Evidence**: Estende funcionalidade existente sem quebrar código atual

### V. Arquitetura em Camadas ✅
- **Status**: PASS
- **Compliance**: Controllers (REST), Application Services (casos de uso), Domain Models (entidades), Repositories (persistência); Separação clara de responsabilidades
- **Structure**: Segue estrutura existente do projeto (`infrastructure.web.controller`, `application.service`, `domain.produto.model`)

### VI. Documentação ✅
- **Status**: PASS
- **Compliance**: JavaDoc em classes públicas; OpenAPI/Swagger para documentação da API; Documentação de decisões técnicas em research.md
- **Evidence**: Contratos OpenAPI serão gerados; JavaDoc será adicionado em todas as classes públicas

### VII. Simplicidade (YAGNI) ✅
- **Status**: PASS
- **Compliance**: Implementação focada apenas no necessário; Armazenamento em filesystem local (sem complexidade de S3/cloud); Uma imagem por produto (sem múltiplas imagens)
- **Justification**: Solução simples atende todos os requisitos sem over-engineering

**Overall Status**: ✅ ALL GATES PASSED

## Project Structure

### Documentation (this feature)

```text
specs/001-produtos-crud/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command) - ATUALIZAR
├── data-model.md        # Phase 1 output (/speckit.plan command) - ATUALIZAR
├── quickstart.md        # Phase 1 output (/speckit.plan command) - ATUALIZAR
├── contracts/           # Phase 1 output (/speckit.plan command) - ATUALIZAR
│   └── imagens.yaml     # Novo contrato OpenAPI para upload/download
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)

```text
src/
├── main/
│   ├── java/
│   │   └── com/example/produtos/
│   │       ├── domain/
│   │       │   └── produto/
│   │       │       └── model/
│   │       │           └── Produto.java          # ATUALIZAR: adicionar campo caminhoImagem
│   │       ├── application/
│   │       │   └── service/
│   │       │       └── ProdutoApplicationService.java  # ATUALIZAR: métodos upload/download
│   │       ├── infrastructure/
│   │       │   └── web/
│   │       │       └── controller/
│   │       │           └── ProdutoController.java # ATUALIZAR: endpoints upload/download
│   │       └── shared/
│   │           └── util/
│   │               └── ImageValidator.java       # NOVO: validação de imagens
│   └── resources/
│       └── application.yml                       # ATUALIZAR: configuração diretório imagens
│
└── test/
    └── java/
        └── com/example/produtos/
            ├── application/
            │   └── service/
            │       └── ProdutoApplicationServiceImagemTest.java  # NOVO
            ├── integration/
            │   └── ProdutoImagemIntegrationTest.java  # NOVO
            └── shared/
                └── util/
                    └── ImageValidatorTest.java    # NOVO
```

**Structure Decision**: Estende estrutura existente do projeto. Nova funcionalidade adicionada seguindo mesmo padrão DDD. Armazenamento de imagens em diretório configurável (`images/` por padrão) no sistema de arquivos local.

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| N/A | Nenhuma violação dos princípios constitucionais | - |

## Phase Execution Status

### Phase 0: Outline & Research ✅ COMPLETE

**Status**: Concluída em 2026-01-27

**Artefatos Gerados**:
- `research.md`: Decisões técnicas documentadas, incluindo:
  - Estrutura dos endpoints REST (POST upload, GET download)
  - Armazenamento de imagens no filesystem local
  - Formato e validação (JPEG, PNG, máximo 5MB) com validação de magic bytes
  - Nomeação de arquivos baseada em ID do produto
  - Substituição de imagem (remove arquivo anterior com fallback gracioso)
  - Campo `caminhoImagem` na entidade Produto
  - Content-Type para download
  - Tratamento de erros (incluindo erro 507 para storage)
  - Criação automática de diretório de imagens
  - Preservação de imagem em soft delete

**Clarificações Resolvidas**:
- Todos os pontos de clarificação foram resolvidos através das decisões técnicas
- Não há dependências externas ou integrações desconhecidas
- Implementação utiliza apenas tecnologias já presentes no projeto (Spring Boot MultipartFile)

### Phase 1: Design & Contracts ✅ COMPLETE

**Status**: Concluída em 2026-01-27

**Artefatos Gerados**:
- `data-model.md`: Modelo de dados atualizado, incluindo:
  - Entidade Produto estendida com campo `caminhoImagem`
  - Regras de negócio para upload/download
  - Validações de formato e tamanho (incluindo magic bytes)
  - Comportamento de substituição de imagem com fallback
  - Preservação de imagem em soft delete
  - Migração de banco de dados necessária
  
- `contracts/imagens.yaml`: Contrato OpenAPI 3.0.3 completo com:
  - Endpoint POST `/api/produtos/{id}/imagem` (upload)
  - Endpoint GET `/api/produtos/{id}/imagem` (download)
  - Schemas de request/response
  - Exemplos de uso
  - Respostas de erro (RFC 7807)
  
- `quickstart.md`: Guia rápido atualizado com:
  - Exemplos de upload/download de imagens
  - Comportamento esperado
  - Validações e tratamento de erros
  - Navegação HATEOAS

**Agent Context Updated**:
- Arquivo `.cursor/rules/specify-rules.mdc` atualizado com informações do projeto
- Tecnologias: Java 21 (LTS), Spring Boot 3.2.0, Spring Data JPA, Spring HATEOAS, MultipartFile

### Constitution Check - Post Design ✅ PASSED

**Re-avaliação após Phase 1**:

Todos os princípios constitucionais continuam sendo respeitados após o design:

- **I. Test-First (TDD)**: ✅ Testes serão escritos antes da implementação
- **II. API RESTful Nível 3**: ✅ Endpoints seguem padrão REST com HATEOAS
- **III. Domain Driven Design (DDD)**: ✅ Estende entidade Produto existente, Application Service coordena casos de uso
- **IV. SOLID**: ✅ Arquitetura em camadas respeita princípios SOLID
- **V. Arquitetura em Camadas**: ✅ Controller → Application Service → Repository
- **VI. Documentação**: ✅ OpenAPI/Swagger documentado, JavaDoc será adicionado
- **VII. Simplicidade (YAGNI)**: ✅ Implementação simples, armazenamento local, sem over-engineering

**GATE RESULT**: ✅ PASSED - Design completo e conforme constituição

## Artefatos Gerados

### Documentação de Planejamento
- ✅ `plan.md` (este arquivo)
- ✅ `research.md` (Phase 0) - atualizado com decisões sobre imagens
- ✅ `data-model.md` (Phase 1) - atualizado com campo caminhoImagem
- ✅ `quickstart.md` (Phase 1) - atualizado com exemplos de upload/download

### Contratos de API
- ✅ `contracts/imagens.yaml` (OpenAPI 3.0.3) - novo contrato para upload/download

### Contexto do Agente
- ✅ `.cursor/rules/specify-rules.mdc` (atualizado)

## Próximos Passos

**Phase 2**: Criação de Tasks (executado via `/speckit.tasks`)
- O comando `/speckit.tasks` irá gerar `tasks.md` com breakdown detalhado das tarefas de implementação

**Implementação**:
- Seguir TDD: escrever testes primeiro
- Adicionar campo `caminhoImagem` à entidade `Produto`
- Criar `ImageValidator` utility para validações
- Atualizar `ProdutoApplicationService` com métodos upload/download
- Adicionar endpoints no `ProdutoController`
- Atualizar `ProdutoResponse` para incluir link de imagem quando disponível
- Executar testes e validar conformidade

## Referências

- **Spec**: `/specs/001-produtos-crud/spec.md` (atualizada com User Stories 5 e 6)
- **Constitution**: `/.specify/memory/constitution.md`
- **Branch**: `001-produtos-crud`
