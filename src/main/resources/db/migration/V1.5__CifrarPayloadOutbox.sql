ALTER TABLE laudos.evento_outbox ALTER COLUMN payload TYPE TEXT USING payload::text;
