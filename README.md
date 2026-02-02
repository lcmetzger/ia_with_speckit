# API CRUD de Produtos

API RESTful nível 3 (HATEOAS) para gerenciamento de produtos desenvolvida com Spring Boot e Java 21.

## Motivação

Este projeto é um estudo conduzido por conta própria para evoluir nos estudos do MBA em Engenharia de Software com Aplicação de IA, utilizando Java e Spring Boot como tecnologias base para explorar conceitos práticos de desenvolvimento de APIs RESTful. Como desenvolvedor sênior, busco aplicar boas práticas de arquitetura de software, padrões de design e princípios SOLID em um contexto real, enquanto aprofundo meu conhecimento sobre as capacidades e aplicações da IA no desenvolvimento de software moderno. O estudo também aborda padrões de comunicação síncrona e assíncrona, especialmente no contexto de geração de relatórios, explorando como diferentes estratégias de processamento podem ser aplicadas conforme a natureza e complexidade das operações. Para validar essa abordagem, este projeto utiliza o [Spec Kit](https://github.com/github/spec-kit) através do processo de Spec-Driven Development, combinando geração assistida por IA com revisão e validação humanas para garantir que as implementações atendam aos padrões de qualidade e requisitos técnicos estabelecidos, resultando em código de produção com maior confiabilidade e alinhamento com as necessidades do projeto.

## Características

- **REST Nível 3**: Implementação completa de HATEOAS para navegação dinâmica da API
- **Domain Driven Design (DDD)**: Arquitetura em camadas com separação clara de responsabilidades
- **SOLID**: Princípios aplicados em toda a arquitetura
- **TDD**: Desenvolvimento orientado por testes
- **UUID v7**: Chaves primárias ordenáveis por tempo para sistemas distribuídos
- **Relatórios Assíncronos**: Geração de relatórios em CSV e PDF de forma assíncrona
- **Aumento de Preços em Massa**: Operação para aplicar aumento percentual em todos os produtos
- **Stack**:
  - **Linguagem**: Java 21
  - **Framework**: Spring Boot 3.2.0 (Web, Data JPA, HATEOAS, Validation)
  - **Banco de dados**: PostgreSQL (produção/desenvolvimento); H2 em memória apenas para testes
  - **Documentação da API**: SpringDoc OpenAPI (Swagger)
  - **Utilitários**: UUID Creator, Apache Commons CSV, Apache PDFBox, Jackson
  - **Testes**: JUnit 5, Mockito, AssertJ (H2 in-memory no perfil `test`)
  - **Build**: Maven
  - **Containers**: Docker, Docker Compose (PostgreSQL 16 + API)

## Pré-requisitos

- Java 21 (LTS)
- Maven 3.8+
- **PostgreSQL 16** (para execução local) ou **Docker e Docker Compose** (para execução com containers)
- Postman (opcional, para usar a collection)

## Como Executar a API

### Opção 1: Executar diretamente com Maven

Requer PostgreSQL em `localhost:5432` com banco `produtosdb` e usuário/senha `produtos`/`produtos` (ou subir só o Postgres via Docker: `docker compose up -d postgres`).

```bash
# Compilar e executar
mvn spring-boot:run
```

### Opção 2: Executar JAR compilado

Requer PostgreSQL acessível (mesmo usuário/banco acima).

```bash
# Compilar o projeto
mvn clean package

# Executar o JAR gerado
java -jar target/produtos-api-1.0.0-SNAPSHOT.jar
```

### Opção 3: Executar com Docker (recomendado)

O Docker Compose sobe **PostgreSQL 16** e a **API**. A API só inicia após o Postgres estar saudável (`depends_on` + healthcheck). Os diretórios `images/` e `reports/` são mapeados como volumes; o banco persiste no volume nomeado `postgres-data`.

#### Execução Rápida com Docker Compose

```bash
# Construir e executar (PostgreSQL + API)
docker compose up --build

# Executar em background
docker compose up -d --build

# Ver logs da API
docker compose logs -f produtos-api

# Ver logs do Postgres
docker compose logs -f postgres

# Parar os containers
docker compose down

# Parar e remover volumes (apaga dados do banco)
docker compose down -v
```

#### Executar apenas o PostgreSQL (API local)

```bash
# Subir só o Postgres
docker compose up -d postgres

# Rodar a API na máquina (usa localhost:5432)
mvn spring-boot:run
```

#### Build manual da imagem da API

A API precisa de variáveis de ambiente ou perfil `docker` apontando para o Postgres. Use o Compose para subir tudo; para apenas buildar a imagem:

```bash
docker build -t produtos-api:latest .
```

#### Gerenciamento de Dados (PostgreSQL)

```bash
# Listar volumes
docker volume ls

# Acessar o PostgreSQL via linha de comando
docker compose exec postgres psql -U produtos -d produtosdb -c "\dt"

# Backup do banco (dump)
docker compose exec postgres pg_dump -U produtos produtosdb > backup.sql

# Restaurar (exemplo)
docker compose exec -T postgres psql -U produtos -d produtosdb < backup.sql

# Remover tudo incluindo volumes
docker compose down -v
```

#### Por que usar Docker?

- **PostgreSQL em container**: Banco pronto, sem instalação local; mesma versão para todos
- **Ordem de subida**: API só sobe quando o Postgres está pronto (healthcheck)
- **Persistência**: Volume `postgres-data` para o banco; `./images` e `./reports` para arquivos
- **Isolamento e portabilidade**: Ambiente reproduzível em qualquer máquina
- **Segurança**: API como usuário não-root; rede isolada entre serviços

#### Estrutura de Arquivos Docker

```
.
├── Dockerfile              # Build multi-stage da API (sem banco embutido)
├── docker-compose.yml      # Serviços: postgres + produtos-api
├── .dockerignore           # Arquivos ignorados no build
└── src/main/resources/
    └── application-docker.yml   # Perfil docker: datasource postgres:5432, paths /app/...
```

**Pontos importantes:**
- **Dois serviços**: `postgres` (porta 5432) e `produtos-api` (porta 8080)
- **Healthcheck do Postgres**: `pg_isready`; a API usa `depends_on: postgres, condition: service_healthy`
- **Dockerfile**: Multi-stage, usuário não-root, healthcheck HTTP na API

> 💡 **Dica**: Para troubleshooting específico do Docker, consulte a seção [Troubleshooting](#troubleshooting) abaixo.

A API estará disponível em: **http://localhost:8080**

### Configuração (perfis)

| Perfil | Arquivo | Uso |
|--------|---------|-----|
| **default** | `application.yml` | Execução local: PostgreSQL em `localhost:5432`, diretórios `reports/` e `images/` relativos ao projeto |
| **docker** | `application-docker.yml` | Docker Compose: datasource `postgres:5432`, diretórios `/app/reports` e `/app/images` |
| **test** | `application-test.yml` (em `src/test/resources`) | Testes: H2 em memória, `ddl-auto: create-drop` |

O perfil é ativado por `SPRING_PROFILES_ACTIVE` (no Docker Compose está `docker`) ou pelo contexto de teste.

## Acessar Recursos

- **API Base**: http://localhost:8080/api
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs (JSON)**: http://localhost:8080/v3/api-docs
- **PostgreSQL** (linha de comando):
  - **Com Docker**: `docker compose exec postgres psql -U produtos -d produtosdb`
  - **Local**: `psql -h localhost -p 5432 -U produtos -d produtosdb` (senha: `produtos`)
  - Exemplos: `\dt` (tabelas), `SELECT * FROM produto LIMIT 5;`

## Como Executar os Testes

### Executar todos os testes

```bash
# Executar todos os testes unitários e de integração
mvn test
```

### Executar testes específicos

```bash
# Executar apenas testes unitários
mvn test -Dtest=*Test

# Executar apenas testes de integração
mvn test -Dtest=*IntegrationTest

# Executar um teste específico
mvn test -Dtest=ProdutoApplicationServiceTest

# Executar testes de performance
mvn test -Dtest=*PerformanceTest
```

### Executar testes com cobertura

```bash
# Se JaCoCo estiver configurado
mvn clean test jacoco:report

# Relatório será gerado em: target/site/jacoco/index.html
```

### Executar testes em modo verbose

```bash
# Ver logs detalhados dos testes
mvn test -X
```

## Documentação dos Endpoints

### Base URL
```
http://localhost:8080/api
```

### Endpoints de Produtos

#### 1. Criar Produto
**POST** `/api/produtos`

Cria um novo produto no sistema.

**Request Body:**
```json
{
  "nome": "Notebook Dell",
  "descricao": "Notebook Dell Inspiron 15",
  "preco": 3499.99,
  "quantidadeEstoque": 10
}
```

**Response:** `201 Created`
```json
{
  "id": "019bffde-cd53-7343-aacd-d218feed4544",
  "nome": "Notebook Dell",
  "descricao": "Notebook Dell Inspiron 15",
  "preco": 3499.99,
  "quantidadeEstoque": 10,
  "ativo": true,
  "dataCriacao": "2026-01-28T10:00:00",
  "dataAtualizacao": "2026-01-28T10:00:00",
  "_links": {
    "self": {"href": "http://localhost:8080/api/produtos/019bffde-cd53-7343-aacd-d218feed4544"},
    "update": {"href": "http://localhost:8080/api/produtos/019bffde-cd53-7343-aacd-d218feed4544"},
    "delete": {"href": "http://localhost:8080/api/produtos/019bffde-cd53-7343-aacd-d218feed4544"}
  }
}
```

**Validações:**
- `nome`: obrigatório, mínimo 3 caracteres, único no sistema
- `preco`: obrigatório, deve ser maior que zero
- `quantidadeEstoque`: obrigatório, deve ser >= 0

#### 2. Listar Produtos
**GET** `/api/produtos`

Lista produtos com paginação e filtros.

**Query Parameters:**
- `page` (opcional): número da página (padrão: 0)
- `size` (opcional): tamanho da página (padrão: 20, máximo: 20)
- `ativo` (opcional): filtrar por status (true/false)

**Exemplos:**
```bash
# Listar primeira página (padrão: apenas produtos ativos)
GET /api/produtos

# Listar segunda página com 20 itens
GET /api/produtos?page=1&size=20

# Listar apenas produtos ativos
GET /api/produtos?ativo=true

# Listar apenas produtos inativos
GET /api/produtos?ativo=false
```

**Response:** `200 OK`
```json
{
  "_embedded": {
    "produtoResponseList": [
      {
        "id": "...",
        "nome": "...",
        ...
      }
    ]
  },
  "_links": {
    "self": {"href": "http://localhost:8080/api/produtos?page=0&size=20"},
    "first": {"href": "http://localhost:8080/api/produtos?page=0&size=20"},
    "last": {"href": "http://localhost:8080/api/produtos?page=X&size=20"}
  },
  "page": {
    "size": 20,
    "totalElements": 50,
    "totalPages": 3,
    "number": 0
  }
}
```

#### 3. Buscar Produto por ID
**GET** `/api/produtos/{id}`

Busca um produto específico pelo UUID.

**Path Parameters:**
- `id`: UUID do produto

**Response:** `200 OK` (mesmo formato do POST)

**Erros:**
- `404 Not Found`: Produto não encontrado

#### 4. Atualizar Produto Completo
**PUT** `/api/produtos/{id}`

Atualiza todos os campos de um produto.

**Request Body:**
```json
{
  "nome": "Notebook Dell Atualizado",
  "descricao": "Descrição atualizada",
  "preco": 3299.99,
  "quantidadeEstoque": 5
}
```

**Response:** `200 OK` (mesmo formato do POST)

**Erros:**
- `404 Not Found`: Produto não encontrado
- `409 Conflict`: Nome já existe em outro produto

#### 5. Atualizar Produto Parcialmente
**PATCH** `/api/produtos/{id}`

Atualiza apenas os campos fornecidos.

**Request Body:**
```json
{
  "preco": 3199.99,
  "quantidadeEstoque": 8
}
```

**Response:** `200 OK` (mesmo formato do POST)

**Erros:**
- `404 Not Found`: Produto não encontrado

#### 6. Desativar Produto (Soft Delete)
**DELETE** `/api/produtos/{id}`

Desativa um produto (soft delete).

**Response:** `204 No Content`

**Erros:**
- `404 Not Found`: Produto não encontrado

#### 7. Aplicar Aumento de Preços em Massa
**POST** `/api/produtos/aumento-precos`

Aplica um aumento percentual em todos os produtos do sistema.

**Request Body:**
```json
{
  "percentual": 10.5
}
```

**Response:** `200 OK`
```json
{
  "totalProdutosAtualizados": 150,
  "percentualAplicado": 10.5,
  "mensagem": "Aumento de 10.5% aplicado em 150 produtos com sucesso"
}
```

**Validações:**
- `percentual`: obrigatório, deve ser maior que zero

#### 8. Upload de Imagem do Produto
**POST** `/api/produtos/{id}/imagem`

Faz upload de uma imagem para o produto.

**Content-Type:** `multipart/form-data`

**Form Data:**
- `file`: arquivo de imagem (JPEG ou PNG, máximo 5MB)

**Response:** `200 OK`
```json
{
  "mensagem": "Imagem enviada com sucesso",
  "caminhoArquivo": "images/019bffde-cd53-7343-aacd-d218feed4544.jpg"
}
```

**Erros:**
- `400 Bad Request`: Formato não suportado ou arquivo muito grande
- `404 Not Found`: Produto não encontrado

#### 9. Download de Imagem do Produto
**GET** `/api/produtos/{id}/imagem`

Baixa a imagem associada ao produto.

**Response:** `200 OK` (imagem como stream)

**Erros:**
- `404 Not Found`: Produto não encontrado ou imagem não existe

### Endpoints de Relatórios

#### 1. Solicitar Geração de Relatório
**POST** `/api/produtos/relatorios`

Solicita a geração de um relatório de produtos em formato CSV ou PDF. A operação é assíncrona.

**Query Parameters:**
- `formato` (opcional): formato do relatório (`csv` ou `pdf`, case-insensitive, padrão: `csv`)

**Request Body:**
```json
{
  "ativo": true
}
```

**Exemplos:**
```bash
# Solicitar relatório CSV (padrão)
POST /api/produtos/relatorios

# Solicitar relatório PDF
POST /api/produtos/relatorios?formato=pdf

# Solicitar relatório CSV apenas de produtos ativos
POST /api/produtos/relatorios
{
  "ativo": true
}

# Solicitar relatório de todos os produtos (sem filtro)
POST /api/produtos/relatorios
{}
```

**Response:** `202 Accepted`
```json
{
  "id": "019bffde-cd53-7343-aacd-d218feed4544",
  "status": "PENDENTE",
  "formato": "CSV",
  "filtroAtivo": true,
  "dataSolicitacao": "2026-01-28T10:00:00",
  "_links": {
    "self": {"href": "http://localhost:8080/api/produtos/relatorios/019bffde-cd53-7343-aacd-d218feed4544"},
    "status": {"href": "http://localhost:8080/api/produtos/relatorios/019bffde-cd53-7343-aacd-d218feed4544/status"}
  }
}
```

**Status possíveis:**
- `PENDENTE`: Relatório aguardando processamento
- `PROCESSANDO`: Relatório sendo gerado
- `PRONTO`: Relatório disponível para download
- `ERRO`: Erro ao gerar relatório
- `EXPIRADO`: Relatório expirado (após 24 horas)

**Erros:**
- `400 Bad Request`: Formato inválido (apenas `csv` ou `pdf` são aceitos)

#### 2. Verificar Status do Relatório
**GET** `/api/produtos/relatorios/{id}/status`

Verifica o status atual de um relatório.

**Response:** `200 OK`
```json
{
  "id": "019bffde-cd53-7343-aacd-d218feed4544",
  "status": "PRONTO",
  "formato": "CSV",
  "filtroAtivo": true,
  "dataSolicitacao": "2026-01-28T10:00:00",
  "dataConclusao": "2026-01-28T10:00:05",
  "dataExpiracao": "2026-01-29T10:00:00",
  "_links": {
    "self": {"href": "http://localhost:8080/api/produtos/relatorios/019bffde-cd53-7343-aacd-d218feed4544"},
    "download": {"href": "http://localhost:8080/api/produtos/relatorios/019bffde-cd53-7343-aacd-d218feed4544/download"}
  }
}
```

**Erros:**
- `404 Not Found`: Relatório não encontrado

#### 3. Download do Relatório
**GET** `/api/produtos/relatorios/{id}/download`

Baixa o arquivo do relatório gerado (CSV ou PDF).

**Response:** `200 OK` (arquivo como stream)
- **Content-Type:** `text/csv` ou `application/pdf`
- **Content-Disposition:** `attachment; filename="relatorio-produtos-{id}.csv"`

**Erros:**
- `404 Not Found`: Relatório não encontrado ou não está pronto
- `410 Gone`: Relatório expirado

## Usando a Collection do Postman

### Importar a Collection

1. Abra o Postman
2. Clique em **Import** (canto superior esquerdo)
3. Selecione o arquivo `postman/Produtos-API.postman_collection.json`
4. Selecione o arquivo `postman/Produtos-API-Environment.postman_environment.json`
5. Clique em **Import**

### Configurar o Environment

1. No Postman, selecione o environment **Produtos-API-Environment**
2. Verifique que a variável `baseUrl` está configurada como `http://localhost:8080`
3. Se necessário, ajuste a URL base conforme seu ambiente

### Variáveis da Collection

A collection utiliza as seguintes variáveis:

- `{{baseUrl}}`: URL base da API (padrão: `http://localhost:8080`)
- `{{produtoId}}`: ID do produto criado (atualizado automaticamente após criar um produto)

### Fluxo Recomendado de Testes

1. **Criar Produto**: Execute a requisição "Criar Produto"
   - O `produtoId` será salvo automaticamente nas variáveis da collection

2. **Listar Produtos**: Execute "Listar Produtos" para ver todos os produtos

3. **Buscar Produto por ID**: Execute "Buscar Produto por ID"
   - Usa automaticamente o `produtoId` salvo

4. **Atualizar Produto**: Execute "Atualizar Produto Completo" ou "Atualizar Produto Parcialmente"

5. **Aplicar Aumento de Preços**: Execute "Aplicar Aumento de Preços em Massa"

6. **Solicitar Relatório**: Execute "Solicitar Relatório CSV" ou "Solicitar Relatório PDF"
   - Anote o `id` do relatório retornado

7. **Verificar Status**: Execute "Verificar Status do Relatório" com o ID do relatório

8. **Download do Relatório**: Execute "Download do Relatório" quando o status estiver `PRONTO`

9. **Desativar Produto**: Execute "Desativar Produto" para finalizar

### Estrutura da Collection

A collection está organizada em pastas:

- **Produtos**: Operações CRUD de produtos
  - Criar Produto
  - Listar Produtos
  - Buscar Produto por ID
  - Atualizar Produto Completo
  - Atualizar Produto Parcialmente
  - Desativar Produto
  - Aplicar Aumento de Preços em Massa
  - Upload de Imagem
  - Download de Imagem

- **Relatórios**: Operações com relatórios
  - Solicitar Relatório CSV
  - Solicitar Relatório PDF
  - Verificar Status do Relatório
  - Download do Relatório

## Exemplos de Uso com cURL

### Criar Produto

```bash
curl -X POST http://localhost:8080/api/produtos \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Notebook Dell",
    "descricao": "Notebook Dell Inspiron 15",
    "preco": 3499.99,
    "quantidadeEstoque": 10
  }'
```

### Listar Produtos

```bash
# Listar produtos com paginação
curl http://localhost:8080/api/produtos?page=0&size=20

# Filtrar apenas produtos ativos
curl http://localhost:8080/api/produtos?ativo=true

# Filtrar produtos inativos
curl http://localhost:8080/api/produtos?ativo=false
```

### Buscar Produto por ID

```bash
curl http://localhost:8080/api/produtos/019bffde-cd53-7343-aacd-d218feed4544
```

### Atualizar Produto Completo

```bash
curl -X PUT http://localhost:8080/api/produtos/019bffde-cd53-7343-aacd-d218feed4544 \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Notebook Dell Atualizado",
    "descricao": "Descrição atualizada",
    "preco": 3299.99,
    "quantidadeEstoque": 5
  }'
```

### Atualização Parcial

```bash
curl -X PATCH http://localhost:8080/api/produtos/019bffde-cd53-7343-aacd-d218feed4544 \
  -H "Content-Type: application/json" \
  -d '{
    "preco": 3199.99,
    "quantidadeEstoque": 8
  }'
```

### Desativar Produto

```bash
curl -X DELETE http://localhost:8080/api/produtos/019bffde-cd53-7343-aacd-d218feed4544
```

### Aplicar Aumento de Preços

```bash
curl -X POST http://localhost:8080/api/produtos/aumento-precos \
  -H "Content-Type: application/json" \
  -d '{
    "percentual": 10.5
  }'
```

### Solicitar Relatório CSV

```bash
curl -X POST "http://localhost:8080/api/produtos/relatorios?formato=csv" \
  -H "Content-Type: application/json" \
  -d '{
    "ativo": true
  }'
```

### Solicitar Relatório PDF

```bash
curl -X POST "http://localhost:8080/api/produtos/relatorios?formato=pdf" \
  -H "Content-Type: application/json" \
  -d '{
    "ativo": true
  }'
```

### Verificar Status do Relatório

```bash
curl http://localhost:8080/api/produtos/relatorios/019bffde-cd53-7343-aacd-d218feed4544/status
```

### Download do Relatório

```bash
curl -O http://localhost:8080/api/produtos/relatorios/019bffde-cd53-7343-aacd-d218feed4544/download
```

## Estrutura do Projeto

```
src/main/java/com/example/produtos/
├── domain/              # Camada de Domínio (DDD)
│   ├── produto/         # Agregado Produto
│   │   ├── model/       # Entidades e Value Objects
│   │   └── repository/  # Interfaces de repositório
│   └── relatorio/       # Agregado Relatório
│       ├── model/       # Entidades e Value Objects
│       └── repository/  # Interfaces de repositório
├── application/         # Camada de Aplicação
│   ├── service/        # Application Services
│   └── dto/            # DTOs para transferência
└── infrastructure/      # Camada de Infraestrutura
    ├── persistence/    # Implementações de repositórios
    ├── web/            # Controllers REST
    │   ├── controller/ # Controllers
    │   ├── config/     # Configurações web
    │   ├── exception/   # Tratamento de exceções
    │   └── filter/     # Filtros HTTP
    └── config/         # Configurações gerais
```

## Validações e Regras de Negócio

### Produtos

- **Nome único**: Não é permitido criar produtos com nomes duplicados
- **Preço positivo**: Preço deve ser maior que zero
- **Estoque não-negativo**: Quantidade de estoque deve ser >= 0
- **Paginação**: Máximo de 20 itens por página
- **Ordenação**: Produtos listados alfabeticamente por nome (A-Z) por padrão
- **Soft Delete**: Produtos são desativados (não removidos fisicamente)

### Relatórios

- **Formato**: Apenas CSV e PDF são suportados
- **Processamento Assíncrono**: Relatórios são gerados de forma assíncrona
- **Expiração**: Relatórios expiram após 24 horas
- **Limpeza Automática**: Relatórios expirados são removidos automaticamente

### Aumento de Preços

- **Percentual positivo**: Deve ser maior que zero
- **Aplicação em massa**: Aplica em todos os produtos (ativos e inativos)
- **Arredondamento**: Preços são arredondados para 2 casas decimais

## Tecnologias Utilizadas

- **Spring Boot 3.2.0**: Framework principal
- **Spring Data JPA**: Persistência de dados
- **Spring HATEOAS**: Implementação de REST nível 3
- **SpringDoc OpenAPI**: Documentação da API (Swagger)
- **PostgreSQL**: Banco de dados (produção e desenvolvimento); driver JDBC gerenciado pelo Spring Boot
- **H2**: Apenas em testes (perfil `test`, banco em memória)
- **UUID Creator**: Geração de UUID v7
- **JUnit 5**: Framework de testes
- **Mockito**: Mocking em testes
- **AssertJ**: Assertions fluentes
- **Apache PDFBox**: Geração de relatórios PDF (orientação paisagem)
- **Apache Commons CSV**: Exportação CSV
- **Jackson**: Processamento JSON

## Troubleshooting

### API não inicia (execução local)

- **PostgreSQL**: Verifique se o Postgres está rodando em `localhost:5432` e se o banco `produtosdb` e o usuário `produtos` existem (ou suba só o Postgres: `docker compose up -d postgres`)
- **Porta 8080**: Verifique se está livre: `lsof -i :8080` (Linux/macOS) ou `netstat -ano | findstr :8080` (Windows)
- **Java/Maven**: `java -version` (21) e `mvn -version`

### Erro ao executar testes

- Os testes usam H2 em memória (perfil `test`); não precisam de PostgreSQL
- Execute `mvn clean test`; evite processos na porta 8080 durante testes que subam o contexto

### Relatório não é gerado

- Verifique se há produtos no banco
- Confira os logs da aplicação; relatórios são assíncronos — aguarde alguns segundos após solicitar

### Erro ao fazer upload de imagem

- Formato: JPEG ou PNG; tamanho máximo 5MB
- Diretório `images` (ou `/app/images` no Docker) deve existir e ter permissão de escrita

### Problemas com Docker

**API ou Postgres não sobem:**
- Logs: `docker compose logs produtos-api` e `docker compose logs postgres`
- Portas em uso: 8080 (API) e 5432 (Postgres)
- Rebuild: `docker compose build --no-cache && docker compose up`

**Dados do banco não persistem:**
- O banco fica no volume nomeado `postgres-data`; não use `docker compose down -v` se quiser manter os dados
- Ver volumes: `docker volume ls`; inspecionar: `docker compose config`

**Consultar o banco dentro do container:**
- `docker compose exec postgres psql -U produtos -d produtosdb -c "\dt"`

## Documentação Adicional

- **Swagger UI**: http://localhost:8080/swagger-ui.html (quando a API estiver rodando)
- **Especificações**: Consulte `specs/` para documentação técnica detalhada
- **Docker**: Arquivos de configuração Docker (`Dockerfile`, `docker-compose.yml`) estão disponíveis na raiz do projeto
- **Referências Docker**: 
  - [Docker Documentation](https://docs.docker.com/)
  - [Docker Compose Documentation](https://docs.docker.com/compose/)
  - [Spring Boot Docker Guide](https://spring.io/guides/gs/spring-boot-docker/)

---

## Análise conclusiva: uso do Spec Kit (Speckit / Specify) para desenvolvimento

Este projeto utilizou um fluxo de **especificação orientada a IA** apoiado nas pastas **`specs/`** e **`.specify/`** e nos comandos **Speckit** do Cursor-agent. 

### O que existe no projeto

**Pasta `specs/`**  
Contém uma pasta por feature, numerada e nomeada:

- **`001-produtos-crud`** – CRUD de produtos e upload/download de imagens  
- **`002-relatorio-produtos-csv`** – Relatório de produtos em CSV e PDF  
- **`003-relatorio-pdf-paisagem`** – Ajuste do PDF para paisagem e layout  

Em cada feature há, em geral:

- **`spec.md`** – Especificação: descrição da feature, **Clarifications** (sessões de perguntas e respostas com o usuário), User Stories priorizadas (P1, P2, …) e Acceptance Scenarios (Given/When/Then).
- **`plan.md`** – Plano técnico.
- **`tasks.md`** – Tarefas derivadas do plano.
- **`checklists/`** – Checklist de requisitos e de aspectos (ex.: imagens, API).
- **`contracts/`** – Contratos em YAML (ex.: OpenAPI, endpoints de relatório, aumento de preço).
- **`data-model.md`**, **`research.md`**, **`quickstart.md`** – Modelo de dados, pesquisa e guia rápido.
- **`ANALYSIS_REPORT.md`** (e em uma delas **`CONSISTENCY_ANALYSIS.md`**) – Relatórios de análise e consistência.

**Pasta `.specify/`**

- **`memory/constitution.md`** – “Constituição” do projeto: princípios obrigatórios (TDD, REST nível 3, DDD, SOLID, camadas, documentação, YAGNI), stack (Java 21, Spring Boot, H2/PostgreSQL, etc.), workflow (Git, testes, estrutura de pacotes DDD) e governança (versão da constituição, uso dos templates em `.specify/templates/`).
- **`templates/`** – Modelos para spec, plan, tasks, checklist e agent-file.
- **`scripts/bash/`** – Scripts para checagem de pré-requisitos, criação de nova feature, setup de plano e atualização de contexto para o agente.

**Comandos Cursor (`.cursor/commands/`)**  
Comandos Speckit que orquestram o fluxo:

- **speckit.specify** – Criar/atualizar a especificação a partir da descrição em linguagem natural; pode repassar para **speckit.plan** (plano) e **speckit.clarify** (clarificações).
- **speckit.plan**, **speckit.tasks** – Plano técnico e tarefas.
- **speckit.clarify** – Esclarecer requisitos da spec.
- **speckit.implement**, **speckit.checklist**, **speckit.constitution**, **speckit.analyze**, **speckit.taskstoissues** – Implementação, checklist, constituição, análise e conversão de tarefas em issues.

Há ainda **`.cursor/rules/specify-rules.mdc`** para regras do fluxo Specify.

### Vantagens observadas

1. **Rastreabilidade** – Do texto do usuário → Clarifications em `spec.md` → User Stories e Acceptance Scenarios → plan → tasks. Fica documentado o “porquê” de decisões (ex.: UUID v7, locale pt-BR, truncamento com “…”, omissão da coluna ID no PDF).
2. **Redução de ambiguidade** – As sessões de Clarifications em cada `spec.md` registram perguntas e respostas (ex.: formato de data, comportamento em timeout, critérios de truncamento). Isso reduz interpretações erradas na implementação.
3. **Consistência de princípios** – A constituição em `.specify/memory/constitution.md` fixa TDD, REST nível 3, DDD, SOLID e estrutura de pacotes. Os templates em `.specify/templates/` padronizam spec, plan e tasks.
4. **Contratos explícitos** – A pasta `contracts/` em cada feature (OpenAPI, endpoints específicos) dá uma referência clara para a API e para os relatórios.
5. **Análise e consistência** – Os arquivos `ANALYSIS_REPORT.md` e `CONSISTENCY_ANALYSIS.md` mostram uso do fluxo para checagem de alinhamento e inconsistências entre spec e outros artefatos.
6. **Evolução da spec documentada** – Em specs como a 003, várias “Sessions” e “Atualização” em `spec.md` mostram a evolução dos requisitos (ex.: remoção da coluna ID, truncamento, omissão de datas) sem perder o histórico.

### Desvantagens e riscos observados

1. **Volume de artefatos** – Cada feature gera vários arquivos (spec, plan, tasks, checklists, contracts, data-model, research, quickstart, analysis). Há custo de manutenção e risco de desatualização se não houver disciplina para revisar.
2. **Constituição e stack desatualizados** – A constituição ainda cita “H2 (desenvolvimento/testes) ou PostgreSQL (produção)”; o projeto passou a usar PostgreSQL também em desenvolvimento e Docker. Princípios continuam válidos, mas trechos de stack precisam ser revisados para refletir o estado atual.
3. **Specs longas e várias sessões** – Especialmente na 003, várias sessões de Clarifications e “Atualização” deixam o `spec.md` longo e exigem cuidado para não haver contradição entre trechos antigos e novos (ex.: quebra de linha vs. truncamento foi resolvido em clarificação explícita).
4. **Sincronização manual** – Contratos em YAML e texto em `spec.md` não são sincronizados automaticamente com o código (controllers, DTOs, OpenAPI gerado). Qualquer mudança só no código ou só na spec gera desvio se não houver processo de atualização.
5. **Curva de uso** – O fluxo depende de vários comandos (specify, plan, tasks, clarify, implement, checklist, etc.) e da estrutura de pastas. Novos colaboradores precisam entender a ordem e o propósito de cada passo.
6. **Scripts e templates** – Os scripts em `.specify/scripts/bash/` e os templates em `.specify/templates/` precisam ser mantidos quando o processo ou a estrutura de features mudar; senão, o fluxo pode quebrar ou ficar obsoleto.

### Cuidados com o versionamento Git

A documentação do Spec Kit não detalha uma política de Git; o fluxo depende de **branch por feature** e do **alinhamento entre branch e pasta em `specs/`**. Abaixo, os cuidados que este projeto recomenda com base no comportamento real dos comandos e scripts.

1. **Padrão de branch e pasta**  
   O script `create-new-feature.sh` (usado pelo speckit.specify) cria a branch e a pasta com **o mesmo nome**: `###-short-name` (três dígitos, hífen, nome curto). Ex.: branch `001-produtos-crud` e pasta `specs/001-produtos-crud`. Os comandos **speckit.plan** e **setup-plan.sh** exigem que você esteja **em uma branch que comece com três dígitos e hífen** (`^[0-9]{3}-`). Se estiver em `main` ou em uma branch que não siga esse padrão, os scripts falham com mensagem do tipo “Not on a feature branch”.

2. **Numeração da próxima feature**  
   O próximo número (001, 002, 003, …) é obtido a partir de **branches remotas, branches locais e pastas em `specs/`**. Para evitar que duas pessoas usem o mesmo número, **sempre faça `git fetch --all --prune`** (ou equivalente) antes de rodar o fluxo que cria nova feature. Quem criar a branch primeiro “leva” o número; o outro pode acabar com número seguinte ou conflito se criar manualmente.

3. **O que commitar e quando**  
   A constituição pede “commits descritivos” (ex.: `feat:`, `fix:`, `docs:`); o template de tasks sugere “commit after each task or logical group”. O Spec Kit **não define** se spec, plano e tasks devem ir no mesmo commit que o código ou em commits separados. Recomenda-se **incluir no mesmo branch da feature** tanto os artefatos de spec (`spec.md`, `plan.md`, `tasks.md`, checklists, contracts) quanto o código, e fazer commits por etapa (ex.: `docs: spec e plano da feature 003`, `feat: geração de PDF em paisagem`), para manter rastreabilidade.

4. **Evitar**  
   - Criar branch manualmente com nome que não siga `###-short-name` (ex.: `feature/001` ou `001_produtos`): os scripts procuram branch/pasta pelo padrão e pelo prefixo numérico.  
   - Ficar em `main` (ou branch sem prefixo numérico) ao rodar speckit.plan ou scripts que dependem de “feature branch”.  
   - Renomear só a branch ou só a pasta em `specs/` sem ajustar a outra: o script `find_feature_dir_by_prefix` associa branch à pasta pelo **prefixo de três dígitos**; se houver mais de uma pasta com o mesmo prefixo (ex.: `004-a` e `004-b`), o script emite erro.  
   - Esquecer de commitar alterações em `specs/` quando a spec evoluir (clarificações, novos requisitos): o repositório deixa de ser a referência viva da feature.

5. **Múltiplas branches para a mesma spec**  
   O código em `common.sh` permite que **várias branches compartilhem a mesma pasta em `specs/`** pelo prefixo numérico (ex.: `004-fix-bug` e `004-add-feature` ambas usam `specs/004-...` se existir apenas uma pasta `004-*`). Isso é útil para correções ou variantes da mesma feature, mas exige cuidado para não sobrescrever alterações da spec em branches diferentes; definir no time quem atualiza `spec.md`/plan/tasks evita conflitos.

6. **Merge para `main` (ou tronco)**  
   O Spec Kit **não define** quando fazer merge da feature para a branch principal. Fica a critério do projeto: por exemplo, merge quando a feature estiver implementada e testada, com spec e código revisados. Definir essa política no projeto (e, se possível, documentá-la no README ou na constituição) evita dúvidas sobre o momento de integrar.

7. **Repositório sem Git**  
   Se o projeto não for um repositório Git, os scripts detectam e não criam branch; a pasta em `specs/` ainda é criada e o número é obtido apenas pelas pastas existentes em `specs/`. O fluxo de spec/plan/tasks pode ser usado, mas sem histórico de branches e merges.

Em resumo: **use sempre branches no formato `###-short-name`**, **faça fetch antes de criar nova feature**, **mantenha spec e código no mesmo branch com commits descritivos** e **defina no projeto a política de merge para a branch principal**, pois isso não vem definido na documentação do Speckit.

### Conclusão

O uso do Spec Kit (pastas **`specs/`** e **`.specify/`** e comandos Speckit no Cursor) neste projeto trouxe **especificações rastreáveis**, **clarificações registradas** e **princípios estáveis** (constituição + templates), o que ajudou a alinhar implementação com requisitos e a evoluir features (ex.: 001 → 002 → 003) com critérios de aceite explícitos. Em contrapartida, há **custo de manutenção** (muitos arquivos, constituição e contratos a manter atualizados), **risco de desvio** entre spec, contratos e código se não houver disciplina de atualização, e **complexidade de processo** para quem não está habituado ao fluxo. Para um projeto de estudo (MBA, boas práticas, IA no desenvolvimento), o ganho em documentação e clareza foi relevante; em projetos com prazo muito curto ou equipe que não adote o fluxo, o overhead pode superar o benefício. Recomenda-se revisar periodicamente a constituição e os trechos de stack (ex.: banco, Docker) e manter apenas as specs/contracts que forem realmente usadas como referência viva.

