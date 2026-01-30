# Tasks: Ajuste de Layout do Relatório PDF em Paisagem

**Input**: Design documents from `/specs/003-relatorio-pdf-paisagem/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, contracts/ ✅

**Tests**: TDD obrigatório conforme Constitution. Testes devem ser escritos ANTES da implementação.

**Organization**: Tasks organizadas por user story para permitir implementação e teste independente de cada story.

## Format: `[ID] [P?] [Story?] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

## Path Conventions

- **Single project**: `src/`, `test/` at repository root
- Paths: `src/main/java/com/example/produtos/shared/util/PdfGenerator.java` e `src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java`

---

## Phase 1: Setup (Verificação e Preparação)

**Purpose**: Verificar ambiente e preparar para implementação

- [X] T001 Verificar estrutura do projeto e localização dos arquivos PdfGenerator.java e PdfGeneratorTest.java
- [X] T002 [P] Verificar dependências do projeto (Apache PDFBox 3.0.6) no pom.xml
- [X] T003 [P] Executar testes existentes para garantir baseline funcional antes das modificações

---

## Phase 2: Foundational (N/A)

**Purpose**: Nenhuma tarefa foundational necessária - esta feature modifica código existente sem criar novas dependências

**⚠️ CRITICAL**: Esta fase não se aplica. Prosseguir diretamente para Phase 3.

---

## Phase 3: User Story 1 - Visualizar Relatório PDF em Orientação Paisagem (Priority: P1) 🎯 MVP

**Goal**: Gerar PDFs em orientação paisagem (largura maior que altura) para melhor visualização dos dados.

**Independent Test**: Solicitar geração de relatório PDF e verificar que arquivo gerado está em orientação paisagem (largura > altura) e pode ser aberto corretamente em visualizadores PDF padrão.

### Tests for User Story 1 (TDD - ESCREVER ANTES DA IMPLEMENTAÇÃO) ⚠️

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [ ] T004 [P] [US1] Criar teste `deveGerarPdfEmOrientacaoPaisagem` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java
- [ ] T005 [P] [US1] Criar teste `deveTerLarguraMaiorQueAltura` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java
- [ ] T006 [P] [US1] Criar teste `deveAbrirCorretamenteEmVisualizadoresPadrao` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java

### Implementation for User Story 1

- [X] T007 [US1] Modificar método `gerarPdf()` para usar `PDRectangle.A4.rotate()` ao criar PDPage em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [X] T008 [US1] Atualizar JavaDoc do método `gerarPdf()` documentando orientação paisagem em src/main/java/com/example/produtos/shared/util/PdfGenerator.java

**Checkpoint**: Neste ponto, PDFs devem ser gerados em orientação paisagem e todos os testes T004-T006 devem passar.

---

## Phase 4: User Story 2 - Visualizar Cabeçalhos Sem Sobreposição (Priority: P2)

**Goal**: Garantir que todos os cabeçalhos das colunas são visíveis, legíveis e não sobrepostos.

**Independent Test**: Gerar relatório PDF e verificar que todos os cabeçalhos são visíveis, legíveis e não há sobreposição entre cabeçalhos adjacentes.

### Tests for User Story 2 (TDD - ESCREVER ANTES DA IMPLEMENTAÇÃO) ⚠️

- [ ] T009 [P] [US2] Criar teste `deveTerTodosCabeçalhosVisiveis` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java
- [ ] T010 [P] [US2] Criar teste `naoDeveTerSobreposicaoEntreCabeçalhos` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java
- [ ] T011 [P] [US2] Criar teste `deveTerCabeçalhosAlinhadosComColunas` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java

### Implementation for User Story 2

- [ ] T012 [US2] Modificar método `calcularLargurasColunas()` para garantir larguras adequadas evitando sobreposição em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [ ] T013 [US2] Verificar e ajustar renderização de cabeçalhos para garantir espaçamento adequado em src/main/java/com/example/produtos/shared/util/PdfGenerator.java

**Checkpoint**: Neste ponto, cabeçalhos não devem sobrepor e todos os testes T009-T011 devem passar.

---

## Phase 5: User Story 3 - Visualizar Dados Com Truncamento Quando Necessário (Priority: P2)

**Goal**: Truncar dados com sufixo "..." quando excedem largura disponível da coluna.

**Independent Test**: Gerar PDF com produtos contendo dados longos e verificar que dados que excedem largura são truncados com sufixo "..." usando cálculo de largura de texto com fonte padrão (10pt).

### Tests for User Story 3 (TDD - ESCREVER ANTES DA IMPLEMENTAÇÃO) ⚠️

- [ ] T014 [P] [US3] Criar teste `deveTruncarTextoQuandoExcedeLargura` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java
- [ ] T015 [P] [US3] Criar teste `deveAdicionarSufixoEllipsisAoTruncar` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java
- [ ] T016 [P] [US3] Criar teste `deveUsarCalculoPrecisoDeLarguraParaTruncamento` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java

### Implementation for User Story 3

- [ ] T017 [US3] Criar método auxiliar `truncarTexto()` que calcula largura usando `PDFont.getStringWidth()` em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [ ] T018 [US3] Aplicar truncamento ao renderizar dados de cada célula usando método `truncarTexto()` em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [ ] T019 [US3] Atualizar JavaDoc documentando truncamento com sufixo "..." em src/main/java/com/example/produtos/shared/util/PdfGenerator.java

**Checkpoint**: Neste ponto, dados devem ser truncados com "..." quando necessário e todos os testes T014-T016 devem passar.

---

## Phase 6: User Story 5 - Ajustes de Layout e Alinhamento (Priority: P2)

**Goal**: Implementar ajustes de layout incluindo remoção de colunas ID e "Ativo", e alinhamento correto de cabeçalhos e dados.

**Independent Test**: Gerar PDF e verificar que coluna "Ativo" não aparece, cabeçalhos "Nome" e "Descrição" estão à esquerda, cabeçalhos "Preço" e "Qtd. Estoque" estão à direita, e dados seguem mesmo alinhamento dos cabeçalhos.

### Tests for User Story 5 (TDD - ESCREVER ANTES DA IMPLEMENTAÇÃO) ⚠️

- [ ] T020 [P] [US5] Criar teste `naoDeveConterColunaAtivo` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java
- [ ] T021 [P] [US5] Criar teste `naoDeveConterColunaId` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java
- [ ] T022 [P] [US5] Criar teste `deveAlinharCabeçalhosTextoAEsquerda` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java
- [ ] T023 [P] [US5] Criar teste `deveAlinharCabeçalhosNumericosADireita` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java
- [ ] T024 [P] [US5] Criar teste `deveAlinharDadosConformeCabeçalhos` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java

### Implementation for User Story 5

- [ ] T025 [US5] Remover "ID" do array `PDF_HEADERS` se existir em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [ ] T026 [US5] Garantir que campos `id` e `ativo` não são incluídos na renderização de dados em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [X] T027 [US5] Criar métodos auxiliares `calcularXEsquerda()` e `calcularXDireita()` para calcular posição X baseada em alinhamento em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [X] T028 [US5] Aplicar alinhamento à esquerda para cabeçalhos "Nome" e "Descrição" usando `calcularXEsquerda()` em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [X] T029 [US5] Aplicar alinhamento à direita para cabeçalhos "Preço" e "Qtd. Estoque" usando `calcularXDireita()` em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [X] T030 [US5] Aplicar mesmo alinhamento aos dados nas células conforme cabeçalhos em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [X] T031 [US5] Atualizar JavaDoc documentando remoção de colunas ID e "Ativo" e alinhamentos em src/main/java/com/example/produtos/shared/util/PdfGenerator.java

**Checkpoint**: Neste ponto, colunas ID e "Ativo" devem estar omitidas, alinhamentos devem estar corretos e todos os testes T020-T024 devem passar.

---

## Phase 7: User Story 4 - Omitir Datas Quando Necessário para Melhor Layout (Priority: P3)

**Goal**: Omitir campos de data condicionalmente quando necessário para evitar truncamento excessivo ou sobreposição.

**Independent Test**: Gerar PDFs com diferentes quantidades de dados e verificar que datas são incluídas quando há espaço suficiente e omitidas quando necessário para evitar truncamento excessivo.

### Tests for User Story 4 (TDD - ESCREVER ANTES DA IMPLEMENTAÇÃO) ⚠️

- [ ] T032 [P] [US4] Criar teste `deveIncluirDatasQuandoHaEspacoSuficiente` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java
- [ ] T033 [P] [US4] Criar teste `deveOmitirDatasQuandoNecessario` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java
- [ ] T034 [P] [US4] Criar teste `deveCalcularAutomaticamenteOmissaoDeDatas` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java
- [ ] T035 [P] [US4] Criar teste `deveFormatarDatasEmFormatoBrasileiroQuandoIncluidas` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java

### Implementation for User Story 4

- [ ] T036 [US4] Modificar método `calcularLargurasColunas()` para calcular largura total necessária incluindo datas em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [ ] T037 [US4] Implementar lógica para omitir datas quando largura total excede largura disponível em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [ ] T038 [US4] Recalcular larguras sem campos de data quando datas são omitidas em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [X] T039 [US4] Criar `DateTimeFormatter BRASIL_FORMATTER` com padrão "dd/MM/yyyy HH:mm" e locale pt-BR em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [X] T040 [US4] Substituir uso de `ISO_8601_FORMATTER` por `BRASIL_FORMATTER` ao formatar datas para exibição em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [ ] T041 [US4] Aplicar lógica de omissão condicional ao renderizar cabeçalhos e dados em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [ ] T042 [US4] Atualizar JavaDoc documentando omissão condicional de datas e formato brasileiro em src/main/java/com/example/produtos/shared/util/PdfGenerator.java

**Checkpoint**: Neste ponto, datas devem ser omitidas condicionalmente quando necessário, formatadas em formato brasileiro quando incluídas, e todos os testes T032-T035 devem passar.

---

## Phase 8: Processamento em Lotes para >10.000 Produtos

**Goal**: Processar produtos em lotes de até 10.000 por página quando há mais de 10.000 produtos.

**Independent Test**: Gerar PDF com mais de 10.000 produtos e verificar que múltiplas páginas são criadas, cada uma com até 10.000 produtos e cabeçalhos em cada página.

### Tests for Processamento em Lotes (TDD - ESCREVER ANTES DA IMPLEMENTAÇÃO) ⚠️

- [ ] T043 [P] Criar teste `deveProcessarEmLotesQuandoMaisDe10000Produtos` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java
- [ ] T044 [P] Criar teste `deveCriarMultiplasPaginasParaLotes` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java
- [ ] T045 [P] Criar teste `deveManterCabeçalhosEmCadaPagina` em src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java

### Implementation for Processamento em Lotes

- [X] T046 Modificar método `gerarPdf()` para dividir produtos em lotes de até 10.000 em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [X] T047 Criar nova página para cada lote mantendo orientação paisagem em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [X] T048 Garantir que cabeçalhos são renderizados em cada página em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [X] T049 Atualizar JavaDoc documentando processamento em lotes em src/main/java/com/example/produtos/shared/util/PdfGenerator.java

**Checkpoint**: Neste ponto, relatórios com >10.000 produtos devem ser processados em lotes e todos os testes T043-T045 devem passar.

---

## Phase 9: Tratamento de Erros HTTP 500

**Goal**: Retornar erro HTTP 500 com mensagem descritiva quando geração de PDF falha.

**Independent Test**: Simular erro durante geração de PDF e verificar que resposta HTTP 500 é retornada com mensagem descritiva.

### Tests for Tratamento de Erros (TDD - ESCREVER ANTES DA IMPLEMENTAÇÃO) ⚠️

- [ ] T050 [P] Criar teste `deveRetornarHttp500QuandoGeracaoFalha` em src/test/java/com/example/produtos/infrastructure/web/controller/RelatorioControllerTest.java
- [ ] T051 [P] Criar teste `deveRetornarMensagemDescritivaNoErro` em src/test/java/com/example/produtos/infrastructure/web/controller/RelatorioControllerTest.java

### Implementation for Tratamento de Erros

- [X] T052 Adicionar `@ExceptionHandler` para `IOException` em `GlobalExceptionHandler` ou `RelatorioController` em src/main/java/com/example/produtos/infrastructure/web/exception/GlobalExceptionHandler.java ou src/main/java/com/example/produtos/infrastructure/web/controller/RelatorioController.java
- [X] T053 Implementar tratamento para retornar `ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)` com mensagem descritiva em src/main/java/com/example/produtos/infrastructure/web/exception/GlobalExceptionHandler.java ou src/main/java/com/example/produtos/infrastructure/web/controller/RelatorioController.java
- [X] T054 Adicionar logging de erros internamente sem expor detalhes sensíveis em src/main/java/com/example/produtos/infrastructure/web/exception/GlobalExceptionHandler.java ou src/main/java/com/example/produtos/infrastructure/web/controller/RelatorioController.java

**Checkpoint**: Neste ponto, erros durante geração de PDF devem retornar HTTP 500 com mensagem descritiva e todos os testes T050-T051 devem passar.

---

## Phase 10: Polish & Cross-Cutting Concerns

**Purpose**: Melhorias e validações finais que afetam a qualidade geral da implementação

- [ ] T055 [P] Atualizar JavaDoc da classe PdfGenerator documentando todas as mudanças de layout em src/main/java/com/example/produtos/shared/util/PdfGenerator.java
- [ ] T056 [P] Validar conformidade com princípios SOLID (Single Responsibility mantida, código limpo)
- [ ] T057 [P] Validar que quickstart.md reflete corretamente as mudanças implementadas
- [ ] T058 [P] Validar compatibilidade do PDF gerado com visualizadores padrão (Adobe Reader, navegadores)
- [ ] T059 Validar performance da geração de PDF (deve manter tempo dentro de 30 segundos para 10.000 produtos por página)
- [ ] T060 Validar que endpoints da API não foram alterados (compatibilidade backward mantida)
- [ ] T061 Executar todos os testes de PdfGeneratorTest para garantir que nenhuma funcionalidade existente foi quebrada
- [ ] T062 Executar testes de integração RelatorioControllerIntegrationTest para validar geração de PDF via API

**Checkpoint**: Implementação completa, documentada e validada.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Sem dependências - pode começar imediatamente
- **Foundational (Phase 2)**: N/A para esta feature
- **User Story 1 (Phase 3)**: Depende da conclusão do Setup (Phase 1)
- **User Story 2 (Phase 4)**: Depende da conclusão da User Story 1 (Phase 3)
- **User Story 3 (Phase 5)**: Depende da conclusão da User Story 2 (Phase 4)
- **User Story 5 (Phase 6)**: Depende da conclusão da User Story 3 (Phase 5)
- **User Story 4 (Phase 7)**: Depende da conclusão da User Story 5 (Phase 6)
- **Processamento em Lotes (Phase 8)**: Depende da conclusão da User Story 4 (Phase 7)
- **Tratamento de Erros (Phase 9)**: Pode ser implementado em paralelo com outras fases
- **Polish (Phase 10)**: Depende da conclusão de todas as fases anteriores

### Task Dependencies Dentro de Cada User Story

- **Testes**: Devem ser escritos ANTES da implementação (TDD)
- **Implementação**: Depende dos testes estarem escritos (podem falhar inicialmente)
- **Documentação**: Depende da implementação estar completa

### Parallel Opportunities

- **Phase 1**: T002 e T003 podem rodar em paralelo (arquivos diferentes)
- **Phase 3 - Testes**: T004, T005, T006 podem rodar em paralelo (métodos de teste diferentes)
- **Phase 4 - Testes**: T009, T010, T011 podem rodar em paralelo (métodos de teste diferentes)
- **Phase 5 - Testes**: T014, T015, T016 podem rodar em paralelo (métodos de teste diferentes)
- **Phase 6 - Testes**: T020, T021, T022, T023, T024 podem rodar em paralelo (métodos de teste diferentes)
- **Phase 7 - Testes**: T032, T033, T034, T035 podem rodar em paralelo (métodos de teste diferentes)
- **Phase 8 - Testes**: T043, T044, T045 podem rodar em paralelo (métodos de teste diferentes)
- **Phase 9 - Testes**: T050, T051 podem rodar em paralelo (métodos de teste diferentes)
- **Phase 10**: T055, T056, T057, T058 podem rodar em paralelo (validações independentes)

---

## Parallel Example: User Story 1 - Testes

```bash
# Escrever todos os testes de User Story 1 em paralelo:
Task: "Criar teste deveGerarPdfEmOrientacaoPaisagem"
Task: "Criar teste deveTerLarguraMaiorQueAltura"
Task: "Criar teste deveAbrirCorretamenteEmVisualizadoresPadrao"
```

---

## Parallel Example: User Story 5 - Testes

```bash
# Escrever todos os testes de User Story 5 em paralelo:
Task: "Criar teste naoDeveConterColunaAtivo"
Task: "Criar teste naoDeveConterColunaId"
Task: "Criar teste deveAlinharCabeçalhosTextoAEsquerda"
Task: "Criar teste deveAlinharCabeçalhosNumericosADireita"
Task: "Criar teste deveAlinharDadosConformeCabeçalhos"
```

---

## Implementation Strategy

### MVP First (Implementação Incremental)

1. Complete Phase 1: Setup (verificação do ambiente)
2. Complete Phase 3: User Story 1 (orientação paisagem)
   - Escrever testes primeiro (T004-T006)
   - Implementar orientação paisagem (T007-T008)
3. **STOP and VALIDATE**: Executar testes e verificar PDF gerado em paisagem
4. Complete Phase 4: User Story 2 (cabeçalhos sem sobreposição)
5. Complete Phase 5: User Story 3 (truncamento)
6. Complete Phase 6: User Story 5 (layout e alinhamento)
7. Complete Phase 7: User Story 4 (omissão de datas)
8. Complete Phase 8: Processamento em lotes
9. Complete Phase 9: Tratamento de erros
10. Complete Phase 10: Polish e validações finais

### TDD Workflow

1. **RED**: Escrever testes para cada user story - devem falhar inicialmente
2. **GREEN**: Implementar funcionalidade para fazer testes passarem
3. **REFACTOR**: Se necessário, melhorar código mantendo testes passando
4. Validar com Phase 10

### Single Developer Strategy

1. Setup (Phase 1) - rápido
2. User Story 1 (Phase 3) - MVP mínimo
   - Escrever todos os testes (T004-T006) - garantir que falham
   - Implementar orientação paisagem (T007-T008) - verificar testes passando
3. User Story 2 (Phase 4) - cabeçalhos sem sobreposição
4. User Story 3 (Phase 5) - truncamento
5. User Story 5 (Phase 6) - layout e alinhamento
6. User Story 4 (Phase 7) - omissão de datas
7. Processamento em lotes (Phase 8)
8. Tratamento de erros (Phase 9)
9. Polish (Phase 10)

---

## Notes

- **[P]** tasks = arquivos diferentes ou linhas diferentes no mesmo arquivo, sem dependências
- Seguir TDD rigorosamente: testes ANTES da implementação
- Commitar após cada tarefa ou grupo lógico
- Validar em cada checkpoint
- Evitar: tarefas vagas, conflitos no mesmo arquivo sem coordenação, quebrar funcionalidades existentes

---

## Summary

- **Total Tasks**: 62
- **Setup Tasks**: 3 (T001-T003)
- **Foundational Tasks**: 0 (N/A)
- **User Story 1 Tasks**: 5 (T004-T008) - MVP
- **User Story 2 Tasks**: 5 (T009-T013)
- **User Story 3 Tasks**: 6 (T014-T019)
- **User Story 5 Tasks**: 12 (T020-T031)
- **User Story 4 Tasks**: 11 (T032-T042)
- **Processamento em Lotes Tasks**: 7 (T043-T049)
- **Tratamento de Erros Tasks**: 5 (T050-T054)
- **Polish Tasks**: 8 (T055-T062)
- **Parallel Opportunities**: 
  - Phase 1: T002 e T003 podem rodar em paralelo
  - Todas as fases de testes têm oportunidades de paralelização
  - Phase 10: T055-T058 podem rodar em paralelo
- **Independent Test Criteria**: Cada user story tem critério de teste independente definido
- **Suggested MVP Scope**: Phase 1 + Phase 3 (User Story 1 - orientação paisagem)
- **Format Validation**: ✅ Todas as tarefas seguem o formato `- [ ] TXXX [P?] [Story?] Description with file path`
