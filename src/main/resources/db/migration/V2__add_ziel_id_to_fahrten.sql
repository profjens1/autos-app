ALTER TABLE fahrten ADD COLUMN ziel_id BIGINT;
ALTER TABLE fahrten ADD CONSTRAINT fk_fahrten_ziele FOREIGN KEY (ziel_id) REFERENCES ziele(id);
