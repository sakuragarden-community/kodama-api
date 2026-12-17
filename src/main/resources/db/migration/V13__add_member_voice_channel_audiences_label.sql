-- Nome del pubblico, con cui il membro lo riconosce nella select di "Crea Vocale".
-- Ai pubblici già creati si assegnano come nome i loro username, troncati.
ALTER TABLE member_voice_channel_audiences
    ADD COLUMN label VARCHAR(100);

UPDATE member_voice_channel_audiences
SET label = LEFT(REPLACE(usernames, ',', ', '), 100);

ALTER TABLE member_voice_channel_audiences
    ALTER COLUMN label SET NOT NULL;
