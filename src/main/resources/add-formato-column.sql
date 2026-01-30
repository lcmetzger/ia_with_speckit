-- Script SQL para adicionar a coluna 'formato' na tabela 'relatorios'
-- Execute este script via H2 Console caso a coluna não exista no banco de dados
-- Acesse: http://localhost:8080/h2-console
-- JDBC URL: jdbc:h2:file:./data/produtosdb
-- Username: sa
-- Password: (vazio)

-- Passo 1: Verificar se a coluna já existe (execute manualmente se necessário)
-- SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS 
-- WHERE TABLE_NAME = 'RELATORIOS' AND COLUMN_NAME = 'FORMATO';

-- Passo 2: Se a coluna não existir, adicionar com valor padrão
-- Isso permite que registros existentes recebam o valor padrão 'CSV'
ALTER TABLE relatorios ADD COLUMN IF NOT EXISTS formato VARCHAR(10) DEFAULT 'CSV';

-- Passo 3: Atualizar registros existentes que possam ter NULL (se houver)
UPDATE relatorios SET formato = 'CSV' WHERE formato IS NULL;

-- Passo 4: Tornar a coluna NOT NULL (após garantir que todos têm valor)
-- NOTA: No H2, isso pode requerer recriação da tabela. Se falhar, 
-- você pode precisar deletar a tabela e deixar o Hibernate recriá-la.
-- ALTER TABLE relatorios ALTER COLUMN formato SET NOT NULL;

-- Alternativa: Se os passos acima falharem, você pode:
-- 1. Fazer backup dos dados (se houver)
-- 2. Deletar a tabela: DROP TABLE relatorios;
-- 3. Reiniciar a aplicação para o Hibernate recriar a tabela
