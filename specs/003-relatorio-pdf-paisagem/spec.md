# Feature Specification: Ajuste de Layout do Relatório PDF em Paisagem

**Feature Branch**: `003-relatorio-pdf-paisagem`  
**Created**: 2026-01-28  
**Status**: Draft  
**Input**: User description: "Mudar a orientação do relatório em formato PDF para Paisagem, e rever os tamanhos das colunas para que não sejam sobrepostos os cabeçalhos e que não sejam truncados os dados listados. Caso necessário, poderá ser omitido a data de criação e data de atualização dos registros"

## Clarifications

### Session 2026-01-28

- Q: Quais critérios objetivos devem ser usados para decidir quando omitir os campos de data (dataCriacao e dataAtualizacao) do relatório PDF? → A: O sistema calcula automaticamente se todas as colunas cabem sem truncamento ou sobreposição usando o tamanho real dos dados e larguras de fonte/cabeçalho. Se não couber, omite as datas
- Q: Qual estratégia deve ser usada quando uma coluna (ex: descrição) contém dados muito longos que não cabem na largura disponível? → A: Quebra de linha automática dentro da célula, mantendo a largura da coluna proporcional às outras colunas essenciais. A célula expande verticalmente conforme necessário
- Q: Como devem ser distribuídas as larguras das colunas no relatório PDF em paisagem? → A: Larguras proporcionais ao conteúdo médio de cada coluna, com mínimos garantidos para legibilidade. Campos numéricos (id, preço, quantidade) têm largura fixa mínima; campos de texto (nome, descrição) recebem espaço proporcional ao conteúdo
- Q: O que deve acontecer quando mesmo omitindo as datas e usando quebra de linha, os campos essenciais ainda não cabem sem truncamento ou sobreposição? → A: Reduzir o tamanho da fonte até um mínimo legível (ex: 8pt). Se ainda não couber, usar quebra de linha mais agressiva e reduzir espaçamento entre linhas. Como último recurso, expandir para múltiplas páginas mantendo cabeçalhos em cada página
- Q: Quais devem ser as margens e espaçamento do PDF em paisagem? → A: Manter as mesmas margens do formato retrato (ex: 50px), aproveitando a maior largura em paisagem para mais espaço horizontal. Espaçamento entre linhas proporcional ao tamanho da fonte

### Session 2026-01-28 (Atualização)

**Novos Requisitos de Layout**:
- A coluna "Ativo" DEVE ser omitida do relatório PDF
- No header: "ID", "Nome" e "Descrição" DEVEM ser alinhados à esquerda
- No header: "Preço" e "Qtd. Estoque" DEVEM ser alinhados à direita
- No corpo do relatório: O ID pode ter sua fonte reduzida para que caiba em uma linha (evitar quebra de linha para IDs). O campo ID poderá utilizar o tamanho de fonte 6

- Q: Os dados nas células devem seguir o mesmo alinhamento dos cabeçalhos? → A: Sim, os dados devem seguir o mesmo alinhamento dos cabeçalhos. Dados numéricos (Preço, Qtd. Estoque) devem ser alinhados à direita. Dados de texto (Nome, Descrição, ID) devem seguir o alinhamento do cabeçalho (à esquerda conforme especificado)
- Q: Qual deve ser o tamanho mínimo de fonte para valores de ID quando necessário reduzir para caber em uma linha? → A: Mínimo de 6pt (menor que o padrão geral de 8pt) para acomodar UUIDs muito longos enquanto mantém legibilidade básica
- Q: Quando deve ser aplicada a redução de fonte para valores de ID? → A: Reduzir fonte apenas quando o ID não cabe na largura da coluna com fonte padrão (10pt). Se couber com fonte padrão, manter fonte padrão para melhor legibilidade
- Q: O que fazer se um ID não cabe em uma linha mesmo com fonte reduzida ao mínimo (6pt)? → A: Como último recurso, quebrar o ID em múltiplas linhas para preservar a informação completa. Quebra de linha é preferível a truncar ou omitir o ID
- Q: O edge case "Muitas colunas" menciona "ativo" como campo essencial, mas FR-006 especifica que deve ser omitido. Como resolver esta inconsistência? → A: Corrigir edge case removendo "ativo" da lista de campos essenciais, alinhando com FR-006 e demais partes da especificação

### Session 2026-01-28 (Atualização - Redução Adicional de Fonte para IDs)

**Novo Requisito de Layout**:
- A fonte dos dados de ID dos produtos DEVE ser reduzida ainda mais para que caibam na coluna do relatório. O sistema DEVE reduzir a fonte dos IDs até um mínimo menor que 6pt se necessário para garantir que os IDs caibam na coluna, priorizando que os IDs sejam exibidos em uma única linha quando possível.

- Q: Qual deve ser o novo tamanho mínimo de fonte para valores de ID? → A: O sistema deve reduzir a fonte dos IDs até um mínimo de 4pt (reduzido de 6pt) para acomodar IDs muito longos enquanto mantém legibilidade básica. A redução deve ser gradual (10pt → 9pt → 8pt → 7pt → 6pt → 5pt → 4pt) até que o ID caiba na largura da coluna.
- Q: Quando deve ser aplicada a redução adicional de fonte para valores de ID? → A: Reduzir fonte gradualmente quando o ID não cabe na largura da coluna, começando com fonte padrão (10pt) e reduzindo até o mínimo de 4pt se necessário. Se mesmo com 4pt não couber, quebrar em múltiplas linhas como último recurso.

### Session 2026-01-28 (Atualização Final - Truncamento de IDs)

**Mudança de Requisito de Layout**:
- A coluna ID no relatório PDF DEVE ser truncada quando o ID não cabe na largura da coluna, ao invés de usar redução de fonte ou quebra de linha. Isso evita que a coluna ID estoure e cause efeitos indesejados no layout do relatório.

- Q: Como deve ser implementado o truncamento da coluna ID? → A: O sistema deve truncar o texto do ID quando ele excede a largura disponível da coluna, adicionando "..." (reticências) ao final do texto truncado para indicar que há mais conteúdo. O truncamento deve ser baseado na largura disponível da coluna usando cálculo de largura de texto com a fonte padrão (10pt).
- Q: Qual deve ser o comportamento quando um ID é truncado? → A: O ID deve ser exibido até o máximo que cabe na largura da coluna com fonte padrão (10pt), seguido de "..." se houver truncamento. Não deve haver redução de fonte ou quebra de linha para IDs - apenas truncamento.
- Q: Deve haver alguma indicação visual de que o ID foi truncado? → A: Sim, o uso de "..." (reticências) ao final do texto truncado indica claramente que o ID foi truncado e há mais conteúdo não exibido.

### Session 2026-01-28 (Atualização Final - Remoção da Coluna ID e Truncamento das Demais Colunas)

**Mudança de Requisito de Layout**:
- A coluna ID DEVE ser removida completamente do relatório PDF. Desta forma, as demais colunas (Nome, Descrição, Preço, Qtd. Estoque, Data Criação, Data Atualização) terão mais espaço disponível e serão incluídas no relatório.
- Caso as demais colunas estourem a capacidade disponível, então devem ser truncadas e finalizadas com "..." (três pontos) para indicar truncamento.

- Q: Quais colunas devem aparecer no relatório PDF após remover a coluna ID? → A: As seguintes colunas devem aparecer: Nome, Descrição, Preço, Qtd. Estoque, Data Criação (quando houver espaço), Data Atualização (quando houver espaço). A coluna "Ativo" continua omitida conforme requisito anterior.
- Q: Como deve ser implementado o truncamento das demais colunas quando estouram a capacidade? → A: Quando uma coluna (Nome, Descrição, etc.) excede a largura disponível, o sistema deve truncar o texto adicionando "..." ao final. O truncamento deve ser baseado em cálculo de largura de texto usando a fonte padrão (10pt) para determinar quanto do texto cabe antes de adicionar "...".
- Q: Todas as colunas podem ser truncadas ou apenas algumas? → A: Todas as colunas (exceto ID que será removida) podem ser truncadas quando necessário. O sistema deve calcular a largura disponível para cada coluna e truncar quando o conteúdo excede essa largura.
- Q: Deve haver prioridade para quais colunas truncar primeiro? → A: Não há prioridade específica. Cada coluna é truncada independentemente quando seu conteúdo excede a largura disponível. O sistema calcula automaticamente quanto de cada coluna cabe e trunca quando necessário.

### Session 2026-01-29

- Q: Há inconsistência entre User Story 3 (menciona quebra de linha automática) e FR-005 (especifica truncamento). Qual comportamento deve ser implementado? → A: Truncamento com "..." - quando conteúdo excede largura, truncar e adicionar "..." (conforme FR-005 e clarificações recentes). A especificação evoluiu para truncamento após várias iterações; manter consistência com FR-003, FR-005, FR-013 e FR-018.
- Q: NFR-001 menciona "até 10.000 produtos" com limite de 30 segundos. O que deve acontecer se houver mais de 10.000 produtos? → A: Processar em lotes/páginas - gerar múltiplas páginas mantendo limite de 30s por página. Isso mantém performance dentro do limite e permite relatórios maiores sem degradação.
- Q: NFR-002 menciona que PDF em paisagem deve manter "eficiência de tamanho de arquivo (não significativamente maior que relatórios em retrato)". Qual limite quantitativo deve ser usado para "significativamente maior"? → A: Não mais que 20% maior - limite razoável que permite alguma variação sem degradar experiência do usuário
- Q: O que deve acontecer se a geração do PDF falhar (ex: erro de I/O, memória insuficiente, dados inválidos)? → A: Retornar erro HTTP 500 com mensagem descritiva - alinha com práticas REST e permite que cliente trate erro adequadamente
- Q: Quando os campos de data (dataCriacao e dataAtualizacao) são incluídos no relatório, qual formato deve ser usado para exibição? → A: Formato brasileiro padrão - DD/MM/YYYY HH:mm (ex: 29/01/2026 14:30). Alinha com padrões brasileiros e é legível
- Q: FR-014 e assumptions mencionam margens "ex: 50px" (exemplo). Qual valor exato de margem deve ser usado no código? → A: Usar 50 pontos (50f) como valor fixo - manter consistência com código existente que já usa MARGIN = 50
- Q: FR-014 menciona que espaçamento entre linhas deve ser "proporcional ao tamanho da fonte", mas não especifica a proporção exata. Qual fator de proporção deve ser usado? → A: 1.2x (1.2 vezes o tamanho da fonte) - proporção padrão comum em PDFs, mantém legibilidade sem ocupar muito espaço vertical, alinhado com código existente que usa lineSpacing = 1.2f
- Q: FR-011 especifica que PDF deve ser "adequado para impressão" em A4/Letter em paisagem, mas não define como validar isso. Como deve ser validada a adequação para impressão? → A: Validação manual e visual durante testes - verificar que cabeçalhos e dados são legíveis quando impressos em papel A4/Letter em orientação paisagem. Mais prático que validação automatizada complexa
- Q: SC-005 especifica que PDF deve ser visualizável corretamente em "pelo menos 95% dos visualizadores PDF padrão", mas não define como validar isso. Como deve ser validada a compatibilidade com visualizadores? → A: Testar em visualizadores principais - Adobe Reader, Chrome, Firefox, Safari, mobile. Se funcionar nesses, assume-se compatibilidade com 95%+. Mais prático que testar em todos os visualizadores
- Q: FR-004 menciona que campos de texto (nome, descrição) recebem espaço "proporcional ao conteúdo médio", mas não especifica o algoritmo exato. Como deve ser calculada essa proporcionalidade? → A: Calcular largura média necessária para cada coluna baseado no conteúdo real dos produtos, depois distribuir espaço restante proporcionalmente. Alinha com código existente e garante distribuição justa

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Visualizar Relatório PDF em Orientação Paisagem (Priority: P1)

Como usuário da API, quero que o relatório PDF seja gerado em orientação paisagem para que eu possa visualizar mais colunas de dados simultaneamente e ter melhor legibilidade dos dados dos produtos.

**Why this priority**: A mudança de orientação para paisagem é o requisito principal desta feature. Sem esta mudança, o problema de sobreposição e truncamento não será resolvido adequadamente. É o MVP mínimo necessário para demonstrar valor.

**Independent Test**: Pode ser testado independentemente solicitando a geração de um relatório PDF e verificando que:
- O arquivo PDF gerado está em orientação paisagem (largura maior que altura)
- O arquivo pode ser aberto e visualizado corretamente em visualizadores PDF padrão
- A orientação paisagem permite melhor visualização dos dados

**Acceptance Scenarios**:

1. **Given** que existem produtos no sistema, **When** eu solicito a geração de um relatório PDF, **Then** o arquivo PDF gerado está em orientação paisagem (largura maior que altura) e pode ser visualizado corretamente
2. **Given** que solicito um relatório PDF com múltiplos produtos, **When** o sistema gera o arquivo, **Then** o PDF está em orientação paisagem e mantém todas as funcionalidades de visualização e impressão padrão

---

### User Story 2 - Visualizar Cabeçalhos Sem Sobreposição (Priority: P2)

Como usuário da API, quero que os cabeçalhos das colunas no relatório PDF não sejam sobrepostos para que eu possa identificar claramente cada campo dos produtos listados.

**Why this priority**: Cabeçalhos sobrepostos tornam o relatório ilegível e inutilizável. Esta é uma correção crítica de qualidade que impacta diretamente a usabilidade do relatório.

**Independent Test**: Pode ser testado independentemente gerando um relatório PDF e verificando que:
- Todos os cabeçalhos das colunas são visíveis e legíveis
- Não há sobreposição entre cabeçalhos adjacentes
- Os cabeçalhos estão alinhados corretamente com suas respectivas colunas de dados

**Acceptance Scenarios**:

1. **Given** que solicito um relatório PDF com todos os campos de produtos, **When** o sistema gera o arquivo, **Then** todos os cabeçalhos das colunas são visíveis, legíveis e não há sobreposição entre cabeçalhos adjacentes
2. **Given** que visualizo o relatório PDF gerado, **When** eu examino os cabeçalhos, **Then** cada cabeçalho está claramente identificado e alinhado com sua respectiva coluna de dados

---

### User Story 3 - Visualizar Dados Com Truncamento Quando Necessário (Priority: P2)

Como usuário da API, quero que os dados dos produtos no relatório PDF sejam truncados com indicação visual ("...") quando excedem a largura disponível, para que eu possa ver o máximo de informações possível mantendo o layout organizado e legível.

**Why this priority**: Dados muito longos podem comprometer a legibilidade do relatório. O truncamento com indicação visual permite que o usuário veja o máximo de informação possível enquanto mantém o layout organizado e cabeçalhos sem sobreposição.

**Independent Test**: Pode ser testado independentemente gerando um relatório PDF com produtos contendo dados longos (descrições extensas, nomes longos) e verificando que:
- Dados que excedem a largura disponível são truncados com sufixo "..."
- O truncamento é baseado em cálculo de largura de texto usando fonte padrão (10pt)
- Não há quebra de linha automática - apenas truncamento quando necessário

**Acceptance Scenarios**:

1. **Given** que existem produtos com descrições longas ou nomes extensos no sistema, **When** eu solicito um relatório PDF, **Then** os dados que excedem a largura disponível da coluna são truncados e finalizados com "..." (reticências). O truncamento é calculado usando fonte padrão (10pt) para determinar quanto do texto cabe antes de adicionar "..."
2. **Given** que visualizo o relatório PDF gerado, **When** eu examino os dados de cada produto, **Then** todas as colunas que excedem largura disponível mostram truncamento com sufixo "..." indicando que há mais conteúdo não exibido

---

### User Story 5 - Ajustes de Layout e Alinhamento (Priority: P2)

Como usuário da API, quero que o relatório PDF tenha ajustes específicos de layout e alinhamento para melhorar a legibilidade e organização visual dos dados.

**Why this priority**: Ajustes de layout e alinhamento melhoram significativamente a legibilidade e organização visual do relatório, facilitando a leitura e análise dos dados.

**Independent Test**: Pode ser testado independentemente gerando um relatório PDF e verificando que:
- A coluna "Ativo" não aparece no relatório
- Cabeçalhos "ID", "Nome" e "Descrição" estão alinhados à esquerda
- Cabeçalhos "Preço" e "Qtd. Estoque" estão alinhados à direita
- Valores de ID no corpo do relatório podem ter fonte reduzida para caber em uma linha (mínimo 6pt)

**Acceptance Scenarios**:

1. **Given** que solicito um relatório PDF, **When** o sistema gera o arquivo, **Then** a coluna "Ativo" não aparece no relatório PDF
2. **Given** que visualizo o relatório PDF gerado, **When** eu examino os cabeçalhos, **Then** os cabeçalhos "ID", "Nome" e "Descrição" estão alinhados à esquerda, e os cabeçalhos "Preço" e "Qtd. Estoque" estão alinhados à direita
3. **Given** que visualizo o relatório PDF gerado, **When** eu examino os valores de ID no corpo do relatório, **Then** os IDs são exibidos em uma única linha quando possível, com fonte reduzida se necessário (mínimo 6pt). Se mesmo com fonte mínima não couber, o ID é quebrado em múltiplas linhas como último recurso (sem truncamento)

---

### User Story 4 - Omitir Datas Quando Necessário para Melhor Layout (Priority: P3)

Como usuário da API, quero que o sistema omita os campos de data de criação e data de atualização quando necessário para garantir que o layout do relatório seja legível e todos os dados importantes sejam exibidos sem truncamento.

**Why this priority**: Esta é uma solução de fallback para garantir que mesmo com muitos campos, o relatório permaneça legível. É uma funcionalidade opcional que melhora a qualidade do layout quando necessário.

**Independent Test**: Pode ser testado independentemente verificando que:
- Quando há espaço suficiente, todas as colunas incluindo datas são exibidas
- Quando necessário para evitar truncamento ou sobreposição, as datas podem ser omitidas
- A decisão de omitir datas é baseada em cálculo automático do tamanho real dos dados e larguras de fonte/cabeçalho

**Acceptance Scenarios**:

1. **Given** que solicito um relatório PDF e há espaço suficiente para todas as colunas incluindo datas, **When** o sistema gera o arquivo, **Then** todas as colunas são exibidas incluindo data de criação e data de atualização
2. **Given** que solicito um relatório PDF e o sistema calcula que não há espaço suficiente para exibir todas as colunas sem truncamento ou sobreposição (baseado no tamanho real dos dados e larguras de fonte/cabeçalho), **When** o sistema gera o arquivo, **Then** o sistema omite os campos de data de criação e data de atualização para garantir que os demais dados sejam exibidos completamente e sem sobreposição

---

### Edge Cases

- **Produtos com dados muito longos**: Quando produtos têm descrições extremamente longas ou nomes muito extensos, o sistema deve truncar o conteúdo que excede a largura disponível da coluna, adicionando "..." ao final. O truncamento é baseado em cálculo de largura de texto usando fonte padrão (10pt). Se mesmo com truncamento as colunas não cabem adequadamente, o sistema deve expandir para múltiplas páginas mantendo cabeçalhos em cada página
- **Muitas colunas**: Quando há muitos campos para exibir e mesmo em paisagem não há espaço suficiente, o sistema deve priorizar campos essenciais (nome, descrição, preço, quantidadeEstoque) e omitir datas se necessário. Todas as colunas devem ser truncadas com "..." quando excedem largura disponível. Se ainda não couber após truncamento, reduzir tamanho da fonte até mínimo legível (8pt), reduzir espaçamento entre linhas, e como último recurso expandir para múltiplas páginas mantendo cabeçalhos em cada página
- **Muitos produtos (>10.000)**: Quando há mais de 10.000 produtos para exibir, o sistema deve processar em lotes/páginas, gerando múltiplas páginas mantendo o limite de 30 segundos por página. Cada página deve conter até 10.000 produtos e manter cabeçalhos em cada página
- **Relatório vazio**: Quando não há produtos para exibir, o relatório PDF em paisagem deve ainda mostrar os cabeçalhos corretamente formatados sem sobreposição
- **Impressão**: O relatório PDF em paisagem deve ser adequado para impressão, mantendo cabeçalhos e dados legíveis quando impresso em papel A4 ou Letter em orientação paisagem. A validação de adequação para impressão deve ser feita através de testes manuais e visuais durante o desenvolvimento
- **Visualização em diferentes dispositivos**: O PDF em paisagem deve ser visualizável corretamente em diferentes visualizadores PDF (Adobe Reader, navegadores, visualizadores móveis) sem perder formatação. A validação deve ser feita testando nos visualizadores principais (Adobe Reader, Chrome, Firefox, Safari, mobile) durante o desenvolvimento
- **Falha na geração do PDF**: Quando ocorre erro durante a geração do PDF (erro de I/O, memória insuficiente, dados inválidos), o sistema deve retornar erro HTTP 500 (Internal Server Error) com mensagem descritiva do erro, permitindo que o cliente trate o erro adequadamente

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST generate PDF reports in landscape orientation (width greater than height)
- **FR-002**: System MUST ensure that all column headers in PDF reports are visible, legible, and not overlapping with adjacent headers
- **FR-003**: System MUST truncate product data in PDF reports when columns exceed available width, adding "..." (ellipsis) suffix to indicate truncation. The ID column MUST be completely omitted from PDF reports.
- **FR-004**: System MUST adjust column widths proportionally based on average content of each column in landscape orientation, with minimum widths guaranteed for readability. The algorithm MUST calculate the average width needed for each column based on the actual content of all products, then distribute remaining space proportionally. Numeric fields (preco, quantidadeEstoque) MUST have fixed minimum width; text fields (nome, descricao) MUST receive space proportional to their calculated average content width. The ID field MUST NOT be included in column width calculations as it is omitted from the report.
- **FR-005**: System MUST truncate text in cells when content exceeds available column width, adding "..." (ellipsis) suffix. Truncation MUST be based on text width calculation using default font size (10pt) to determine how much text fits before adding the ellipsis suffix. Cells MUST NOT expand vertically or use line breaks - truncation is the method used for all columns that exceed width.
- **FR-006**: System MUST omit both the "id" and "ativo" fields from PDF reports. Essential product fields displayed are: nome, descricao, preco, quantidadeEstoque, and optionally dataCriacao and dataAtualizacao when space allows.
- **FR-015**: System MUST align header text "Nome" and "Descrição" to the left in PDF reports. The "ID" header MUST NOT appear in PDF reports.
- **FR-016**: System MUST align header text "Preço" and "Qtd. Estoque" to the right in PDF reports
- **FR-017**: System MUST completely omit the ID column from PDF reports. This field MUST NOT appear in headers or data rows.
- **FR-018**: System MUST align data values in cells to match their column header alignment. Numeric data (Preço, Qtd. Estoque) MUST be aligned to the right. Text data (Nome, Descrição) MUST be aligned to the left. All columns MUST be truncated with "..." suffix when content exceeds available column width.
- **FR-013**: When columns exceed available width, System MUST truncate content with "..." suffix. System MUST use default font size (10pt) for all columns. Truncation MUST be based on text width calculation to determine how much content fits before adding the ellipsis suffix. As a last resort, System MUST expand to multiple pages maintaining headers on each page.
- **FR-007**: System MUST omit dataCriacao and dataAtualizacao fields from PDF reports when necessary to ensure that essential data (nome, descricao, preco, quantidadeEstoque) fits without excessive truncation or header overlap
- **FR-008**: System MUST include dataCriacao and dataAtualizacao fields in PDF reports when there is sufficient space to display all columns (nome, descricao, preco, quantidadeEstoque, dataCriacao, dataAtualizacao) with reasonable truncation if needed
- **FR-009**: System MUST make the decision to omit date fields by automatically calculating whether all columns fit with acceptable truncation using actual data sizes and font/header widths. If columns would require excessive truncation, system MUST omit date fields
- **FR-019**: When date fields (dataCriacao, dataAtualizacao) are included in PDF reports, System MUST display them in Brazilian standard format: DD/MM/YYYY HH:mm (e.g., 29/01/2026 14:30). Date fields MUST be aligned to the left, matching text data alignment
- **FR-010**: System MUST maintain proper alignment between column headers and their respective data columns in PDF reports. Data values MUST follow the same alignment as their column headers (numeric data aligned right, text data aligned left). All columns MUST be truncated with "..." when content exceeds available width
- **FR-011**: System MUST ensure PDF reports are suitable for printing in landscape orientation on standard paper sizes (A4, Letter). Adequação for printing MUST be validated through manual visual testing during development, verifying that headers and data remain legible when printed on A4 or Letter paper in landscape orientation
- **FR-014**: System MUST maintain the same margins as portrait orientation (50 points / 50f) in landscape orientation, utilizing the greater width for more horizontal space. Line spacing MUST be 1.2 times the font size (1.2x) for default spacing, with minimum of 1.0x when layout optimization is needed
- **FR-012**: System MUST ensure PDF reports are viewable correctly in standard PDF viewers (Adobe Reader, web browsers, mobile viewers) without losing formatting

### Non-Functional Requirements

- **NFR-001**: PDF reports in landscape orientation MUST be generated within the same performance constraints as portrait orientation (within 30 seconds for up to 10,000 products per page). When there are more than 10,000 products, the system MUST process them in batches/pages, generating multiple pages while maintaining the 30-second limit per page
- **NFR-002**: PDF reports in landscape orientation MUST maintain file size efficiency (not more than 20% larger than portrait orientation reports for the same dataset)
- **NFR-003**: PDF reports MUST maintain compatibility with existing PDF download endpoints and functionality
- **NFR-004**: When PDF generation fails (I/O errors, insufficient memory, invalid data), the system MUST return HTTP 500 (Internal Server Error) with a descriptive error message, allowing the client to handle the error appropriately

### Key Entities *(include if feature involves data)*

- **Relatório PDF**: Entidade existente que representa um relatório de produtos em formato PDF. Esta feature modifica as características de layout:
  - Orientação: paisagem (largura maior que altura)
  - Layout de colunas: ajustado para evitar sobreposição de cabeçalhos, com truncamento de dados quando necessário
  - Campos sempre incluídos: nome, descricao, preco, quantidadeEstoque
  - Campos sempre omitidos: id, ativo
  - Campos opcionais: dataCriacao e dataAtualizacao podem ser omitidos quando necessário para melhorar layout
  - Formato de datas: quando incluídas, datas são exibidas no formato brasileiro padrão DD/MM/YYYY HH:mm (ex: 29/01/2026 14:30)
  - Regras de layout: truncar colunas quando excedem largura disponível, adicionando "..." ao final. Ajustar larguras de coluna proporcionalmente ao conteúdo médio com mínimos garantidos
  - Distribuição de larguras: campos numéricos (preço, quantidade) têm largura fixa mínima; campos de texto (nome, descrição) recebem espaço proporcional ao conteúdo
  - Decisão de omitir datas: cálculo automático baseado no tamanho real dos dados e larguras de fonte/cabeçalho para determinar se todas as colunas cabem com truncamento aceitável

- **Produto**: Entidade existente que será incluída no relatório PDF. Campos que devem sempre aparecer: nome, descricao, preco, quantidadeEstoque. Campos que NÃO devem aparecer: id, ativo. Campos opcionais que podem ser omitidos: dataCriacao, dataAtualizacao.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% of PDF reports generated are in landscape orientation (width greater than height) and can be opened correctly in standard PDF viewers
- **SC-002**: 100% of PDF reports have all column headers visible and legible without any overlap between adjacent headers
- **SC-003**: 100% of product data columns in PDF reports are truncated with "..." (ellipsis) suffix when content exceeds available column width. Truncation MUST be based on text width calculation using default font size (10pt).
- **SC-004**: PDF reports maintain readability and proper formatting when printed in landscape orientation on standard paper sizes (A4, Letter)
- **SC-005**: PDF reports are viewable correctly in at least 95% of standard PDF viewers (tested across Adobe Reader, Chrome PDF viewer, Firefox PDF viewer, Safari PDF viewer, mobile PDF viewers) without losing formatting. Validation MUST be performed by testing in the main viewers listed (Adobe Reader, Chrome, Firefox, Safari, mobile). If PDF works correctly in these viewers, compatibility with 95%+ is assumed
- **SC-006**: When date fields (dataCriacao, dataAtualizacao) are omitted due to layout constraints, all essential product fields (nome, descricao, preco, quantidadeEstoque) are displayed with truncation when necessary. The ID field MUST NOT appear in PDF reports.
- **SC-008**: 100% of PDF reports omit both "id" and "ativo" fields from display
- **SC-009**: 100% of PDF reports have headers "Nome" and "Descrição" aligned to the left. The "ID" header MUST NOT appear in PDF reports.
- **SC-010**: 100% of PDF reports have headers "Preço" and "Qtd. Estoque" aligned to the right
- **SC-011**: 100% of PDF reports completely omit the ID column (both header and data). All other columns (Nome, Descrição, Preço, Qtd. Estoque, and optionally dates) are truncated with "..." suffix when content exceeds available column width.
- **SC-007**: PDF report generation time remains within existing performance constraints (within 30 seconds for up to 10,000 products per page) despite layout improvements. When there are more than 10,000 products, the system processes them across multiple pages, each page generated within the 30-second limit

## Assumptions

- A orientação paisagem é aplicada a todos os relatórios PDF gerados (não há opção de escolha entre retrato e paisagem)
- O sistema determina automaticamente quando omitir campos de data através de cálculo que verifica se todas as colunas cabem sem truncamento ou sobreposição, usando o tamanho real dos dados e larguras de fonte/cabeçalho (não há parâmetro de usuário para controlar isso)
- Campos essenciais (id, nome, descricao, preco, quantidadeEstoque) sempre aparecem no relatório PDF
- O campo "ativo" NÃO aparece no relatório PDF
- Cabeçalhos "ID", "Nome" e "Descrição" são alinhados à esquerda
- Cabeçalhos "Preço" e "Qtd. Estoque" são alinhados à direita
- Dados nas células seguem o mesmo alinhamento dos cabeçalhos (dados numéricos à direita, dados de texto conforme alinhamento do cabeçalho - à esquerda)
- Valores de ID no corpo do relatório DEVEM ser truncados quando excedem a largura disponível da coluna. O campo ID DEVE usar fonte padrão (10pt) e DEVE ser truncado com sufixo "..." quando não cabe na largura da coluna. IDs NÃO devem ter fonte reduzida nem quebra de linha - apenas truncamento. O truncamento DEVE ser baseado em cálculo de largura de texto para determinar a porção máxima do ID que cabe antes de adicionar o sufixo "..."
- Campos de data (dataCriacao, dataAtualizacao) são opcionais e podem ser omitidos quando necessário para melhorar layout
- O sistema usa truncamento com sufixo "..." para dados que excedem a largura disponível da coluna. O truncamento é baseado em cálculo de largura de texto usando fonte padrão (10pt). Células NÃO expandem verticalmente - apenas truncamento quando necessário
- As larguras das colunas são distribuídas proporcionalmente ao conteúdo médio de cada coluna, com mínimos garantidos para legibilidade. O algoritmo calcula a largura média necessária para cada coluna baseado no conteúdo real de todos os produtos, depois distribui o espaço restante proporcionalmente. Campos numéricos (preço, quantidade) têm largura fixa mínima; campos de texto (nome, descrição) recebem espaço proporcional ao conteúdo médio calculado
- Quando mesmo omitindo datas e usando truncamento os campos essenciais ainda não cabem adequadamente, o sistema reduz o tamanho da fonte até um mínimo legível (8pt), reduz espaçamento entre linhas, e como último recurso expande para múltiplas páginas mantendo cabeçalhos em cada página
- O relatório PDF mantém compatibilidade com endpoints existentes (mesma URL, mesmos parâmetros)
- A mudança de orientação não afeta outros aspectos do relatório (ordenação alfabética, filtros, etc.)
- O formato PDF gerado segue padrões PDF padrão para garantir compatibilidade com visualizadores
- As margens em paisagem são mantidas iguais às do formato retrato (50 pontos / 50f), aproveitando a maior largura em paisagem para mais espaço horizontal. O espaçamento entre linhas é 1.2 vezes o tamanho da fonte (1.2x) por padrão, com mínimo de 1.0x quando otimização de layout é necessária
