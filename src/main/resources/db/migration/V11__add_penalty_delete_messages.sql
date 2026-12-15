-- Nuovo tipo di Penalty "DELETE_MESSAGES": cancellazione da Discord dei
-- messaggi registrati con l'infrazione.
ALTER TABLE penalties
    DROP CONSTRAINT ck_penalties_type;

ALTER TABLE penalties
    ADD CONSTRAINT ck_penalties_type CHECK (type IN ('WARNING', 'DELETE_MESSAGES', 'TIMEOUT', 'KICK', 'BAN'));
