<!--
Sync Impact Report:
Version change: 1.0.0 → 1.1.0 (MINOR - adição de novos princípios)
Principles modified:
  - II. API RESTful → II. API RESTful Nível 3 (atualizado para Richardson Maturity Model nível 3)
Principles added:
  - III. Domain Driven Design (DDD)
  - IV. SOLID
Principles renumbered:
  - III. Arquitetura em Camadas → V. Arquitetura em Camadas
  - IV. Documentação → VI. Documentação
  - V. Simplicidade (YAGNI) → VII. Simplicidade (YAGNI)
Sections modified:
  - Desenvolvimento e Workflow: Estrutura de pacotes atualizada para refletir DDD
Templates requiring updates:
  ✅ plan-template.md - Constitution Check section exists and aligns
  ✅ spec-template.md - No changes needed
  ✅ tasks-template.md - No changes needed
  ✅ agent-file-template.md - No changes needed
  ✅ checklist-template.md - No changes needed
Follow-up TODOs: None
-->

# Spring Boot Products API Constitution

## Core Principles

### I. Test-First (TDD) (NON-NEGOTIABLE)

TDD obrigatório: Testes escritos → Aprovados pelo usuário → Testes falham → Então implementar. Ciclo Red-Green-Refactor estritamente aplicado. Todos os endpoints, serviços e componentes críticos DEVEM ter testes unitários e de integração antes da implementação. Testes servem como documentação viva e garantem qualidade durante o aprendizado.

**Rationale**: Em projetos de aprendizado, TDD ajuda a entender o comportamento esperado antes de implementar, reduz erros e cria confiança nas mudanças.

### II. API RESTful Nível 3

A API DEVE seguir padrões REST nível 3 do Richardson Maturity Model: uso correto de verbos HTTP (GET, POST, PUT, DELETE, PATCH), recursos nomeados de forma clara, códigos de status HTTP apropriados, respostas JSON consistentes, e uso de HATEOAS (Hypermedia as the Engine of Application State). Endpoints DEVEM seguir convenções RESTful para recursos (ex: `/api/produtos`, `/api/produtos/{id}`) e incluir links relacionados nas respostas para permitir navegação dinâmica da API.

**Rationale**: REST nível 3 (HATEOAS) permite que clientes descubram recursos e ações disponíveis dinamicamente, reduzindo acoplamento e facilitando evolução da API.

### III. Domain Driven Design (DDD)

O projeto DEVE seguir princípios de Domain Driven Design: modelagem centrada no domínio de negócio, identificação de agregados e entidades, uso de value objects, domain services para lógica de negócio complexa, e repositórios como abstrações de persistência. O domínio (domain layer) DEVE ser independente de frameworks e infraestrutura. Bounded contexts DEVEM ser identificados e respeitados.

**Rationale**: DDD ajuda a criar software que reflete o domínio de negócio, facilitando comunicação entre desenvolvedores e especialistas do domínio, e resultando em código mais expressivo e manutenível.

### IV. SOLID

Todos os componentes DEVEM seguir os princípios SOLID:
- **S**ingle Responsibility: Cada classe tem uma única responsabilidade
- **O**pen/Closed: Aberto para extensão, fechado para modificação
- **L**iskov Substitution: Subtipos devem ser substituíveis por seus tipos base
- **I**nterface Segregation: Interfaces específicas ao invés de interfaces genéricas
- **D**ependency Inversion: Depender de abstrações, não de implementações concretas

**Rationale**: SOLID garante código flexível, testável e manutenível, reduzindo acoplamento e aumentando coesão.

### V. Arquitetura em Camadas

O projeto DEVE seguir arquitetura em camadas alinhada com DDD: Controllers (REST/Application), Services (Application Services e Domain Services), Repositories (acesso a dados), e Domain Models (entidades e value objects). Separação clara de responsabilidades entre camadas. Controllers não devem conter lógica de negócio; Application Services coordenam casos de uso; Domain Services contêm lógica de negócio do domínio.

**Rationale**: Arquitetura em camadas integrada com DDD é fundamental no Spring Boot e facilita testabilidade, manutenção e escalabilidade, mantendo o domínio isolado de detalhes técnicos.

### VI. Documentação

Código DEVE ser documentado com JavaDoc em classes públicas e métodos importantes. API DEVE ter documentação OpenAPI/Swagger. README DEVE conter instruções de setup, execução e uso da API. Commits DEVEM ter mensagens descritivas.

**Rationale**: Documentação é essencial para aprendizado e permite revisão e compreensão futura do código.

### VII. Simplicidade (YAGNI)

Começar simples, aplicar princípios YAGNI (You Aren't Gonna Need It). Não adicionar complexidade desnecessária. Evitar over-engineering. Implementar apenas o necessário para o CRUD de produtos funcionar corretamente.

**Rationale**: Em projetos de aprendizado, simplicidade permite focar nos conceitos fundamentais sem se perder em abstrações prematuras.

## Tecnologia e Stack

**Linguagem**: Java 21 (LTS)

**Framework**: Spring Boot (versão mais recente estável)

**Build Tool**: Maven ou Gradle (conforme preferência do projeto)

**Banco de Dados**: H2 (desenvolvimento/testes) ou PostgreSQL (produção)

**Testes**: JUnit 5, Mockito, Spring Boot Test

**Documentação API**: SpringDoc OpenAPI (Swagger)

**Validação**: Bean Validation (Jakarta Validation)

## Desenvolvimento e Workflow

**Versionamento**: Git com commits descritivos seguindo convenções (ex: `feat:`, `fix:`, `docs:`)

**Code Review**: Auto-revisão antes de commits, verificando conformidade com princípios

**Testes**: Executar todos os testes antes de commits (`mvn test` ou `./gradlew test`)

**Estrutura de Pacotes**: Seguir convenções Spring Boot com DDD:
- `com.example.produtos.domain` - Camada de domínio (agregados, entidades, value objects, domain services)
  - `com.example.produtos.domain.produto` - Agregado Produto
  - `com.example.produtos.domain.produto.model` - Entidades e value objects
  - `com.example.produtos.domain.produto.service` - Domain services
  - `com.example.produtos.domain.produto.repository` - Interfaces de repositório (domain)
- `com.example.produtos.application` - Camada de aplicação (use cases, DTOs, application services)
  - `com.example.produtos.application.service` - Application services
  - `com.example.produtos.application.dto` - DTOs para transferência de dados
- `com.example.produtos.infrastructure` - Camada de infraestrutura (implementações técnicas)
  - `com.example.produtos.infrastructure.persistence` - Implementações de repositórios
  - `com.example.produtos.infrastructure.web` - Controllers REST
  - `com.example.produtos.infrastructure.config` - Configurações
- `com.example.produtos.shared` - Componentes compartilhados
  - `com.example.produtos.shared.exception` - Classes de exceção customizadas

## Governance

Esta constituição supera todas as outras práticas do projeto. Alterações requerem documentação, justificativa e atualização desta constituição com incremento de versão apropriado.

**Procedimento de Emenda**: Alterações devem ser documentadas no Sync Impact Report no topo deste arquivo, com versão incrementada conforme semântica (MAJOR.MINOR.PATCH).

**Política de Versão**: 
- MAJOR: Remoção ou redefinição incompatível de princípios
- MINOR: Adição de novo princípio ou seção
- PATCH: Clarificações, correções de texto, refinamentos não-semânticos

**Revisão de Conformidade**: Todos os PRs e commits devem verificar conformidade com os princípios. Complexidade adicional deve ser justificada. Usar templates em `.specify/templates/` para guiar desenvolvimento de features.

**Version**: 1.1.0 | **Ratified**: 2026-01-27 | **Last Amended**: 2026-01-27
