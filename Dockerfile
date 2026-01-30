# Dockerfile para API de Produtos
# Multi-stage build para otimizar tamanho da imagem

# Stage 1: Build
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copiar arquivos de configuração do Maven
COPY pom.xml .
# Baixar dependências (cache layer)
RUN mvn dependency:go-offline -B

# Copiar código fonte
COPY src ./src

# Compilar e gerar JAR
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Instalar wget para healthcheck
RUN apt-get update && \
    apt-get install -y --no-install-recommends wget && \
    rm -rf /var/lib/apt/lists/*

# Criar usuário não-root para segurança
RUN groupadd -r spring && useradd -r -g spring spring

# Copiar JAR do stage de build
COPY --from=build /app/target/*.jar app.jar

# Criar diretórios necessários com permissões corretas
RUN mkdir -p /app/data /app/images /app/reports && \
    chown -R spring:spring /app

# Mudar para usuário não-root
USER spring

# Expor porta da aplicação
EXPOSE 8080

# Healthcheck - verifica se a API está respondendo
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/api/produtos || exit 1

# Executar aplicação
ENTRYPOINT ["java", "-jar", "app.jar"]
