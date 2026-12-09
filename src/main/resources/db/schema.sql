-- =============================================================
-- Loja Web - esquema do banco de dados (PostgreSQL)
-- Executado automaticamente na inicialização da aplicação
-- (DatabaseInitializer). Pode ser executado várias vezes.
-- Observação: comandos com blocos DO ficam em uma única linha,
-- pois o script é dividido por ";" no fim de cada linha.
-- =============================================================

CREATE TABLE IF NOT EXISTS usuario (
    id     SERIAL PRIMARY KEY,
    nome   VARCHAR(100) NOT NULL,
    email  VARCHAR(150) NOT NULL UNIQUE,
    senha  CHAR(64)     NOT NULL,
    ativo  BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS produto (
    id        SERIAL PRIMARY KEY,
    nome      VARCHAR(100)  NOT NULL,
    descricao VARCHAR(255),
    preco     NUMERIC(10,2) NOT NULL CHECK (preco >= 0),
    ativo     BOOLEAN       NOT NULL DEFAULT TRUE
);

-- Migração de bancos criados pela versão anterior do projeto
DO $$ BEGIN IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name = 'usuario' AND column_name = 'senha_hash') THEN ALTER TABLE usuario RENAME COLUMN senha_hash TO senha; END IF; END $$;
ALTER TABLE usuario ADD COLUMN IF NOT EXISTS ativo BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE produto ADD COLUMN IF NOT EXISTS ativo BOOLEAN NOT NULL DEFAULT TRUE;
-- O carrinho agora fica somente na HttpSession
DROP TABLE IF EXISTS carrinho_item;

CREATE TABLE IF NOT EXISTS pedido (
    id         SERIAL PRIMARY KEY,
    usuario_id INTEGER       NOT NULL,
    data_hora  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total      NUMERIC(10,2) NOT NULL CHECK (total >= 0),
    CONSTRAINT fk_pedido_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
);

CREATE TABLE IF NOT EXISTS pedido_item (
    id             SERIAL PRIMARY KEY,
    pedido_id      INTEGER       NOT NULL,
    produto_id     INTEGER       NOT NULL,
    quantidade     INTEGER       NOT NULL CHECK (quantidade > 0),
    preco_unitario NUMERIC(10,2) NOT NULL CHECK (preco_unitario >= 0),
    CONSTRAINT fk_item_pedido  FOREIGN KEY (pedido_id)  REFERENCES pedido (id),
    CONSTRAINT fk_item_produto FOREIGN KEY (produto_id) REFERENCES produto (id)
);

CREATE INDEX IF NOT EXISTS idx_pedido_usuario ON pedido (usuario_id);
CREATE INDEX IF NOT EXISTS idx_pedido_item_pedido ON pedido_item (pedido_id);

-- Dados iniciais
INSERT INTO produto (id, nome, descricao, preco, ativo) VALUES
    (1, 'Notebook', 'Notebook para trabalho e estudos.', 3500.00, TRUE),
    (2, 'Mouse', 'Mouse óptico USB para uso diário.', 80.00, TRUE),
    (3, 'Teclado Mecânico', 'Teclado mecânico para produtividade.', 250.00, TRUE),
    (4, 'Monitor', 'Monitor para estação de trabalho.', 1200.00, TRUE),
    (5, 'Headset', 'Headset para aulas, reuniões e jogos.', 180.00, TRUE),
    (6, 'Impressora (fora de linha)', 'Produto inativo: não aparece na listagem.', 900.00, FALSE)
ON CONFLICT (id) DO NOTHING;

SELECT setval('produto_id_seq', (SELECT MAX(id) FROM produto));

-- Senhas armazenadas como hash SHA-256 (todas: 1234567)
INSERT INTO usuario (id, nome, email, senha, ativo) VALUES
    (1, 'Jesse', 'jesse@email.com',
     '8bb0cf6eb9b17d0f7d22b456f121257dc1254e1f01665370476383ea776df414', TRUE),
    (2, 'Maria Oliveira', 'maria@email.com',
     '8bb0cf6eb9b17d0f7d22b456f121257dc1254e1f01665370476383ea776df414', TRUE),
    (3, 'Usuário Inativo', 'inativo@email.com',
     '8bb0cf6eb9b17d0f7d22b456f121257dc1254e1f01665370476383ea776df414', FALSE)
ON CONFLICT (id) DO UPDATE SET
    nome = EXCLUDED.nome, email = EXCLUDED.email, senha = EXCLUDED.senha, ativo = EXCLUDED.ativo;

SELECT setval('usuario_id_seq', (SELECT MAX(id) FROM usuario));
