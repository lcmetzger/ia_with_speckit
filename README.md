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
  - **Banco de dados**: H2
  - **Documentação da API**: SpringDoc OpenAPI (Swagger)
  - **Utilitários**: UUID Creator, Apache Commons CSV, Apache PDFBox, Jackson
  - **Testes**: JUnit 5, Mockito, AssertJ
  - **Build**: Maven
  - **Containers**: Docker, Docker Compose

## Pré-requisitos

- Java 21 (LTS)
- Maven 3.8+
- Docker e Docker Compose (opcional, para execução em containers)
- Postman (opcional, para usar a collection)

## Como Executar a API

### Opção 1: Executar diretamente com Maven

```bash
# Compilar e executar
mvn spring-boot:run
```

### Opção 2: Executar JAR compilado

```bash
# Compilar o projeto
mvn clean package

# Executar o JAR gerado
java -jar target/produtos-api-1.0.0-SNAPSHOT.jar
```

### Opção 3: Executar com Docker

A execução com Docker oferece isolamento completo, portabilidade e facilita o desenvolvimento colaborativo. Os diretórios `data/`, `images/` e `reports/` são mapeados como volumes Docker, garantindo persistência dos dados mesmo após parar os containers.

#### Execução Rápida com Docker Compose

```bash
# Construir e executar
docker-compose up --build

# Executar em background
docker-compose up -d --build

# Ver logs
docker-compose logs -f produtos-api

# Parar os containers
docker-compose down

# Parar e remover volumes (limpa dados)
docker-compose down -v
```

#### Build Manual da Imagem Docker

```bash
# Construir imagem
docker build -t produtos-api:latest .

# Executar container manualmente
docker run -d \
  --name produtos-api \
  -p 8080:8080 \
  -v $(pwd)/data:/app/data \
  -v $(pwd)/images:/app/images \
  -v $(pwd)/reports:/app/reports \
  produtos-api:latest
```

#### Gerenciamento de Dados

```bash
# Ver volumes criados
docker volume ls

# Backup dos dados
docker run --rm \
  -v produtos-api_data:/data \
  -v $(pwd):/backup \
  alpine tar czf /backup/data-backup.tar.gz /data

# Limpar tudo (incluindo volumes)
docker-compose down -v
```

#### Por que usar Docker?

- **Isolamento e Portabilidade**: Ambiente consistente entre desenvolvimento, testes e produção, eliminando problemas de "funciona na minha máquina"
- **Persistência de Dados**: Volumes Docker garantem que dados do banco H2, imagens e relatórios sejam preservados
- **Facilita CI/CD**: Execução automatizada de testes e builds reproduzíveis
- **Processamento Assíncrono**: Containers suportam execução em background, ideal para relatórios assíncronos
- **Segurança**: Execução como usuário não-root, isolamento de rede e controle de recursos

#### Estrutura de Arquivos Docker

O projeto inclui os seguintes arquivos para suporte Docker:

```
.
├── Dockerfile              # Build multi-stage otimizado
├── docker-compose.yml      # Orquestração de serviços
├── .dockerignore          # Arquivos ignorados no build
└── src/main/resources/
    └── application-docker.yml  # Configuração específica para Docker
```

**Características da Implementação:**
- **Dockerfile Multi-Stage**: Build otimizado que resulta em imagem ~50% menor
- **Segurança**: Execução como usuário não-root com permissões corretas
- **Healthcheck**: Monitoramento automático da saúde do container
- **Performance**: Cache de dependências Maven e build incremental

> 💡 **Dica**: Para troubleshooting específico do Docker, consulte a seção [Troubleshooting](#troubleshooting) abaixo.

A API estará disponível em: **http://localhost:8080**

## Acessar Recursos

- **API Base**: http://localhost:8080/api
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs (JSON)**: http://localhost:8080/v3/api-docs
- **H2 Console**: http://localhost:8080/h2-console
  - **Execução Local**: JDBC URL: `jdbc:h2:file:./data/produtosdb` ou para memória: `jdbc:h2:mem:produtosdb`
  - **Execução Docker**: JDBC URL: `jdbc:h2:file:/app/data/produtosdb`
  - Username: `sa`
  - Password: (vazio)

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
- **H2 Database**: Banco de dados em memória para desenvolvimento
- **UUID Creator**: Geração de UUID v7
- **JUnit 5**: Framework de testes
- **Mockito**: Mocking em testes
- **AssertJ**: Assertions fluentes
- **Apache PDFBox**: Geração de relatórios PDF
- **Jackson**: Processamento JSON

## Troubleshooting

### API não inicia

- Verifique se a porta 8080 está disponível
- Verifique se o Java 21 está instalado: `java -version`
- Verifique se o Maven está instalado: `mvn -version`

### Erro ao executar testes

- Certifique-se de que o Java 21 está configurado
- Execute `mvn clean` antes de executar os testes
- Verifique se não há processos usando a porta 8080

### Relatório não é gerado

- Verifique se há produtos no banco de dados
- Verifique os logs da aplicação para erros
- Aguarde alguns segundos após solicitar o relatório (processamento assíncrono)

### Erro ao fazer upload de imagem

- Verifique se o formato é JPEG ou PNG
- Verifique se o tamanho do arquivo é menor que 5MB
- Verifique se o diretório `images` existe e tem permissões de escrita

### Problemas com Docker

**Container não inicia:**
- Verifique os logs detalhados: `docker-compose logs produtos-api`
- Verifique se a porta 8080 está em uso: `lsof -i :8080` (Linux/macOS) ou `netstat -ano | findstr :8080` (Windows)
- Verifique permissões dos volumes: `ls -la data/ images/ reports/`

**Dados não persistem:**
- Verifique se volumes estão mapeados corretamente: `docker-compose config`
- Verifique conteúdo dos volumes: `docker exec -it produtos-api ls -la /app/data`
- Certifique-se de não usar `docker-compose down -v` acidentalmente (remove volumes)

**Rebuild completo:**
- Remover tudo e reconstruir: `docker-compose down -v && docker-compose build --no-cache && docker-compose up`

## Documentação Adicional

- **Swagger UI**: http://localhost:8080/swagger-ui.html (quando a API estiver rodando)
- **Especificações**: Consulte `specs/` para documentação técnica detalhada
- **Docker**: Arquivos de configuração Docker (`Dockerfile`, `docker-compose.yml`) estão disponíveis na raiz do projeto
- **Referências Docker**: 
  - [Docker Documentation](https://docs.docker.com/)
  - [Docker Compose Documentation](https://docs.docker.com/compose/)
  - [Spring Boot Docker Guide](https://spring.io/guides/gs/spring-boot-docker/)

## Licença

Este projeto é um exemplo educacional.
