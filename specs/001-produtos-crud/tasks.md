# Tasks: Upload/Download de Imagens de Produtos

**Input**: Design documents from `/specs/001-produtos-crud/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, contracts/imagens.yaml ✅

**Tests**: TDD é obrigatório conforme constitution.md - todos os testes devem ser escritos ANTES da implementação.

**Organization**: Tasks organizadas por user story para permitir implementação e teste independente.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Pode executar em paralelo (arquivos diferentes, sem dependências)
- **[Story]**: Qual user story esta tarefa pertence (US5, US6)
- Incluir caminhos de arquivo exatos nas descrições

## Path Conventions

- **Projeto Spring Boot**: `src/main/java/`, `src/test/java/` na raiz do repositório
- Estrutura DDD: `domain/`, `application/`, `infrastructure/`, `shared/`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Configuração inicial e estrutura básica

- [ ] T001 [P] Verificar configuração do diretório de imagens em src/main/resources/application.yml
- [ ] T002 [P] Verificar que diretório images/ está no .gitignore

**Checkpoint**: Configuração básica verificada

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Infraestrutura core que DEVE estar completa antes de QUALQUER user story ser implementada

**⚠️ CRITICAL**: Nenhum trabalho de user story pode começar até esta fase estar completa

- [ ] T003 Criar classe ImageValidator em src/main/java/com/example/produtos/shared/util/ImageValidator.java
- [ ] T004 [P] Criar testes unitários para ImageValidator em src/test/java/com/example/produtos/shared/util/ImageValidatorTest.java

**Checkpoint**: Foundation ready - implementação de user stories pode começar agora

---

## Phase 3: User Story 5 - Upload de Imagem de Produto (Priority: P5)

**Goal**: Permitir upload de imagem (JPEG ou PNG, máximo 5MB) para produtos existentes, salvando no filesystem local e atualizando campo caminhoImagem do produto.

**Independent Test**: Pode ser testado independentemente fazendo requisição POST para `/api/produtos/{id}/imagem` com arquivo válido, verificando que:
- A imagem é salva no sistema
- O produto é atualizado com referência à imagem
- A resposta inclui link para download da imagem
- Validações de formato e tamanho são aplicadas

### Tests for User Story 5 ⚠️

> **NOTE: Escrever estes testes PRIMEIRO, garantir que FALHAM antes da implementação**

- [ ] T005 [P] [US5] Criar teste unitário para upload de imagem em ProdutoApplicationServiceImagemTest.java em src/test/java/com/example/produtos/application/service/ProdutoApplicationServiceImagemTest.java
- [ ] T006 [P] [US5] Criar teste de integração para POST /api/produtos/{id}/imagem em src/test/java/com/example/produtos/integration/ProdutoImagemIntegrationTest.java (cenário: upload bem-sucedido)
- [ ] T007 [P] [US5] Adicionar teste para formato inválido em ProdutoImagemIntegrationTest.java
- [ ] T008 [P] [US5] Adicionar teste para tamanho excessivo em ProdutoImagemIntegrationTest.java
- [ ] T009 [P] [US5] Adicionar teste para produto não encontrado em ProdutoImagemIntegrationTest.java

### Implementation for User Story 5

- [ ] T010 [US5] Adicionar campo caminhoImagem (String, nullable) na entidade Produto em src/main/java/com/example/produtos/domain/produto/model/Produto.java
- [ ] T011 [US5] Implementar método uploadImagem em ProdutoApplicationService em src/main/java/com/example/produtos/application/service/ProdutoApplicationService.java
- [ ] T012 [US5] Implementar lógica de salvamento de arquivo no filesystem no método uploadImagem
- [ ] T013 [US5] Implementar lógica de remoção de arquivo anterior (se existir) no método uploadImagem
- [ ] T014 [US5] Adicionar endpoint POST /api/produtos/{id}/imagem em ProdutoController em src/main/java/com/example/produtos/infrastructure/web/controller/ProdutoController.java
- [ ] T015 [US5] Adicionar validação de formato e tamanho usando ImageValidator no controller
- [ ] T016 [US5] Adicionar tratamento de erro 400 para formato inválido no controller
- [ ] T017 [US5] Adicionar tratamento de erro 400 para tamanho excessivo no controller
- [ ] T018 [US5] Adicionar tratamento de erro 404 para produto não encontrado no controller
- [ ] T019 [US5] Atualizar ProdutoResponse para incluir link imagem em _links quando caminhoImagem não for null em src/main/java/com/example/produtos/application/dto/ProdutoResponse.java

**Checkpoint**: Neste ponto, User Story 5 deve estar totalmente funcional e testável independentemente

---

## Phase 4: User Story 6 - Download de Imagem de Produto (Priority: P6)

**Goal**: Permitir download de imagem de produto existente via GET, retornando arquivo com Content-Type apropriado.

**Independent Test**: Pode ser testado independentemente fazendo requisição GET para `/api/produtos/{id}/imagem`, verificando que:
- O sistema retorna a imagem quando existe
- O Content-Type correto é retornado (image/jpeg, image/png)
- O sistema retorna erro 404 quando produto não tem imagem ou não existe

### Tests for User Story 6 ⚠️

> **NOTE: Escrever estes testes PRIMEIRO, garantir que FALHAM antes da implementação**

- [ ] T020 [P] [US6] Adicionar teste de integração para GET /api/produtos/{id}/imagem (download bem-sucedido) em ProdutoImagemIntegrationTest.java
- [ ] T021 [P] [US6] Adicionar teste para produto sem imagem (retorna 404) em ProdutoImagemIntegrationTest.java
- [ ] T022 [P] [US6] Adicionar teste para produto não encontrado (retorna 404) em ProdutoImagemIntegrationTest.java
- [ ] T023 [P] [US6] Adicionar teste para Content-Type correto (image/jpeg ou image/png) em ProdutoImagemIntegrationTest.java

### Implementation for User Story 6

- [ ] T024 [US6] Implementar método downloadImagem em ProdutoApplicationService em src/main/java/com/example/produtos/application/service/ProdutoApplicationService.java
- [ ] T025 [US6] Implementar lógica de leitura de arquivo do filesystem no método downloadImagem
- [ ] T026 [US6] Implementar detecção de Content-Type baseado na extensão do arquivo
- [ ] T027 [US6] Adicionar endpoint GET /api/produtos/{id}/imagem em ProdutoController em src/main/java/com/example/produtos/infrastructure/web/controller/ProdutoController.java
- [ ] T028 [US6] Adicionar header Content-Type apropriado na resposta do endpoint
- [ ] T029 [US6] Adicionar header Content-Disposition na resposta do endpoint
- [ ] T030 [US6] Adicionar tratamento de erro 404 para produto não encontrado no controller
- [ ] T031 [US6] Adicionar tratamento de erro 404 para produto sem imagem no controller

**Checkpoint**: Neste ponto, User Stories 5 E 6 devem funcionar independentemente

---

## Phase 5: Polish & Cross-Cutting Concerns

**Purpose**: Melhorias que afetam múltiplas user stories

- [ ] T032 [P] Adicionar JavaDoc em todas as classes públicas criadas/modificadas
- [ ] T033 [P] Adicionar anotações OpenAPI (@Operation, @ApiResponse) nos endpoints de upload/download em ProdutoController.java
- [ ] T034 [P] Adicionar logging estruturado para operações de upload/download seguindo NFR-001
- [ ] T035 [P] Verificar que links HATEOAS estão corretos em todas as respostas de produto
- [ ] T036 [P] Executar validação de quickstart.md (testar cenários de upload/download manualmente)
- [ ] T037 [P] Verificar tratamento de erros RFC 7807 em todos os endpoints de imagem
- [ ] T038 [P] Executar testes de integração completos e verificar cobertura

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Sem dependências - pode começar imediatamente
- **Foundational (Phase 2)**: Depende da conclusão do Setup - BLOQUEIA todas as user stories
- **User Stories (Phase 3+)**: Todas dependem da conclusão da fase Foundational
  - User stories podem então prosseguir em paralelo (se houver capacidade de equipe)
  - Ou sequencialmente em ordem de prioridade (P5 → P6)
- **Polish (Fase Final)**: Depende de todas as user stories desejadas estarem completas

### User Story Dependencies

- **User Story 5 (P5)**: Pode começar após Foundational (Phase 2) - Sem dependências de outras stories
- **User Story 6 (P6)**: Pode começar após Foundational (Phase 2) - Depende funcionalmente de US5 (produto precisa ter imagem para download), mas pode ser testada independentemente com dados mockados

### Within Each User Story

- Testes DEVEM ser escritos e FALHAR antes da implementação
- Modelos antes de serviços
- Serviços antes de endpoints
- Implementação core antes de integração
- Story completa antes de passar para próxima prioridade

### Parallel Opportunities

- Todas as tarefas Setup marcadas [P] podem executar em paralelo
- Todas as tarefas Foundational marcadas [P] podem executar em paralelo (dentro da Phase 2)
- Uma vez que a fase Foundational completa, todas as user stories podem começar em paralelo (se capacidade de equipe permitir)
- Todos os testes para uma user story marcados [P] podem executar em paralelo
- Modelos dentro de uma story marcados [P] podem executar em paralelo
- Diferentes user stories podem ser trabalhadas em paralelo por diferentes membros da equipe

---

## Parallel Example: User Story 5

```bash
# Lançar todos os testes para User Story 5 juntos:
Task: "Criar teste unitário para upload de imagem em ProdutoApplicationServiceImagemTest.java"
Task: "Criar teste de integração para POST /api/produtos/{id}/imagem"
Task: "Adicionar teste para formato inválido"
Task: "Adicionar teste para tamanho excessivo"
Task: "Adicionar teste para produto não encontrado"

# Depois de testes escritos e falhando, implementar:
Task: "Adicionar campo caminhoImagem na entidade Produto"
Task: "Implementar método uploadImagem em ProdutoApplicationService"
Task: "Adicionar endpoint POST /api/produtos/{id}/imagem em ProdutoController"
```

---

## Parallel Example: User Story 6

```bash
# Lançar todos os testes para User Story 6 juntos:
Task: "Adicionar teste de integração para GET /api/produtos/{id}/imagem"
Task: "Adicionar teste para produto sem imagem"
Task: "Adicionar teste para produto não encontrado"
Task: "Adicionar teste para Content-Type correto"

# Depois de testes escritos e falhando, implementar:
Task: "Implementar método downloadImagem em ProdutoApplicationService"
Task: "Adicionar endpoint GET /api/produtos/{id}/imagem em ProdutoController"
```

---

## Implementation Strategy

### MVP First (User Story 5 Only)

1. Completar Phase 1: Setup
2. Completar Phase 2: Foundational (CRITICAL - bloqueia todas as stories)
3. Completar Phase 3: User Story 5
4. **PARAR e VALIDAR**: Testar User Story 5 independentemente
5. Deploy/demo se pronto

### Incremental Delivery

1. Completar Setup + Foundational → Foundation ready
2. Adicionar User Story 5 → Testar independentemente → Deploy/Demo (MVP!)
3. Adicionar User Story 6 → Testar independentemente → Deploy/Demo
4. Cada story adiciona valor sem quebrar stories anteriores

### Parallel Team Strategy

Com múltiplos desenvolvedores:

1. Equipe completa Setup + Foundational juntos
2. Uma vez que Foundational está feito:
   - Desenvolvedor A: User Story 5
   - Desenvolvedor B: User Story 6 (pode começar após US5 ter imagem salva)
3. Stories completam e integram independentemente

---

## Notes

- [P] tasks = arquivos diferentes, sem dependências
- [Story] label mapeia tarefa para user story específica para rastreabilidade
- Cada user story deve ser completável e testável independentemente
- Verificar que testes falham antes de implementar
- Commitar após cada tarefa ou grupo lógico
- Parar em qualquer checkpoint para validar story independentemente
- Evitar: tarefas vagas, conflitos no mesmo arquivo, dependências cross-story que quebram independência

---

## Summary

**Total Task Count**: 38 tasks

**Task Count per User Story**:
- Phase 1 (Setup): 2 tasks
- Phase 2 (Foundational): 2 tasks
- Phase 3 (User Story 5 - Upload): 15 tasks (5 testes + 10 implementação)
- Phase 4 (User Story 6 - Download): 12 tasks (4 testes + 8 implementação)
- Phase 5 (Polish): 7 tasks

**Parallel Opportunities Identified**:
- Setup: 2 tasks podem executar em paralelo
- Foundational: 1 task de teste pode executar em paralelo com implementação
- User Story 5: 5 testes podem executar em paralelo
- User Story 6: 4 testes podem executar em paralelo
- Polish: 7 tasks podem executar em paralelo

**Independent Test Criteria**:
- **User Story 5**: Upload de imagem válida retorna 201, salva arquivo, atualiza produto, retorna link HATEOAS
- **User Story 6**: Download de imagem retorna 200 com Content-Type correto, erro 404 quando não existe

**Suggested MVP Scope**: User Story 5 (Upload) apenas - permite funcionalidade básica de upload de imagens

**Format Validation**: ✅ Todas as tarefas seguem o formato de checklist estrito (checkbox, ID, labels [P] e [Story], caminhos de arquivo)
