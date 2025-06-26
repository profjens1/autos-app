-- src/test/resources/testdata/fahrt.sql

-- Fahrten im Jahr 2025 (UTC!)
INSERT INTO auto (id, kennzeichen, make, model, year) VALUES (1, 'B-AB123', 'VW', 'Golf', 2020);
INSERT INTO ziel (id, ort, beschreibung) VALUES (1, 'Berlin', 'Zentrum');

INSERT INTO fahrt (id, startzeit, ankunftszeit, anlass, auto_id, ziel_id, kmstart, kmende, kmgesamt)
VALUES
    (1, '2025-01-01T08:00:00Z', '2025-01-01T10:00:00Z', 'Neujahrsfahrt', 1, 1, 100, 150, 50),
    (2, '2025-06-15T12:00:00Z', '2025-06-15T13:00:00Z', 'Sommerfahrt', 1, 1, 200, 250, 50);
