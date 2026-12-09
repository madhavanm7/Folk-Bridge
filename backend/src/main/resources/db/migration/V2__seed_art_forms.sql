-- FolkBridge — seed the 10 traditional Tamil Nadu art forms.
-- Idempotent: safe to re-run.

INSERT INTO art_forms (name, description) VALUES
    ('Therukoothu', 'Traditional street theatre form of Tamil Nadu'),
    ('Karagattam', 'Folk dance performed with a pot balanced on the head'),
    ('Oyilattam', 'Folk dance performed with graceful, acrobatic movements'),
    ('Silambam', 'Traditional martial art using a staff'),
    ('Parai Attam', 'Dance performed to the rhythm of the parai drum'),
    ('Kaliyal / Poikkal Kudirai Attam', 'Dummy horse dance'),
    ('Mayilattam', 'Peacock dance'),
    ('Villu Paattu', 'Bow song / musical storytelling'),
    ('Kummi', 'Traditional women folk dance'),
    ('Thappattam', 'Frame drum folk dance')
ON DUPLICATE KEY UPDATE id = id;
