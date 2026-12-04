CREATE TABLE tb_pesagem (
    id              BIGSERIAL     PRIMARY KEY,
    lote_id         BIGINT        NOT NULL REFERENCES tb_lote (id) ON DELETE RESTRICT,
    data            DATE          NOT NULL,
    peso_medio_g    NUMERIC(8, 2) NOT NULL CHECK (peso_medio_g > 0),
    tamanho_amostra INTEGER       CHECK (tamanho_amostra > 0),
    observacao      VARCHAR(500)
);

CREATE INDEX ix_pesagem_lote_data ON tb_pesagem (lote_id, data);

CREATE TABLE tb_mortalidade (
    id         BIGSERIAL    PRIMARY KEY,
    lote_id    BIGINT       NOT NULL REFERENCES tb_lote (id) ON DELETE RESTRICT,
    data       DATE         NOT NULL,
    quantidade INTEGER      NOT NULL CHECK (quantidade > 0),
    motivo     VARCHAR(160)
);

CREATE INDEX ix_mortalidade_lote_data ON tb_mortalidade (lote_id, data);
