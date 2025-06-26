-- Rename autoid → auto_id
ALTER TABLE fahrt RENAME COLUMN autoid TO auto_id;



-- Optional: Add comment for clarity
COMMENT ON COLUMN fahrt.auto_id IS 'FK to auto table';

