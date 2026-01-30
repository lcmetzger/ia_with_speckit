# Tasks: Relatório de Produtos em CSV e PDF

**Input**: Design documents from `/specs/002-relatorio-produtos-csv/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, contracts/ ✅

**Tests**: TDD is REQUIRED per Constitution (Test-First principle). All tests MUST be written before implementation.

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `- [ ] [TaskID] [P?] [Story?] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., [US1], [US2])
- Include exact file paths in descriptions

## Path Conventions

- **Project Structure**: `src/main/java/com/example/produtos/` (domain, application, infrastructure)
- **Test Structure**: `src/test/java/com/example/produtos/`
- Paths follow Spring Boot DDD architecture from plan.md

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Project initialization and dependency management

- [X] T001 Add Apache Commons CSV dependency (version 1.10.0) to pom.xml
- [X] T002 Add PDF library dependency (iText 7 ou Apache PDFBox) to pom.xml
- [X] T003 [P] Create reports directory structure configuration in src/main/resources/application.yml
- [X] T004 [P] Enable Spring @Async support in src/main/java/com/example/produtos/infrastructure/config/AsyncConfig.java

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core infrastructure that MUST be complete before ANY user story can be implemented

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T005 Create FormatoRelatorio enum in src/main/java/com/example/produtos/domain/relatorio/model/FormatoRelatorio.java
- [X] T006 Create StatusRelatorio enum in src/main/java/com/example/produtos/domain/relatorio/model/StatusRelatorio.java
- [X] T007 [P] Create Relatorio entity in src/main/java/com/example/produtos/domain/relatorio/model/Relatorio.java
- [X] T008 [P] Create RelatorioRepository interface in src/main/java/com/example/produtos/domain/relatorio/repository/RelatorioRepository.java
- [X] T009 Create RelatorioJpaRepository interface in src/main/java/com/example/produtos/infrastructure/persistence/RelatorioJpaRepository.java
- [X] T010 Create RelatorioRepositoryImpl in src/main/java/com/example/produtos/infrastructure/persistence/RelatorioRepositoryImpl.java
- [X] T011 [P] Create RelatorioNotFoundException exception in src/main/java/com/example/produtos/shared/exception/RelatorioNotFoundException.java
- [X] T012 [P] Create CsvGenerator utility in src/main/java/com/example/produtos/shared/util/CsvGenerator.java
- [X] T013 [P] Create PdfGenerator utility in src/main/java/com/example/produtos/shared/util/PdfGenerator.java

**Checkpoint**: Foundation ready - user story implementation can now begin

---

## Phase 3: User Story 1 - Solicitar Geração de Relatório de Produtos (Priority: P1) 🎯 MVP

**Goal**: Usuário pode solicitar geração de relatório de produtos em CSV ou PDF. Sistema aceita solicitação, retorna ID único e processa relatório de forma assíncrona.

**Independent Test**: Enviar POST para `/api/produtos/relatorios?formato=csv` e verificar que retorna status 202 com ID do relatório e links HATEOAS. Verificar que relatório é criado com status PENDENTE no banco.

### Tests for User Story 1 ⚠️

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [X] T014 [P] [US1] Create FormatoRelatorioTest in src/test/java/com/example/produtos/domain/relatorio/model/FormatoRelatorioTest.java
- [X] T015 [P] [US1] Create StatusRelatorioTest in src/test/java/com/example/produtos/domain/relatorio/model/StatusRelatorioTest.java
- [X] T016 [P] [US1] Create RelatorioTest in src/test/java/com/example/produtos/domain/relatorio/model/RelatorioTest.java
- [X] T017 [P] [US1] Create RelatorioRepositoryTest in src/test/java/com/example/produtos/infrastructure/persistence/RelatorioRepositoryTest.java
- [X] T018 [P] [US1] Create CsvGeneratorTest in src/test/java/com/example/produtos/shared/util/CsvGeneratorTest.java
- [X] T019 [P] [US1] Create PdfGeneratorTest in src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java
- [X] T020 [US1] Create RelatorioApplicationServiceTest for solicitarRelatorio in src/test/java/com/example/produtos/application/service/RelatorioApplicationServiceTest.java
- [X] T021 [US1] Create RelatorioControllerIntegrationTest for POST endpoint in src/test/java/com/example/produtos/infrastructure/web/controller/RelatorioControllerIntegrationTest.java

### Implementation for User Story 1

- [X] T022 [P] [US1] Create RelatorioRequest DTO in src/main/java/com/example/produtos/application/dto/RelatorioRequest.java
- [X] T023 [P] [US1] Create RelatorioResponse DTO in src/main/java/com/example/produtos/application/dto/RelatorioResponse.java
- [X] T024 [US1] Implement RelatorioApplicationService.solicitarRelatorio in src/main/java/com/example/produtos/application/service/RelatorioApplicationService.java
- [X] T025 [US1] Implement RelatorioApplicationService.gerarRelatorioAsync (método assíncrono) in src/main/java/com/example/produtos/application/service/RelatorioApplicationService.java
- [X] T026 [US1] Implement RelatorioController.solicitarRelatorio POST endpoint in src/main/java/com/example/produtos/infrastructure/web/controller/RelatorioController.java
- [X] T027 [US1] Add query parameter `formato` validation (case-insensitive, padrão CSV) in RelatorioController
- [X] T028 [US1] Add HATEOAS links to RelatorioResponse in RelatorioController
- [X] T029 [US1] Add validation for RelatorioRequest in RelatorioController
- [X] T030 [US1] Add logging for solicitação de relatório (JSONL format) in RelatorioApplicationService

**Checkpoint**: At this point, User Story 1 should be fully functional - usuário pode solicitar relatório e receber ID para acompanhamento

---

## Phase 4: User Story 2 - Baixar Relatório CSV ou PDF Gerado (Priority: P2)

**Goal**: Usuário pode baixar relatório CSV ou PDF gerado usando ID do relatório. Sistema retorna arquivo no formato solicitado quando pronto ou status 202 se ainda processando.

**Independent Test**: Criar relatório com status PRONTO, fazer GET para `/api/produtos/relatorios/{id}/download` e verificar que retorna arquivo CSV ou PDF com Content-Type correto e dados formatados.

### Tests for User Story 2 ⚠️

- [X] T031 [P] [US2] Add test for downloadRelatorio when status PRONTO (CSV) in src/test/java/com/example/produtos/infrastructure/web/controller/RelatorioControllerIntegrationTest.java
- [X] T032 [P] [US2] Add test for downloadRelatorio when status PRONTO (PDF) in RelatorioControllerIntegrationTest.java
- [X] T033 [P] [US2] Add test for downloadRelatorio when status PROCESSANDO (retorna 202) in RelatorioControllerIntegrationTest.java
- [X] T034 [P] [US2] Add test for downloadRelatorio when relatório não existe (retorna 404) in RelatorioControllerIntegrationTest.java
- [X] T035 [P] [US2] Add test for downloadRelatorio when relatório expirado (retorna 404) in RelatorioControllerIntegrationTest.java
- [X] T036 [US2] Add test for verificarStatusRelatorio GET endpoint in RelatorioControllerIntegrationTest.java

### Implementation for User Story 2

- [X] T037 [US2] Implement RelatorioApplicationService.buscarPorId in src/main/java/com/example/produtos/application/service/RelatorioApplicationService.java
- [X] T038 [US2] Implement RelatorioApplicationService.verificarStatus in src/main/java/com/example/produtos/application/service/RelatorioApplicationService.java
- [X] T039 [US2] Implement RelatorioController.downloadRelatorio GET endpoint in src/main/java/com/example/produtos/infrastructure/web/controller/RelatorioController.java
- [X] T040 [US2] Implement RelatorioController.verificarStatus GET endpoint in src/main/java/com/example/produtos/infrastructure/web/controller/RelatorioController.java
- [X] T041 [US2] Add Content-Disposition header with filename (CSV ou PDF) in RelatorioController.downloadRelatorio
- [X] T042 [US2] Add Content-Type header (text/csv ou application/pdf) based on formato in RelatorioController.downloadRelatorio
- [X] T043 [US2] Add validation for relatório expirado in RelatorioApplicationService
- [X] T044 [US2] Add logging for downloads (JSONL format) in RelatorioController

**Checkpoint**: At this point, User Stories 1 AND 2 should both work independently - usuário pode solicitar e baixar relatórios

---

## Phase 5: Polish & Cross-Cutting Concerns

**Purpose**: Improvements that affect multiple user stories and complete the feature

- [X] T045 [P] Implement timeout handling (60 seconds) in RelatorioApplicationService.gerarRelatorioAsync
- [X] T046 [P] Implement ordenação alfabética pt-BR using Collator in CsvGenerator
- [X] T047 [P] Implement ordenação alfabética pt-BR using Collator in PdfGenerator
- [X] T048 [P] Implement formato ISO 8601 UTC para datas in CsvGenerator
- [X] T049 [P] Implement formato ISO 8601 UTC para datas in PdfGenerator
- [X] T050 [P] Implement geração de CSV vazio (apenas cabeçalhos) when no products in CsvGenerator
- [X] T051 [P] Implement geração de PDF vazio (apenas cabeçalho de tabela) when no products in PdfGenerator
- [X] T052 [P] Create RelatorioLimpezaService for expiração automática in src/main/java/com/example/produtos/application/service/RelatorioLimpezaService.java
- [X] T053 [P] Add @Scheduled job for limpeza de relatórios expirados in RelatorioLimpezaService
- [X] T054 Add JavaDoc to all public classes and methods
- [X] T055 [P] Add OpenAPI annotations (@Operation, @ApiResponses) to RelatorioController endpoints
- [X] T056 [P] Update application.yml with reports directory configuration and async executor settings
- [X] T057 Run quickstart.md validation scenarios
- [X] T058 [P] Add performance tests for 10k products scenario (CSV) in src/test/java/com/example/produtos/integration/RelatorioPerformanceTest.java
- [X] T059 [P] Add performance tests for 10k products scenario (PDF) in RelatorioPerformanceTest.java

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies - can start immediately
- **Foundational (Phase 2)**: Depends on Setup completion - BLOCKS all user stories
- **User Stories (Phase 3+)**: All depend on Foundational phase completion
  - User Story 1 (P1) can start after Foundational
  - User Story 2 (P2) can start after Foundational (independent, but uses US1 components)
- **Polish (Final Phase)**: Depends on all user stories being complete

### User Story Dependencies

- **User Story 1 (P1)**: Can start after Foundational (Phase 2) - No dependencies on other stories
- **User Story 2 (P2)**: Can start after Foundational (Phase 2) - Uses Relatorio entity from US1 but independently testable

### Within Each User Story

- Tests MUST be written and FAIL before implementation (TDD)
- Models/Entities before repositories
- Repositories before services
- Services before controllers
- Core implementation before integration
- Story complete before moving to next priority

### Parallel Opportunities

- **Phase 1**: T003 and T004 can run in parallel
- **Phase 2**: T007, T008, T011, T012, T013 can run in parallel
- **Phase 3 (US1 Tests)**: T014, T015, T016, T017, T018, T019 can run in parallel
- **Phase 3 (US1 Implementation)**: T022 and T023 can run in parallel
- **Phase 4 (US2 Tests)**: T031, T032, T033, T034, T035 can run in parallel
- **Phase 5 (Polish)**: T045, T046, T047, T048, T049, T050, T051, T052, T055, T056, T058, T059 can run in parallel
- **Cross-story**: Once Foundational completes, US1 and US2 can be worked on by different developers

---

## Parallel Example: User Story 1

```bash
# Launch all tests for User Story 1 together:
Task T014: "Create FormatoRelatorioTest in src/test/java/com/example/produtos/domain/relatorio/model/FormatoRelatorioTest.java"
Task T015: "Create StatusRelatorioTest in src/test/java/com/example/produtos/domain/relatorio/model/StatusRelatorioTest.java"
Task T016: "Create RelatorioTest in src/test/java/com/example/produtos/domain/relatorio/model/RelatorioTest.java"
Task T017: "Create RelatorioRepositoryTest in src/test/java/com/example/produtos/infrastructure/persistence/RelatorioRepositoryTest.java"
Task T018: "Create CsvGeneratorTest in src/test/java/com/example/produtos/shared/util/CsvGeneratorTest.java"
Task T019: "Create PdfGeneratorTest in src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java"

# Launch DTOs for User Story 1 together:
Task T022: "Create RelatorioRequest DTO in src/main/java/com/example/produtos/application/dto/RelatorioRequest.java"
Task T023: "Create RelatorioResponse DTO in src/main/java/com/example/produtos/application/dto/RelatorioResponse.java"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup (T001-T004)
2. Complete Phase 2: Foundational (T005-T013) - **CRITICAL - blocks all stories**
3. Complete Phase 3: User Story 1 (T014-T030)
4. **STOP and VALIDATE**: Test User Story 1 independently
   - POST `/api/produtos/relatorios?formato=csv` retorna 202 com ID
   - Relatório criado no banco com status PENDENTE
   - Links HATEOAS presentes na resposta
5. Deploy/demo if ready

### Incremental Delivery

1. Complete Setup + Foundational → Foundation ready
2. Add User Story 1 → Test independently → Deploy/Demo (MVP!)
   - Usuário pode solicitar relatório (CSV ou PDF)
   - Relatório processa em background
3. Add User Story 2 → Test independently → Deploy/Demo
   - Usuário pode baixar relatório quando pronto
   - Sistema retorna 202 se ainda processando
4. Add Polish Phase → Complete feature
   - Timeout, ordenação, expiração, limpeza automática
5. Each story adds value without breaking previous stories

### Parallel Team Strategy

With multiple developers:

1. Team completes Setup + Foundational together
2. Once Foundational is done:
   - Developer A: User Story 1 (solicitar relatório)
   - Developer B: User Story 2 (baixar relatório) - can start in parallel
3. Stories complete and integrate independently
4. Team works on Polish phase together

---

## Task Summary

**Total Tasks**: 59

**Tasks by Phase**:
- Phase 1 (Setup): 4 tasks
- Phase 2 (Foundational): 9 tasks
- Phase 3 (User Story 1): 17 tasks (8 tests + 9 implementation)
- Phase 4 (User Story 2): 14 tasks (6 tests + 8 implementation)
- Phase 5 (Polish): 15 tasks

**Tasks by User Story**:
- User Story 1: 17 tasks
- User Story 2: 14 tasks
- Cross-cutting: 28 tasks (Setup + Foundational + Polish)

**Parallel Opportunities**: 
- 25+ tasks can run in parallel across different files
- Multiple developers can work simultaneously after Foundational phase

**Independent Test Criteria**:
- **US1**: POST `/api/produtos/relatorios?formato=csv` → 202 Accepted com ID e links HATEOAS
- **US2**: GET `/api/produtos/relatorios/{id}/download` → 200 OK com arquivo CSV ou PDF quando PRONTO

**Suggested MVP Scope**: 
- User Story 1 (P1) only - permite solicitar geração de relatório (CSV ou PDF)
- User Story 2 (P2) completa o fluxo - permite baixar relatório gerado

---

## Notes

- [P] tasks = different files, no dependencies
- [US1], [US2] labels map tasks to specific user stories for traceability
- Each user story is independently completable and testable
- **TDD REQUIRED**: Verify tests fail before implementing (Constitution requirement)
- Commit after each task or logical group
- Stop at any checkpoint to validate story independently
- Avoid: vague tasks, same file conflicts, cross-story dependencies that break independence
