# Implementation Plan: Relatório de Produtos em CSV e PDF

**Branch**: `002-relatorio-produtos-csv` | **Date**: 2026-01-27 | **Spec**: `/specs/002-relatorio-produtos-csv/spec.md`
**Input**: Feature specification from `/specs/002-relatorio-produtos-csv/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/commands/plan.md` for the execution workflow.

## Summary

Implementar endpoints REST para solicitar geração de relatórios de produtos em formato CSV ou PDF e fazer download dos relatórios gerados. A geração será assíncrona usando Spring `@Async` para evitar bloqueio de requisições. Relatórios serão armazenados em arquivos CSV ou PDF no sistema de arquivos e terão expiração de 24 horas. O sistema suporta filtros por status (ativo/inativo) e gera relatórios para até 10.000 produtos em até 30 segundos. O formato é especificado via query parameter `formato` (case-insensitive, padrão CSV).

## Technical Context

<!--
  ACTION REQUIRED: Replace the content in this section with the technical details
  for the project. The structure here is presented in advisory capacity to guide
  the iteration process.
-->

**Language/Version**: Java 21 (LTS)  
**Primary Dependencies**: Spring Boot 3.2.0, Spring Data JPA, Spring HATEOAS, SpringDoc OpenAPI 2.3.0, Apache Commons CSV 1.10.0, iText 7 ou Apache PDFBox (para geração de PDF)  
**Storage**: H2 Database (desenvolvimento/testes) para persistência de metadados de relatórios; Sistema de arquivos local para armazenamento de arquivos CSV e PDF gerados  
**Testing**: JUnit 5, Mockito, Spring Boot Test, Spring Test  
**Target Platform**: JVM (Java Virtual Machine), servidor Linux/Windows/Mac  
**Project Type**: Web API (Spring Boot REST API)  
**Performance Goals**: 
- Geração de relatórios para até 10.000 produtos em até 30 segundos (NFR-001)
- Suporte a requisições concorrentes sem degradação (p95 < 2x latência em carga única) (NFR-002)
- Resposta de solicitação de relatório em < 1 segundo (SC-001)
- Download de relatório pronto em < 2 segundos (SC-002)
**Constraints**: 
- Timeout máximo de 60 segundos para geração de relatórios (FR-017)
- Expiração de relatórios após 24 horas (FR-015)
- Logs estruturados em formato JSONL/NDJSON (NFR-003)
- Formato CSV RFC 4180 com encoding UTF-8
- Formato PDF com tabela formatada (mesma estrutura de dados do CSV)
- Campos de data em formato ISO 8601 UTC
**Scale/Scope**: 
- Até 10.000 produtos por relatório (NFR-001)
- Suporte a múltiplas requisições concorrentes (NFR-002)
- 95% success rate em operações de relatórios (SC-007)

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

### I. Test-First (TDD) ✓
- **Status**: CONFORMANT
- **Evidence**: Implementação seguirá TDD com testes unitários e de integração antes da implementação
- **Note**: Testes serão escritos para endpoints, serviços e componentes críticos

### II. API RESTful Nível 3 ✓
- **Status**: CONFORMANT
- **Evidence**: Endpoints seguirão padrões REST com verbos HTTP apropriados, códigos de status corretos, e HATEOAS links nas respostas (FR-011)
- **Note**: Links HATEOAS incluirão navegação para status e download de relatórios

### III. Domain Driven Design (DDD) ✓
- **Status**: CONFORMANT
- **Evidence**: Estrutura de pacotes já segue DDD com domain, application, infrastructure layers. Entidade `Relatorio` será modelada no domínio
- **Note**: `Relatorio` será agregado no domínio com enum `StatusRelatorio` e regras de negócio

### IV. SOLID ✓
- **Status**: CONFORMANT
- **Evidence**: Arquitetura em camadas separa responsabilidades (Controllers, Application Services, Domain Services, Repositories)
- **Note**: Cada componente terá responsabilidade única e dependerá de abstrações

### V. Arquitetura em Camadas ✓
- **Status**: CONFORMANT
- **Evidence**: Estrutura existente segue camadas: `infrastructure.web.controller`, `application.service`, `domain.relatorio`, `infrastructure.persistence`
- **Note**: Controllers delegam para Application Services, que coordenam casos de uso

### VI. Documentação ✓
- **Status**: CONFORMANT
- **Evidence**: API será documentada com SpringDoc OpenAPI (Swagger). Código terá JavaDoc
- **Note**: Endpoints terão anotações `@Operation` e `@ApiResponses` para documentação

### VII. Simplicidade (YAGNI) ✓
- **Status**: CONFORMANT
- **Evidence**: Implementação focada apenas no necessário: solicitar relatório, verificar status, baixar relatório (CSV ou PDF)
- **Note**: Sem rate limiting ou autenticação (conforme assumptions do spec)

**Overall Status**: ✅ **PASS** - Todas as verificações de conformidade passaram. Prosseguir para Phase 0.

## Project Structure

### Documentation (this feature)

```text
specs/002-relatorio-produtos-csv/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/           # Phase 1 output (/speckit.plan command)
│   └── relatorio.yaml   # OpenAPI specification for report endpoints
├── checklists/          # Quality checklists
│   └── requirements.md  # Requirements checklist
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)

```text
src/
├── main/
│   ├── java/com/example/produtos/
│   │   ├── domain/
│   │   │   └── relatorio/
│   │   │       ├── model/
│   │   │       │   ├── Relatorio.java          # Domain entity
│   │   │       │   └── StatusRelatorio.java    # Enum for report status
│   │   │       └── repository/
│   │   │           └── RelatorioRepository.java # Domain repository interface
│   │   ├── application/
│   │   │   ├── dto/
│   │   │   │   ├── RelatorioRequest.java       # Request DTO
│   │   │   │   └── RelatorioResponse.java      # Response DTO
│   │   │   └── service/
│   │   │       ├── RelatorioApplicationService.java    # Application service
│   │   │       └── RelatorioLimpezaService.java        # Scheduled cleanup service
│   │   ├── infrastructure/
│   │   │   ├── persistence/
│   │   │   │   ├── RelatorioJpaRepository.java        # JPA repository
│   │   │   │   └── RelatorioRepositoryImpl.java       # Repository implementation
│   │   │   ├── web/
│   │   │   │   └── controller/
│   │   │   │       └── RelatorioController.java        # REST controller
│   │   │   └── config/
│   │   │       └── AsyncConfig.java                    # Async executor configuration
│   │   └── shared/
│   │       ├── exception/
│   │       │   └── RelatorioNotFoundException.java     # Domain exception
│   │       └── util/
│   │           ├── CsvGenerator.java                   # CSV generation utility
│   │           └── PdfGenerator.java                   # PDF generation utility
│   │   └── resources/
│   │       └── application.yml                         # Configuration
│   └── test/
│       └── java/com/example/produtos/
│           ├── application/service/
│           │   └── RelatorioApplicationServiceTest.java
│           ├── infrastructure/web/controller/
│           │   └── RelatorioControllerTest.java
│           └── infrastructure/persistence/
│               └── RelatorioRepositoryTest.java

reports/                                                  # CSV/PDF files storage (created at runtime)
└── relatorio-produtos-{id}.{csv|pdf}                    # Generated report files
```

**Structure Decision**: Single project (Spring Boot web API) following DDD layered architecture. Domain layer contains `Relatorio` aggregate with status enum. Application layer coordinates use cases via `RelatorioApplicationService`. Infrastructure layer provides REST controller, JPA persistence, and file system storage. CSV and PDF files are stored in `reports/` directory at repository root.

## Phase Status

### Phase 0: Research ✓ COMPLETE
- **Status**: ✅ Complete
- **Output**: `research.md` - Todas as decisões técnicas documentadas, incluindo suporte a PDF
- **Key Decisions**: 
  - Processamento assíncrono com Spring `@Async`
  - Armazenamento de CSV/PDF em filesystem local
  - Entidade `Relatorio` com enum de status e campo de formato
  - Apache Commons CSV para geração RFC 4180
  - Biblioteca de PDF (iText 7 ou Apache PDFBox) para geração de PDF
  - Expiração de 24 horas com limpeza agendada
  - Formato especificado via query parameter `formato` (case-insensitive, padrão CSV)

### Phase 1: Design & Contracts ✓ COMPLETE
- **Status**: ✅ Complete
- **Outputs**: 
  - `data-model.md` - Modelo de dados da entidade Relatorio (atualizado com campo formato)
  - `contracts/relatorio.yaml` - Especificação OpenAPI dos endpoints (atualizado com suporte a PDF)
  - `quickstart.md` - Cenários de integração e exemplos de uso
- **Agent Context**: ✅ Updated - Contexto do agente atualizado com tecnologias do plano

### Phase 2: Task Breakdown
- **Status**: ⏳ Pending (executado via `/speckit.tasks`)
- **Note**: Tasks serão gerados pelo comando `/speckit.tasks` após este plano estar completo

## Constitution Check - Post Phase 1 Re-evaluation

*Re-checked after Phase 1 design completion*

### I. Test-First (TDD) ✓
- **Status**: CONFORMANT
- **Evidence**: Testes unitários e de integração serão escritos antes da implementação conforme TDD
- **Note**: Estrutura de testes definida em `src/test/java/com/example/produtos/`

### II. API RESTful Nível 3 ✓
- **Status**: CONFORMANT
- **Evidence**: Endpoints definidos em `contracts/relatorio.yaml` seguem padrões REST com HATEOAS links
- **Note**: Controller `RelatorioController` implementará links HATEOAS nas respostas

### III. Domain Driven Design (DDD) ✓
- **Status**: CONFORMANT
- **Evidence**: Entidade `Relatorio` modelada no domínio (`domain.relatorio.model`), Application Service coordena casos de uso
- **Note**: Separação clara entre domain, application e infrastructure layers

### IV. SOLID ✓
- **Status**: CONFORMANT
- **Evidence**: Cada componente tem responsabilidade única (Controller, Application Service, Repository, Domain Entity)
- **Note**: Dependências invertidas através de interfaces (Repository pattern)

### V. Arquitetura em Camadas ✓
- **Status**: CONFORMANT
- **Evidence**: Estrutura segue camadas DDD: domain, application, infrastructure
- **Note**: Controllers delegam para Application Services, que coordenam casos de uso

### VI. Documentação ✓
- **Status**: CONFORMANT
- **Evidence**: OpenAPI spec em `contracts/relatorio.yaml`, código terá JavaDoc
- **Note**: Endpoints documentados com SpringDoc OpenAPI annotations

### VII. Simplicidade (YAGNI) ✓
- **Status**: CONFORMANT
- **Evidence**: Implementação focada apenas no necessário: solicitar, verificar status, baixar relatório (CSV ou PDF)
- **Note**: Sem complexidade desnecessária (sem filas, sem autenticação, sem rate limiting)

**Overall Status**: ✅ **PASS** - Todas as verificações de conformidade mantidas após Phase 1 design.

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

Nenhuma violação identificada. Implementação segue princípios da constituição sem necessidade de justificativas.
