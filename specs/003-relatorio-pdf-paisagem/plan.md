# Implementation Plan: Ajuste de Layout do Relatório PDF em Paisagem

**Branch**: `003-relatorio-pdf-paisagem` | **Date**: 2026-01-29 | **Spec**: `/specs/003-relatorio-pdf-paisagem/spec.md`
**Input**: Feature specification from `/specs/003-relatorio-pdf-paisagem/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/commands/plan.md` for the execution workflow.

## Summary

Esta feature ajusta o layout do relatório PDF para orientação paisagem, garantindo que cabeçalhos não sejam sobrepostos e dados sejam truncados adequadamente quando necessário. A implementação modifica o `PdfGenerator.java` existente para:

- Gerar PDFs em orientação paisagem (largura maior que altura)
- Omitir colunas ID e "Ativo" do relatório
- Truncar dados com sufixo "..." quando excedem largura disponível
- Alinhar cabeçalhos e dados (texto à esquerda, numéricos à direita)
- Omitir campos de data condicionalmente quando necessário para melhorar layout
- Processar em lotes/páginas quando há mais de 10.000 produtos
- Retornar erro HTTP 500 com mensagem descritiva em caso de falha na geração

## Technical Context

**Language/Version**: Java 21 (LTS)  
**Primary Dependencies**: Spring Boot 3.2.0, Apache PDFBox 3.0.6, Spring Data JPA, H2 Database  
**Storage**: H2 Database (desenvolvimento/testes), PostgreSQL (produção)  
**Testing**: JUnit 5, Mockito, Spring Boot Test, AssertJ  
**Target Platform**: JVM (Java Virtual Machine) - servidor Linux/Windows/Mac  
**Project Type**: Web application (Spring Boot REST API)  
**Performance Goals**: Geração de PDF dentro de 30 segundos para até 10.000 produtos por página (NFR-001)  
**Constraints**: Manter compatibilidade com endpoints existentes, garantir que colunas não ultrapassem limites da página em paisagem, tamanho de arquivo não mais que 20% maior que retrato (NFR-002)  
**Scale/Scope**: API REST para gerenciamento de produtos, suporta até 10.000 produtos por página, processamento em lotes para relatórios maiores

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

### I. Test-First (TDD) ✅
- **Status**: PASS
- **Rationale**: A feature modifica código existente (`PdfGenerator.java`) que já possui testes (`PdfGeneratorTest.java`). Novos testes serão escritos antes da implementação para validar orientação paisagem, truncamento, alinhamento e omissão de datas.

### II. API RESTful Nível 3 ✅
- **Status**: PASS
- **Rationale**: Esta feature não altera endpoints da API. Apenas modifica a geração do PDF, mantendo a mesma interface REST existente.

### III. Domain Driven Design (DDD) ✅
- **Status**: PASS
- **Rationale**: A modificação está na camada de infraestrutura (`shared/util/PdfGenerator.java`), que é apropriada para utilitários de geração de PDF. Não afeta a camada de domínio.

### IV. SOLID ✅
- **Status**: PASS
- **Rationale**: As mudanças são localizadas no `PdfGenerator`, mantendo responsabilidade única. O ajuste de layout é uma extensão natural da funcionalidade existente.

### V. Arquitetura em Camadas ✅
- **Status**: PASS
- **Rationale**: Modificações estão na camada de infraestrutura (`shared/util`), mantendo separação de responsabilidades. Não há impacto em controllers, services ou domain models.

### VI. Documentação ✅
- **Status**: PASS
- **Rationale**: Código existente já possui JavaDoc. Novas funcionalidades serão documentadas seguindo o mesmo padrão.

### VII. Simplicidade (YAGNI) ✅
- **Status**: PASS
- **Rationale**: Implementação modifica código existente sem introduzir complexidade desnecessária. Mantém foco nos requisitos específicos de layout.

## Project Structure

### Documentation (this feature)

```text
specs/[###-feature]/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/           # Phase 1 output (/speckit.plan command)
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)

```text
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── example/
│   │           └── produtos/
│   │               ├── application/          # Application layer (use cases, DTOs)
│   │               │   ├── dto/
│   │               │   └── service/
│   │               ├── domain/              # Domain layer (entities, repositories interfaces)
│   │               │   ├── produto/
│   │               │   └── relatorio/
│   │               ├── infrastructure/      # Infrastructure layer (implementations)
│   │               │   ├── config/
│   │               │   ├── persistence/
│   │               │   └── web/
│   │               ├── shared/               # Shared utilities
│   │               │   ├── exception/
│   │               │   └── util/             # PdfGenerator.java (modificado nesta feature)
│   │               └── ProdutosApplication.java
│   └── resources/
│       └── application.yml
└── test/
    ├── java/
    │   └── com/
    │       └── example/
    │           └── produtos/
    │               ├── application/
    │               ├── domain/
    │               ├── integration/
    │               └── shared/
    │                   └── util/             # PdfGeneratorTest.java (modificado nesta feature)
    └── resources/
        └── application-test.yml
```

**Structure Decision**: Projeto Spring Boot seguindo arquitetura em camadas com DDD. A modificação principal está em `src/main/java/com/example/produtos/shared/util/PdfGenerator.java` e seus testes correspondentes em `src/test/java/com/example/produtos/shared/util/PdfGeneratorTest.java`.

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

Nenhuma violação da constituição detectada. Todas as mudanças estão alinhadas com os princípios estabelecidos.

---

## Phase 0: Research - Complete ✅

**Artefato Gerado**: `research.md`

**Decisões Técnicas**:
1. Orientação paisagem com `PDRectangle.A4.rotate()`
2. Cálculo preciso de largura de texto para truncamento
3. Alinhamento usando coordenadas X calculadas
4. Omissão condicional de datas baseada em cálculo de larguras
5. Processamento em lotes de até 10.000 produtos
6. Formato brasileiro de data (DD/MM/YYYY HH:mm)
7. Tratamento de erros com HTTP 500

**Status**: ✅ Todas as decisões técnicas foram tomadas e documentadas.

---

## Phase 1: Design & Contracts - Complete ✅

**Artefatos Gerados**:
- `data-model.md` ✅
- `contracts/README.md` ✅
- `quickstart.md` ✅

### Data Model
- Entidades documentadas (Relatório PDF, Produto)
- Regras de layout especificadas
- Constraints e validações definidas
- Formato de dados especificado

### API Contracts
- Nenhuma mudança de contrato necessária
- Endpoint mantém compatibilidade backward
- Tratamento de erros documentado

### Quickstart
- Instruções passo a passo de implementação
- Ordem recomendada seguindo TDD
- Validação final especificada

**Status**: ✅ Todos os artefatos de design foram gerados.

---

## Constitution Check (Post-Design)

*Re-avaliação após Phase 1 design.*

### I. Test-First (TDD) ✅
- **Status**: PASS
- **Rationale**: Quickstart especifica ordem TDD (testes primeiro, implementação depois, refatoração). Todos os artefatos de design incluem seções de teste.

### II. API RESTful Nível 3 ✅
- **Status**: PASS
- **Rationale**: Nenhuma mudança de API. Endpoints mantêm compatibilidade.

### III. Domain Driven Design (DDD) ✅
- **Status**: PASS
- **Rationale**: Modificações limitadas à camada de infraestrutura. Domínio não afetado.

### IV. SOLID ✅
- **Status**: PASS
- **Rationale**: Mudanças mantêm responsabilidade única. Métodos auxiliares propostos seguem princípios SOLID.

### V. Arquitetura em Camadas ✅
- **Status**: PASS
- **Rationale**: Modificações na camada `shared/util`, mantendo separação de responsabilidades.

### VI. Documentação ✅
- **Status**: PASS
- **Rationale**: Quickstart especifica atualização de JavaDoc. Artefatos de design documentados.

### VII. Simplicidade (YAGNI) ✅
- **Status**: PASS
- **Rationale**: Implementação modifica código existente sem adicionar complexidade desnecessária.

**Status Final**: ✅ Todos os gates passaram. Pronto para Phase 2 (Tasks).
