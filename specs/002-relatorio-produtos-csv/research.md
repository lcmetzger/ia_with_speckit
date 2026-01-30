# Research: Relatório de Produtos em CSV e PDF

**Feature**: Endpoints para solicitar e baixar relatórios de produtos em formato CSV ou PDF  
**Date**: 2026-01-27  
**Status**: Complete

## Decisões Técnicas

### 1. Estrutura dos Endpoints REST

**Decision**: Implementar dois endpoints principais:
- `POST /api/produtos/relatorios` - Solicitar geração de relatório
- `GET /api/produtos/relatorios/{id}/download` - Baixar relatório gerado
- `GET /api/produtos/relatorios/{id}/status` - Verificar status do relatório (opcional, mas útil)

**Rationale**: 
- Segue padrão REST para recursos de relatórios
- POST é apropriado para solicitar criação de recurso (relatório)
- GET com `/download` é descritivo e segue convenções RESTful
- Endpoint de status permite polling para verificar quando relatório está pronto
- Mantém consistência com endpoints existentes (`/api/produtos`)

**Alternatives Considered**:
- `POST /api/produtos/relatorios` + `GET /api/produtos/relatorios/{id}` - Rejeitado: GET sem `/download` poderia retornar JSON ou CSV, causando ambiguidade
- `POST /api/produtos/relatorios/gerar` - Rejeitado: verbo na URL não segue REST
- `GET /api/produtos/relatorios?download=true` - Rejeitado: GET não deve ter side effects, download é ação

### 2. Processamento Assíncrono

**Decision**: Usar Spring `@Async` com executor configurado para processamento assíncrono

**Rationale**:
- Simples e nativo do Spring Boot (sem dependências externas)
- Adequado para processamento que pode demorar (geração de CSV)
- Permite retornar resposta imediata (202 Accepted) enquanto processa em background
- YAGNI: não requer sistemas de filas complexos (RabbitMQ, Kafka) para MVP
- Fácil de testar com `@Async` em testes

**Alternatives Considered**:
- Processamento síncrono - Rejeitado: bloquearia requisição HTTP, má experiência do usuário
- RabbitMQ/Kafka - Rejeitado: complexidade desnecessária para MVP, adiciona dependências e infraestrutura
- Spring Batch - Rejeitado: over-engineering para geração simples de CSV
- Thread pool manual - Rejeitado: Spring @Async já fornece isso de forma mais integrada

### 3. Armazenamento de Arquivos CSV

**Decision**: Armazenar arquivos CSV no sistema de arquivos local (diretório `reports/`)

**Rationale**:
- Simples e direto para MVP
- Não requer configuração adicional de infraestrutura
- Adequado para volumes pequenos/médios (< 10.000 produtos)
- Metadados (status, expiração) no banco de dados, arquivo no filesystem
- Fácil de implementar e testar

**Alternatives Considered**:
- Armazenar CSV como BLOB no banco de dados - Rejeitado: ineficiente para arquivos grandes, aumenta tamanho do banco
- Armazenamento em nuvem (S3, Azure Blob) - Rejeitado: complexidade desnecessária para MVP, requer configuração adicional
- Armazenamento em memória - Rejeitado: não persiste entre reinicializações, não adequado para processamento assíncrono

### 4. Gerenciamento de Status de Relatórios

**Decision**: Entidade `Relatorio` no domínio com enum de status: PENDENTE, PROCESSANDO, PRONTO, EXPIRADO, ERRO

**Rationale**:
- Permite rastreamento do ciclo de vida do relatório
- Facilita verificação de status antes do download
- Permite tratamento de erros durante geração
- Suporta expiração de relatórios
- Persistido no banco de dados para consulta

**Alternatives Considered**:
- Status apenas em memória - Rejeitado: perdido em reinicialização, não permite verificação posterior
- Status em cache (Redis) - Rejeitado: complexidade desnecessária, banco de dados já disponível
- Sem gerenciamento de status - Rejeitado: usuário não sabe quando relatório está pronto

### 5. Estratégia de Expiração e Limpeza

**Decision**: 
- Relatórios expiram após 24 horas da geração (configurável)
- Job agendado (`@Scheduled`) executa limpeza periódica (ex: a cada hora) removendo relatórios expirados
- Limpeza remove arquivo CSV do filesystem e registro do banco

**Rationale**:
- Previne acúmulo de arquivos antigos
- Libera espaço em disco automaticamente
- Período de 24 horas é razoável para downloads
- Job agendado é simples e nativo do Spring Boot
- Não requer intervenção manual

**Alternatives Considered**:
- Expiração apenas no download - Rejeitado: arquivos ficariam acumulados indefinidamente
- Limpeza manual - Rejeitado: requer intervenção, pode ser esquecida
- TTL muito curto (< 1 hora) - Rejeitado: pode expirar antes do usuário baixar
- TTL muito longo (> 7 dias) - Rejeitado: acumula arquivos desnecessariamente

### 6. Formato CSV e Bibliotecas

**Decision**: Usar biblioteca Apache Commons CSV ou implementação manual seguindo RFC 4180

**Rationale**:
- RFC 4180 define padrão CSV amplamente aceito
- Apache Commons CSV é biblioteca madura e testada
- Suporta escaping correto de campos com vírgulas, aspas, quebras de linha
- Encoding UTF-8 para suportar caracteres especiais (acentos, etc.)
- Delimitador vírgula padrão

**Alternatives Considered**:
- Implementação manual de CSV - Considerado: possível, mas biblioteca reduz bugs e edge cases
- OpenCSV - Considerado equivalente ao Apache Commons CSV
- Jackson CSV - Rejeitado: mais complexo, adequado para serialização de objetos, não necessário aqui

### 7. Especificação de Formato (CSV ou PDF)

**Decision**: Query parameter `formato` na URL (ex: `POST /api/produtos/relatorios?formato=csv` ou `?formato=pdf`), case-insensitive, padrão CSV

**Rationale**:
- Alinha com padrões REST (query parameters para opções)
- Permite URLs diretas e bookmarking
- Simples de validar e implementar
- Case-insensitive melhora experiência do usuário (aceita `csv`, `CSV`, `Csv`, etc.)
- Padrão CSV mantém compatibilidade retroativa
- Não requer mudança no body da requisição

**Alternatives Considered**:
- Campo no body JSON - Rejeitado: menos RESTful, requer parsing do body
- Header HTTP customizado - Rejeitado: menos intuitivo, não segue padrões REST
- Path parameter (ex: `/api/produtos/relatorios/csv`) - Rejeitado: cria múltiplos endpoints, viola DRY
- Case-sensitive - Rejeitado: pior experiência do usuário, mais propenso a erros

### 8. Estrutura do Request Body

**Decision**: Request body opcional com filtros (ex: `{ "ativo": true }`)

**Rationale**:
- Permite filtros opcionais sem complicar API
- Se body vazio ou ausente, gera relatório de todos os produtos
- Flexível para adicionar mais filtros no futuro
- Validação de filtros no DTO

**Alternatives Considered**:
- Query parameters para filtros - Considerado equivalente, mas body permite estrutura mais complexa no futuro
- Sem filtros - Rejeitado: limita utilidade do relatório

### 9. Resposta da Solicitação de Relatório

**Decision**: Retornar status 202 (Accepted) com corpo contendo:
- ID do relatório
- Status inicial (PENDENTE ou PROCESSANDO)
- Links HATEOAS (self, status, download quando pronto)

**Rationale**:
- Status 202 indica aceitação para processamento assíncrono
- ID permite rastreamento e download posterior
- HATEOAS mantém consistência com outros endpoints
- Links permitem descoberta de ações disponíveis

**Alternatives Considered**:
- Status 200 - Rejeitado: implica conclusão imediata, não é o caso
- Status 201 - Rejeitado: implica criação completa, relatório ainda não está pronto
- Sem corpo na resposta - Rejeitado: cliente precisa do ID para fazer download

### 10. Geração de PDF e Bibliotecas

**Decision**: Usar biblioteca iText 7 ou Apache PDFBox para geração de PDF

**Rationale**:
- iText 7 é biblioteca madura e amplamente usada para geração de PDF em Java
- Apache PDFBox é alternativa open-source robusta
- Ambas suportam criação de tabelas formatadas
- Permitem adicionar cabeçalho/rodapé se necessário
- Suportam encoding UTF-8 para caracteres especiais
- PDF deve manter mesma estrutura de dados do CSV (mesmos campos, mesma ordenação)

**Alternatives Considered**:
- iText 7 - Recomendado: mais completo, melhor suporte a formatação avançada
- Apache PDFBox - Alternativa: open-source, mais leve, adequado para tabelas simples
- Flying Saucer (HTML to PDF) - Rejeitado: requer HTML como intermediário, mais complexo
- Implementação manual - Rejeitado: muito complexo, biblioteca reduz bugs significativamente

**Nota**: Escolha final entre iText 7 e PDFBox pode ser baseada em licenciamento (iText 7 tem versão AGPL e comercial) e necessidades específicas de formatação.

### 11. Estrutura e Formatação do PDF

**Decision**: PDF deve ter mesma estrutura de dados do CSV (mesmos campos, mesma ordenação alfabética), mas com formatação otimizada para PDF (tabela formatada, possivelmente cabeçalho/rodapé)

**Rationale**:
- Garante consistência entre formatos (CSV e PDF contêm mesmos dados)
- Facilita validação e testes (mesmos dados, formatos diferentes)
- Formatação otimizada para PDF melhora legibilidade
- Cabeçalho/rodapé opcionais podem incluir título, data de geração, etc.
- Tabela formatada é mais legível que CSV em PDF

**Alternatives Considered**:
- Estrutura idêntica ao CSV (apenas conversão) - Rejeitado: não aproveita potencial de formatação do PDF
- Estrutura completamente diferente - Rejeitado: quebra consistência, dificulta validação
- Sem formatação adicional - Rejeitado: PDF sem formatação é menos útil que CSV

### 12. Tratamento de Relatórios Vazios

**Decision**: Gerar CSV vazio (apenas cabeçalhos) quando não há produtos que atendem aos filtros

**Rationale**:
- Mantém consistência: sempre retorna arquivo CSV válido
- Cabeçalhos informam quais colunas estão disponíveis
- Mais útil que erro: usuário pode ver estrutura mesmo sem dados
- Segue padrão comum em sistemas de relatórios

**Alternatives Considered**:
- Retornar erro 404 - Rejeitado: não é erro, apenas não há dados
- Retornar erro 400 - Rejeitado: filtros são válidos, apenas não há resultados
- Retornar JSON vazio - Rejeitado: inconsistente com formato CSV esperado

### 13. Nome do Arquivo de Relatório

**Decision**: Nomear arquivo como `relatorio-produtos-{id}.csv` ou `relatorio-produtos-{id}.pdf` conforme formato solicitado

**Rationale**:
- Inclui ID do relatório para rastreabilidade
- Formato descritivo facilita identificação
- Extensão `.csv` indica tipo de arquivo
- Evita conflitos de nomeação
- ID é único e já disponível na entidade Relatorio

**Alternatives Considered**:
- Nome aleatório - Rejeitado: dificulta debugging e rastreamento
- Nome baseado em timestamp - Considerado equivalente ao ID, mas ID é mais direto
- Nome fixo - Rejeitado: sobrescreveria arquivos anteriores

### 14. Timeout de Processamento Assíncrono

**Decision**: Implementar timeout de 60 segundos usando `CompletableFuture.get(timeout, TimeUnit.SECONDS)` ou `@Async` com executor configurado com timeout

**Rationale**:
- Atende requisito FR-017 (timeout máximo de 60 segundos)
- Previne processamento infinito em caso de problemas
- Timeout configurável permite ajuste futuro
- Relatório fica com status ERRO se timeout excedido
- Permite consulta posterior do erro via endpoint de status

**Alternatives Considered**:
- Sem timeout - Rejeitado: risco de processamento infinito
- Timeout muito curto (< 30s) - Rejeitado: pode falhar para relatórios grandes (10k produtos)
- Timeout muito longo (> 120s) - Rejeitado: usuário espera muito tempo sem feedback

### 15. Ordenação de Produtos no Relatório

**Decision**: Ordenar produtos alfabeticamente por nome (A-Z) usando `Collator` com locale pt-BR (aplicado tanto para CSV quanto PDF)

**Rationale**:
- Atende requisito FR-018 (ordenação alfabética por nome com locale pt-BR)
- Consistente com listagem de produtos existente
- `Collator` com locale pt-BR trata corretamente acentos e caracteres especiais
- Facilita análise e leitura tanto em CSV quanto PDF
- Garante consistência entre formatos (mesma ordenação)
- Segue padrão já estabelecido no sistema

**Alternatives Considered**:
- Ordenação por data de criação - Rejeitado: não atende requisito de ordenação alfabética
- Sem ordenação específica - Rejeitado: não atende requisito FR-018
- Ordenação por preço - Rejeitado: não atende requisito de ordenação alfabética
- Ordenação simples (String.compareTo) - Rejeitado: não trata corretamente acentos em pt-BR
- Ordenação diferente para PDF - Rejeitado: quebra consistência entre formatos

### 16. Formato de Datas no Relatório

**Decision**: Formatar campos de data (dataCriacao, dataAtualizacao) usando ISO 8601 com timezone UTC (ex: "2026-01-27T10:30:00Z") tanto em CSV quanto PDF

**Rationale**:
- Atende requisito FR-019 (formato ISO 8601 com UTC)
- Consistente com respostas da API (formato JSON já usa ISO 8601)
- Padrão amplamente suportado por ferramentas de planilha e leitores de PDF
- Facilita parsing e importação em outras ferramentas
- Timezone UTC evita ambiguidade
- Garante consistência entre formatos (mesmo formato de data em CSV e PDF)

**Alternatives Considered**:
- Formato brasileiro (dd/MM/yyyy HH:mm:ss) - Rejeitado: não é padrão internacional, inconsistente com API
- Apenas data sem hora - Rejeitado: perde informação de timestamp
- Timestamp Unix - Rejeitado: menos legível, não é padrão comum
- Formato diferente para PDF - Rejeitado: quebra consistência entre formatos

### 17. Content-Disposition Header para Download

**Decision**: Incluir header `Content-Disposition: attachment; filename="relatorio-produtos-{id}.{csv|pdf}"` na resposta de download, com extensão apropriada conforme formato

**Rationale**:
- Indica ao navegador que arquivo deve ser baixado, não exibido
- Nome do arquivo é sugerido ao usuário com extensão correta
- Padrão HTTP para downloads de arquivos
- Melhora experiência do usuário
- Extensão correta facilita identificação do formato pelo sistema operacional

**Alternatives Considered**:
- Sem Content-Disposition - Rejeitado: navegador pode tentar exibir arquivo ao invés de baixar
- Content-Disposition inline - Rejeitado: arquivo não deve ser exibido no navegador
- Extensão fixa (.csv) - Rejeitado: incorreto para arquivos PDF

## Dependências e Integrações

### Dependências Existentes (Reutilizadas)
- Spring Boot 3.2.0
- Spring Data JPA (para persistência de metadados)
- Spring HATEOAS (para links nas respostas)
- Jakarta Validation (para validação de filtros)
- SpringDoc OpenAPI (para documentação)

### Novas Dependências Necessárias
- Apache Commons CSV (para geração de CSV RFC 4180)
  - GroupId: `org.apache.commons`
  - ArtifactId: `commons-csv`
  - Version: `1.10.0` (ou mais recente estável)
- Biblioteca de PDF (escolher uma):
  - **Opção 1**: iText 7
    - GroupId: `com.itextpdf`
    - ArtifactId: `itext7-core`
    - Version: `8.0.2` (ou mais recente estável)
    - Nota: Verificar licenciamento (AGPL ou comercial)
  - **Opção 2**: Apache PDFBox
    - GroupId: `org.apache.pdfbox`
    - ArtifactId: `pdfbox`
    - Version: `3.0.0` (ou mais recente estável)
    - Nota: Open-source, licença Apache 2.0
- Spring @Async (já incluído no Spring Boot, mas requer configuração de executor)
- `java.text.Collator` (nativo do Java, para ordenação com locale)

### Integrações
- Sistema de arquivos local (armazenamento de CSV e PDF)
- Spring @Scheduled (limpeza de relatórios expirados)

## Padrões e Boas Práticas

### Padrões Aplicados
1. **RESTful API**: Endpoints seguem convenções REST
2. **DDD**: Entidade Relatório no domínio, Application Service coordena casos de uso
3. **SOLID**: Separação de responsabilidades (Service, Repository, Controller)
4. **TDD**: Testes escritos antes da implementação
5. **Async Processing**: Processamento assíncrono para não bloquear API
6. **Scheduled Tasks**: Job agendado para limpeza automática

### Boas Práticas
- Processamento assíncrono para operações longas
- Armazenamento de metadados separado de arquivos
- Expiração automática para gerenciamento de recursos
- Formato CSV padrão (RFC 4180) para compatibilidade
- Formato PDF com tabela formatada para melhor legibilidade
- Consistência de dados entre formatos (mesmos campos, mesma ordenação)
- Query parameter case-insensitive para melhor UX
- HATEOAS para descoberta de API
- Logging para auditoria de geração e downloads

## Resolução de NEEDS CLARIFICATION

Todos os pontos foram resolvidos através das decisões acima. Não há dependências externas desconhecidas ou integrações complexas. A implementação utiliza tecnologias já presentes no projeto (Spring Boot) com adição de bibliotecas externas:
- Apache Commons CSV (para CSV)
- iText 7 ou Apache PDFBox (para PDF - escolha baseada em licenciamento e necessidades)

A especificação de formato via query parameter `formato` (case-insensitive, padrão CSV) foi definida e integrada ao design.
