CREATE TABLE IF NOT EXISTS laudos.regra_classificacao (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    versao INTEGER NOT NULL,
    tipo_exame VARCHAR(40) NOT NULL,
    resultado VARCHAR(40) NOT NULL,
    classificacao VARCHAR(20) NOT NULL,
    conduta VARCHAR(255) NOT NULL,
    prazo_meta_dias INTEGER,
    vigente_desde DATE NOT NULL,
    vigente_ate DATE,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_regra_versao_exame_resultado UNIQUE (versao, tipo_exame, resultado),
    CONSTRAINT ck_regra_prazo_meta_dias CHECK (prazo_meta_dias IS NULL OR prazo_meta_dias > 0),
    CONSTRAINT ck_regra_vigencia CHECK (vigente_ate IS NULL OR vigente_ate >= vigente_desde)
);

CREATE TABLE IF NOT EXISTS laudos.laudo (
    id UUID PRIMARY KEY,
    protocolo VARCHAR(60) NOT NULL,
    laboratorio_cnes VARCHAR(7) NOT NULL,
    paciente_cns VARCHAR(255) NOT NULL,
    municipio_ibge VARCHAR(7) NOT NULL,
    unidade_referencia_cnes VARCHAR(7) NOT NULL,
    tipo_exame VARCHAR(40) NOT NULL,
    resultado VARCHAR(40) NOT NULL,
    data_resultado DATE NOT NULL,
    data_recebimento TIMESTAMP NOT NULL,
    situacao VARCHAR(20) NOT NULL,
    classificacao VARCHAR(20),
    conduta VARCHAR(255),
    id_regra UUID,
    data_classificacao TIMESTAMP,
    CONSTRAINT uk_laudo_laboratorio_protocolo UNIQUE (laboratorio_cnes, protocolo),
    CONSTRAINT fk_laudo_regra FOREIGN KEY (id_regra) REFERENCES laudos.regra_classificacao (id)
);

CREATE INDEX IF NOT EXISTS ix_laudo_unidade_situacao ON laudos.laudo (unidade_referencia_cnes, situacao);

CREATE INDEX IF NOT EXISTS ix_laudo_classificacao_data ON laudos.laudo (classificacao, data_resultado);

CREATE TABLE IF NOT EXISTS laudos.evento_outbox (
    id UUID PRIMARY KEY,
    id_laudo UUID NOT NULL,
    topico VARCHAR(100) NOT NULL,
    tipo VARCHAR(60) NOT NULL,
    chave VARCHAR(100) NOT NULL,
    payload JSONB NOT NULL,
    situacao VARCHAR(20) NOT NULL,
    tentativas INTEGER NOT NULL DEFAULT 0,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_publicacao TIMESTAMP,
    CONSTRAINT fk_evento_outbox_laudo FOREIGN KEY (id_laudo) REFERENCES laudos.laudo (id)
);

CREATE INDEX IF NOT EXISTS ix_evento_outbox_situacao_data ON laudos.evento_outbox (situacao, data_criacao);
