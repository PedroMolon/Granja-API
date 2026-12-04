CREATE TABLE tb_lote (
    id                 BIGSERIAL    PRIMARY KEY,
    standard_id        BIGINT       NOT NULL REFERENCES tb_standard (id),
    codigo             VARCHAR(60)  NOT NULL,
    data_alojamento    DATE         NOT NULL,
    quantidade_inicial INTEGER      NOT NULL CHECK (quantidade_inicial > 0),
    status             VARCHAR(20)  NOT NULL DEFAULT 'ATIVO' CHECK (status IN ('ATIVO', 'FINALIZADO')),
    data_finalizacao   DATE,
    galpao             VARCHAR(60),
    origem             VARCHAR(120),
    CONSTRAINT ck_lote_finalizacao_coerente
        CHECK ((status = 'FINALIZADO') = (data_finalizacao IS NOT NULL)),
    CONSTRAINT ck_lote_finalizacao_apos_alojamento
        CHECK (data_finalizacao IS NULL OR data_finalizacao >= data_alojamento),
    CONSTRAINT ck_lote_codigo_nao_vazio
        CHECK (btrim(codigo) <> '')
);

CREATE UNIQUE INDEX ux_lote_codigo ON tb_lote (upper(btrim(codigo)));
