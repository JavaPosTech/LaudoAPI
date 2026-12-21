ALTER TABLE laudos.laudo ADD COLUMN IF NOT EXISTS paciente_cns_hash VARCHAR(64);

CREATE INDEX IF NOT EXISTS ix_laudo_paciente_cns_hash ON laudos.laudo (paciente_cns_hash);
