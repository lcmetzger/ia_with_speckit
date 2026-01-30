-- Script de migração para adicionar coluna 'formato' na tabela 'relatorios'
-- Execute via H2 Console: http://localhost:8080/h2-console
-- JDBC URL: jdbc:h2:file:./data/produtosdb
-- Username: sa
-- Password: (vazio)

-- SOLUÇÃO RÁPIDA: Se você não tem dados importantes na tabela relatorios,
-- simplesmente delete a tabela e deixe o Hibernate recriá-la:
-- DROP TABLE IF EXISTS relatorios;

-- SOLUÇÃO COM DADOS: Se você tem dados importantes, execute os passos abaixo:

-- 1. Adicionar coluna como nullable primeiro
ALTER TABLE relatorios ADD COLUMN formato VARCHAR(10);

-- 2. Atualizar todos os registros existentes com valor padrão
UPDATE relatorios SET formato = 'CSV' WHERE formato IS NULL;

-- 3. Tornar a coluna NOT NULL (pode falhar no H2 se houver dados)
-- Se este passo falhar, você precisará recriar a tabela
ALTER TABLE relatorios ALTER COLUMN formato SET NOT NULL;

-- 4. Adicionar constraint CHECK (opcional, mas recomendado)
ALTER TABLE relatorios ADD CONSTRAINT chk_formato CHECK (formato IN ('CSV', 'PDF'));
