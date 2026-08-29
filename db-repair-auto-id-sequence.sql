-- ============================================================
-- Fix: auto.id hatte als einzige Tabelle keinen Default.
-- Die Entity deklariert @GeneratedValue(strategy = IDENTITY), Hibernate
-- laesst die Spalte im INSERT also weg und erwartet, dass die Datenbank
-- den Wert liefert. Ohne Default schlug jedes Anlegen mit
-- "null value in column id violates not-null constraint" fehl.
--
-- Loesung wie bei den sieben Schwestertabellen (fahrer_seq, fahrt_seq,
-- ziele_seq, ...): eigene Sequence als Spalten-Default, OWNED BY der
-- Spalte, damit sie mit der Tabelle zusammen geloescht wuerde.
-- Idempotent.
-- ============================================================
BEGIN;

CREATE SEQUENCE IF NOT EXISTS auto_id_seq AS bigint;

-- Sequence auf den hoechsten vergebenen Wert setzen, damit der naechste
-- Aufruf max(id)+1 liefert und nicht mit Bestandsdaten kollidiert.
SELECT setval('auto_id_seq', COALESCE((SELECT MAX(id) FROM auto), 0), true);

ALTER TABLE auto ALTER COLUMN id SET DEFAULT nextval('auto_id_seq');
ALTER SEQUENCE auto_id_seq OWNED BY auto.id;

COMMIT;

\echo '--- Kontrolle: Default gesetzt? ---'
SELECT column_name, coalesce(column_default,'(KEINER)') AS default_wert
FROM information_schema.columns
WHERE table_schema='public' AND table_name='auto' AND column_name='id';

\echo '--- Kontrolle: naechster Wert ---'
SELECT last_value AS sequence_steht_auf FROM auto_id_seq;

-- ------------------------------------------------------------
-- Hintergrund und Status
--
-- Angewendet auf js-fb5 (autosdb) am 29.08.2026.
-- Backup davor: ~/autosdb_vor_sequence_fix_2026-08-29_18-24.sql
--
-- Warum trat der Fehler nur bei "auto" auf?
--   Die Tabelle stammt aus dem Legacy-Import, nicht aus Hibernate.
--   Auf einer frisch angelegten Datenbank wuerde ddl-auto=update die
--   Spalte fuer GenerationType.IDENTITY korrekt als bigserial anlegen -
--   deshalb ist dies eine einmalige Reparatur des Bestands und KEIN
--   Codefehler in der Entity.
--
-- Verifiziert am 29.08.2026:
--   - INSERT ohne id vergibt die naechste ID  -> ok
--   - Anlegen ueber die Weboberflaeche (POST /app/autos/save) -> ok, id 7
--   - Testzeile anschliessend wieder entfernt
--
-- NICHT angefasst: die Legacy-Tabelle eo_pk_table (Spalte pk je Entitaet).
--   Sie wird von keiner Codestelle gelesen und ist damit vestigial.
--   Fuer "Auto" steht dort weiterhin 5; der Wert laeuft ab jetzt
--   auseinander, weil die Sequence die IDs vergibt. Das ist folgenlos,
--   solange kein Altsystem mehr auf die Datenbank schreibt (aktuell
--   verbindet sich ausschliesslich die Spring-Boot-App).
-- ------------------------------------------------------------
