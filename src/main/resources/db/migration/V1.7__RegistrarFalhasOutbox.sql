ALTER TABLE laudos.evento_outbox ADD COLUMN IF NOT EXISTS proxima_tentativa TIMESTAMP;

ALTER TABLE laudos.evento_outbox ADD COLUMN IF NOT EXISTS ultimo_erro VARCHAR(500);

CREATE INDEX IF NOT EXISTS ix_evento_outbox_situacao_proxima ON laudos.evento_outbox (situacao, proxima_tentativa);
