-- "max_participants" e "is_open" passano da Event a EventTemplate: la stessa
-- tipologia di evento può avere template con limiti e modalità di accesso
-- diversi. I template esistenti ereditano i valori del proprio evento, poi le
-- colonne diventano obbligatorie e vengono rimosse da "events".
ALTER TABLE event_templates
    ADD COLUMN max_participants INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN is_open          BOOLEAN;

UPDATE event_templates t
SET max_participants = e.max_participants,
    is_open          = e.is_open
FROM events e
WHERE e.id = t.event_id;

ALTER TABLE event_templates
    ALTER COLUMN is_open SET NOT NULL,
    ADD CONSTRAINT ck_event_templates_max_participants_non_negative CHECK (max_participants >= 0);

ALTER TABLE events
    DROP CONSTRAINT ck_events_max_participants_non_negative,
    DROP COLUMN max_participants,
    DROP COLUMN is_open;
