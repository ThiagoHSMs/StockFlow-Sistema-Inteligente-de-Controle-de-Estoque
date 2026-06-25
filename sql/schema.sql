-- =========================================================================
-- StockFlow - Sistema Inteligente de Controle de Estoque
-- Script de criação do schema (DDL) - PostgreSQL
--
-- Observação: em ambiente de desenvolvimento, o Hibernate (ddl-auto=update)
-- já cria/atualiza essas tabelas automaticamente. Este script é fornecido
-- como referência de modelo de dados e para uso em ambientes onde a
-- geração automática de schema é desabilitada (ex.: produção).
-- =========================================================================

CREATE TABLE IF NOT EXISTS usuarios (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(60)  NOT NULL,
    password        VARCHAR(255) NOT NULL,
    nome            VARCHAR(150) NOT NULL,
    email           VARCHAR(150) NOT NULL,
    perfil          VARCHAR(20)  NOT NULL CHECK (perfil IN ('ADMIN', 'OPERADOR')),
    ativo           BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em       TIMESTAMP    NOT NULL DEFAULT NOW(),
    atualizado_em   TIMESTAMP,
    criado_por      VARCHAR(60),
    atualizado_por  VARCHAR(60),
    CONSTRAINT uk_usuarios_username UNIQUE (username),
    CONSTRAINT uk_usuarios_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS produtos (
    id              BIGSERIAL PRIMARY KEY,
    sku             VARCHAR(50)   NOT NULL,
    nome            VARCHAR(150)  NOT NULL,
    descricao       VARCHAR(500),
    categoria       VARCHAR(80)   NOT NULL,
    preco_compra    NUMERIC(12,2) NOT NULL CHECK (preco_compra >= 0),
    preco_venda     NUMERIC(12,2) NOT NULL CHECK (preco_venda >= 0),
    quantidade_atual INTEGER      NOT NULL CHECK (quantidade_atual >= 0),
    estoque_minimo  INTEGER       NOT NULL CHECK (estoque_minimo >= 0),
    criado_em       TIMESTAMP     NOT NULL DEFAULT NOW(),
    atualizado_em   TIMESTAMP,
    criado_por      VARCHAR(60),
    atualizado_por  VARCHAR(60),
    CONSTRAINT uk_produtos_sku UNIQUE (sku)
);

CREATE INDEX IF NOT EXISTS idx_produtos_nome ON produtos (nome);
CREATE INDEX IF NOT EXISTS idx_produtos_categoria ON produtos (categoria);

CREATE TABLE IF NOT EXISTS movimentacoes (
    id              BIGSERIAL PRIMARY KEY,
    produto_id      BIGINT       NOT NULL,
    tipo            VARCHAR(20)  NOT NULL CHECK (tipo IN ('ENTRADA', 'SAIDA', 'AJUSTE')),
    quantidade      INTEGER      NOT NULL CHECK (quantidade > 0),
    data            TIMESTAMP    NOT NULL DEFAULT NOW(),
    usuario_id      BIGINT       NOT NULL,
    observacao      VARCHAR(500),
    criado_em       TIMESTAMP    NOT NULL DEFAULT NOW(),
    atualizado_em   TIMESTAMP,
    criado_por      VARCHAR(60),
    atualizado_por  VARCHAR(60),
    CONSTRAINT fk_movimentacoes_produto FOREIGN KEY (produto_id) REFERENCES produtos (id),
    CONSTRAINT fk_movimentacoes_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
);

CREATE INDEX IF NOT EXISTS idx_movimentacoes_produto ON movimentacoes (produto_id);
CREATE INDEX IF NOT EXISTS idx_movimentacoes_usuario ON movimentacoes (usuario_id);
CREATE INDEX IF NOT EXISTS idx_movimentacoes_data ON movimentacoes (data);

-- =========================================================================
-- Modelo Entidade-Relacionamento (resumo textual)
--
--   usuarios (1) ────< (N) movimentacoes (N) >──── (1) produtos
--
--   - Um produto pode ter N movimentações (entrada/saída/ajuste).
--   - Um usuário pode ser responsável por N movimentações.
--   - Movimentações nunca são apagadas (histórico/auditoria imutável).
-- =========================================================================
