CREATE TABLE tb_empresa (
    id   BIGSERIAL    PRIMARY KEY,
    nome VARCHAR(120) NOT NULL UNIQUE
);

CREATE TABLE tb_standard (
    id                    BIGSERIAL     PRIMARY KEY,
    empresa_id            BIGINT        NOT NULL REFERENCES tb_empresa (id),
    nome                  VARCHAR(120)  NOT NULL,
    tolerancia_percentual NUMERIC(5, 2) CHECK (tolerancia_percentual >= 0),
    UNIQUE (empresa_id, nome)
);

CREATE TABLE tb_metrica (
    id                  BIGSERIAL     PRIMARY KEY,
    standard_id         BIGINT        NOT NULL REFERENCES tb_standard (id) ON DELETE CASCADE,
    semana              INTEGER       NOT NULL CHECK (semana >= 1),
    peso_esperado_g     NUMERIC(8, 2) NOT NULL CHECK (peso_esperado_g > 0),
    peso_min_g          NUMERIC(8, 2),
    peso_max_g          NUMERIC(8, 2),
    energia_kj_ave_dia  NUMERIC(8, 2),
    consumo_g_ave_dia   NUMERIC(8, 2),
    consumo_acumulado_g NUMERIC(8, 2),
    UNIQUE (standard_id, semana),
    CONSTRAINT ck_metrica_faixa_completa
        CHECK ((peso_min_g IS NULL) = (peso_max_g IS NULL)),
    CONSTRAINT ck_metrica_esperado_na_faixa
        CHECK (peso_min_g IS NULL OR (peso_min_g <= peso_esperado_g AND peso_esperado_g <= peso_max_g)),
    CONSTRAINT ck_metrica_peso_min_positivo
        CHECK (peso_min_g > 0),
    CONSTRAINT ck_metrica_energia_nao_negativa
        CHECK (energia_kj_ave_dia >= 0),
    CONSTRAINT ck_metrica_consumo_nao_negativo
        CHECK (consumo_g_ave_dia >= 0),
    CONSTRAINT ck_metrica_acumulado_nao_negativo
        CHECK (consumo_acumulado_g >= 0)
);
