-- Migrazione del vecchio log di moderazione (thread scritto a mano, vedi
-- kodama-docs/context/mod/moderation_logs.md) nelle tabelle "strikes",
-- "penalties" e "strike_rules".
--
-- DA ESEGUIRE DOPO "/setup entity:rules": le regole infrante sono indicate come
-- "<codice del set>:<riferimento>" (es. "fundamental:1a") e risolte sugli id
-- creati dal setup. Se una regola non esiste lo script si interrompe senza
-- scrivere nulla.
--
-- Idempotente: un'infrazione già presente (stesso membro, data e motivazione)
-- non viene reinserita. Dopo l'esecuzione, ripubblicare il log con
-- "/setup entity:strikes".
--
-- Criteri di trascrizione:
--   - "Nota"                → gravità lieve (MINOR) e penalità di richiamo (WARNING);
--   - "Strike"              → gravità media (MODERATE), grave (SEVERE) se il fatto è grave;
--   - "Ban diretto"         → gravità grave (SEVERE) e penalità BAN;
--   - penalità solo se scritte nel log ("richiamato", "time-out", "kick", "ban");
--   - date senza anno → 2026, alle 12:00 ora italiana; le date assenti o
--     approssimative sono stimate e segnalate nella motivazione;
--   - messaggi incriminati non trascritti → campo "messages" vuoto;
--   - Discord ID del membro e dello Staff non presenti nel log → NULL: le
--     infrazioni sono riconosciute da "/strike show" per username (vedi in fondo
--     per collegarle a mano a un Discord ID).

BEGIN;

CREATE TEMP TABLE legacy_strikes
(
    member_username TEXT        NOT NULL,
    committed_at    TIMESTAMPTZ NOT NULL,
    staff_username  TEXT,
    severity        TEXT        NOT NULL,
    -- "TIPO" o "TIPO:giorni"
    penalties       TEXT[]      NOT NULL,
    -- "<codice set>:<riferimento>"
    rules           TEXT[]      NOT NULL,
    reason          TEXT        NOT NULL
) ON COMMIT DROP;

INSERT INTO legacy_strikes (member_username, committed_at, staff_username, severity, penalties, rules, reason)
VALUES
    ('Dialga', '2026-02-27 12:00:00+01', NULL, 'MINOR', '{WARNING}', '{fundamental:1a}',
     'Nota 1: è entrata in call introducendo con "froci froci froci froci" citando testualmente. Ripresa immediatamente e per fortuna in call eravamo tra "amici", ma erano presenti anche persone che conosciamo da relativamente poco (seb, roxas).'),
    ('Endermangue', '2026-02-27 12:00:00+01', NULL, 'MINOR', '{WARNING}', '{fundamental:1a,fundamental:3a}',
     'Nota 1: ci è stato segnalato che è entrato in call e ha usato black humor senza farsi troppi problemi nell''utilizzo di termini come "frcio" e "ngro". È stato ripreso prontamente, ha chiesto scusa dicendo di non averci pensato. Terremo d''occhio.'),
    ('Roxas', '2026-03-04 12:00:00+01', NULL, 'MINOR', '{WARNING}', '{fundamental:2a}',
     'Nota 1 (da riprendere): ripetuto abbandono di vocal senza salutare e/o specificare il motivo.'),
    ('Roxas', '2026-03-05 12:00:00+01', NULL, 'MODERATE', '{WARNING}', '{social:2a}',
     '1° strike: streaming su Twitch di gioco (Overwatch) includendo membri del server in call senza chiedere loro il permesso, né avvisare in generale. Richiamato in privato (violazione della privacy dei membri del server).'),
    ('Dakedo', '2026-03-10 12:00:00+01', NULL, 'MODERATE', '{WARNING}', '{fundamental:2c}',
     '1° strike (richiamato): ripetuto uso di frasi sconclusionate/fuori contesto in quattro chiacchiere. Nota aggiuntiva: se ne è pure lamentato.'),
    ('20min', '2026-03-16 12:00:00+01', NULL, 'MODERATE', '{TIMEOUT:7}', '{fundamental:2c}',
     '2° strike (time-out applicato): ripetuto uso di frasi sconclusionate/fuori contesto in quattro chiacchiere. (Valutabile se ridurre il tempo di time-out, attualmente è una settimana.)'),
    ('Fiaba', '2026-04-23 12:00:00+02', NULL, 'MINOR', '{WARNING}', '{fundamental:6a}',
     'Nota 1: atteggiamento da troll/presa in giro/ostilità nei confronti di gente nuova, da tenere d''occhio.'),
    ('Fiaba', '2026-05-01 12:00:00+02', NULL, 'MODERATE', '{WARNING}', '{fundamental:6a}',
     'Strike 1: richiamato in privato per lo stesso motivo della nota 1 (atteggiamento da troll/presa in giro/ostilità nei confronti di gente nuova).'),
    ('LUX', '2026-05-12 12:00:00+02', NULL, 'SEVERE', '{BAN}', '{}',
     'Ban diretto: deciso dopo segnalazione di fatto molto pesante comunicatoci da un membro della community.'),
    ('Sanguinea', '2026-05-12 12:00:00+02', NULL, 'SEVERE', '{BAN}', '{}',
     'Ban diretto: associata a LUX.'),
    ('Fiaba', '2026-05-12 12:00:00+02', NULL, 'MODERATE', '{}', '{fundamental:6a,social:3b}',
     'Strike 2: comportamento insofferente verso gli altri, ragebait continuo, griefing ingiustificato verso Seb con prove in evidenza. (Data non indicata nel log originale: stimata dalla posizione nel log.)'),
    ('Fiaba', '2026-05-12 12:00:00+02', NULL, 'MODERATE', '{}', '{fundamental:6a,social:3b}',
     'Strike 3: comportamento insofferente verso gli altri, ragebait continuo, griefing ingiustificato verso Seb con prove in evidenza. (Data non indicata nel log originale: stimata dalla posizione nel log.)'),
    ('Pookie', '2026-05-09 12:00:00+02', NULL, 'MINOR', '{WARNING}', '{overwatch:2a,overwatch:2b,fundamental:3a}',
     'Nota 1: quitta dalla stanza senza salutare dopo essersi lamentato 10 minuti di fila del gioco, dando fastidio agli altri membri della stanza (si stava giocando a Overwatch). Incluse ripetute bestemmie, noncurante del fastidio che arrecava agli altri.'),
    ('diegoildisegnatore', '2026-05-31 12:00:00+02', NULL, 'MODERATE', '{}', '{}',
     'Strike 1: fornisce continuamente istruzioni erronee di moderazione.'),
    ('Pookie', '2026-06-03 12:00:00+02', NULL, 'MODERATE', '{WARNING}', '{overwatch:2a,overwatch:2b,fundamental:6a}',
     'Strike 1 (da riprendere in privato): bene o male le stesse cose della nota 1, in aggiunta a prese in giro nei confronti degli altri e permalosità eccessiva quando la gente gli risponde per le rime, sempre mantenendo toni scherzosi e ludici. Nessun modo di potersi confrontare per chiarire le situazioni: meglio una ripresa in privato diretta.'),
    ('Enderlady', '2026-06-03 12:00:00+02', NULL, 'MODERATE', '{WARNING}', '{fundamental:1a,fundamental:2b}',
     'Strike 1 (da riprendere in privato): diverse segnalazioni di comportamenti fastidiosi, tra cui il continuo e arbitrario misgender verso Sara che, nonostante sia stata corretta più volte, persiste. Inoltre prende a insulti chiunque le capiti a tiro senza averci confidenza alcuna. Durante un momento dedicato a discutere del ragequit di Pookie da una chiamata, ha alzato i toni con fare arrogante e prepotente, nonostante la presenza di un moderatore in chiamata. Altre voci riportano comportamenti non civili nel server.'),
    ('Sara', '2026-06-27 12:00:00+02', NULL, 'MODERATE', '{}', '{}',
     'Strike 1: abbandono del suo ruolo di helper senza preavviso e giustificazione valida. (Seguito da un ban diretto.)'),
    ('Denn', '2026-08-31 12:00:00+02', NULL, 'SEVERE', '{}', '{fundamental:1a}',
     'Strike 1: appena entrati 2 tedeschi nel server, in canale vocale e in presenza di altre persone, pensando di far ridere ha inneggiato al Führer. (Data approssimativa: "circa fine agosto".)'),
    ('Denn', '2026-08-31 12:00:00+02', NULL, 'MODERATE', '{WARNING}', '{fundamental:1a}',
     'Strike 2: appena entrato un ragazzino minorenne rumeno nel server, in canale vocale e in presenza di altre persone, pensando di far ridere ha iniziato a fare battute con l''accento rumeno; al richiamo si è infastidito e ha risposto male. Anche il ragazzo ha detto di essersi infastidito e ha smesso di entrare in canale vocale. (Data approssimativa: "circa fine agosto".)'),
    ('Sara', '2026-09-14 12:00:00+02', NULL, 'SEVERE', '{BAN}', '{}',
     'Ban permanente e irrevocabile: impossibilità di dialogo, possibilità di riscatto continuamente sprecate.'),
    ('Denn', '2026-09-20 12:00:00+02', NULL, 'SEVERE', '{BAN}', '{fundamental:6a}',
     'Strike 3 (ban): uso di atteggiamenti passivo-aggressivi e canzonatori. Dopo essere stato ripreso con educazione ha deciso di sbottare, ne segue il ban.'),
    ('Carciofino', '2026-09-24 12:00:00+02', NULL, 'SEVERE', '{BAN}', '{fundamental:3a,fundamental:1b}',
     'Ban diretto: bestemmie ripetute in canale vocale nonostante i richiami; discorsi di politica non richiesti; mancanza di rispetto agli altri membri della chiamata.'),
    ('Roxas', '2026-10-05 12:00:00+02', NULL, 'MODERATE', '{KICK}', '{fundamental:5b}',
     'Kick: invio in privato di spam scam (post "bitcoin di Mr. Beast"). Data la violazione del regolamento e il possibile account hackerato, ha ricevuto il kick. Potrà rientrare se dovesse recuperare l''account.'),
    ('Assiderare', '2026-11-11 12:00:00+01', NULL, 'MINOR', '{WARNING}', '{fundamental:2a,fundamental:2b}',
     'Nota 1: entra in call senza salutare, pone domande strane (chiede dei rapporti tra le persone presenti), insiste su tali domande e alle risposte reagisce in modo insofferente, lasciando poco dopo la call senza salutare. Da tenere d''occhio.'),
    ('Cerbiastrello', '2026-11-10 12:00:00+01', 'Alex', 'MODERATE', '{KICK,WARNING}', '{fundamental:5b,fundamental:8a}',
     'Strike 1 + nota: kick da Alex per spam in DM di server non affiliati al Sakura Garden; rientra in community annunciando in chat pubblica che "è stato buttato fuori dalla community senza motivo".'),
    ('MIKE', '2026-10-31 12:00:00+01', NULL, 'MINOR', '{WARNING}', '{}',
     'Nota 1: abbandona il ruolo di moderatore e membro dello Staff per motivi personali. (Data approssimativa: "fine ottobre/inizio novembre".)'),
    ('Leo', '2026-11-10 12:00:00+01', NULL, 'MINOR', '{WARNING}', '{}',
     'Nota 1: abbandona il ruolo di moderatore e membro dello Staff per asprezze personali con i membri dello Staff stesso (insieme a Punainenkuu).'),
    ('Punainenkuu', '2026-11-10 12:00:00+01', NULL, 'MINOR', '{WARNING}', '{}',
     'Nota 1: abbandona il ruolo di moderatore e membro dello Staff per asprezze personali con i membri dello Staff stesso (insieme a Leo).'),
    ('Assiderare', '2026-11-12 12:00:00+01', NULL, 'SEVERE', '{BAN}', '{fundamental:6a}',
     'Ban diretto: bannato a seguito di atteggiamenti fortemente troll e fastidiosi nei confronti di molteplici membri del Sakura.'),
    ('Cerbiastrello', '2026-11-12 12:00:00+01', NULL, 'MINOR', '{WARNING}', '{fundamental:8a}',
     'Nota 1: dopo la risposta di Alex sui motivi del kick, ha creato un post di presentazione per lamentarsi ulteriormente del fatto, dichiarando di "non aver avuto spiegazioni".');

-- Riferimento "<codice set>:<articolo><comma>" di ogni regola esistente.
CREATE TEMP TABLE legacy_rule_refs ON COMMIT DROP AS
SELECT rs.code || ':' || COALESCE(parent.article, '') || r.article AS ref, r.id
FROM rules r
         JOIN rule_sets rs ON rs.id = r.rule_set_id
         LEFT JOIN rule_relations rel ON rel.child_rule_id = r.id
         LEFT JOIN rules parent ON parent.id = rel.parent_rule_id;

DO
$$
    DECLARE
        missing   TEXT;
        legacy    RECORD;
        strike_id INTEGER;
        penalty   TEXT;
        inserted  INTEGER := 0;
        skipped   INTEGER := 0;
    BEGIN
        SELECT string_agg(DISTINCT ref, ', ')
        INTO missing
        FROM legacy_strikes, unnest(rules) AS ref
        WHERE ref NOT IN (SELECT legacy_rule_refs.ref FROM legacy_rule_refs);

        IF missing IS NOT NULL THEN
            RAISE EXCEPTION 'Regole non trovate: %. Eseguire prima "/setup entity:rules".', missing;
        END IF;

        FOR legacy IN SELECT * FROM legacy_strikes ORDER BY committed_at
            LOOP
                IF EXISTS (SELECT 1
                           FROM strikes s
                           WHERE s.member_username = legacy.member_username
                             AND s.committed_at = legacy.committed_at
                             AND s.reason = legacy.reason) THEN
                    skipped := skipped + 1;
                    CONTINUE;
                END IF;

                INSERT INTO strikes (member_discord_id, member_username, committed_at, staff_discord_id,
                                     staff_username, reason, severity, messages)
                VALUES (NULL, legacy.member_username, legacy.committed_at, NULL, legacy.staff_username,
                        legacy.reason, legacy.severity, NULL)
                RETURNING id INTO strike_id;

                FOREACH penalty IN ARRAY legacy.penalties
                    LOOP
                        INSERT INTO penalties (strike_id, type, duration_days)
                        VALUES (strike_id, split_part(penalty, ':', 1),
                                NULLIF(split_part(penalty, ':', 2), '')::INTEGER);
                    END LOOP;

                INSERT INTO strike_rules (strike_id, rule_id)
                SELECT strike_id, refs.id
                FROM legacy_rule_refs refs
                WHERE refs.ref = ANY (legacy.rules);

                inserted := inserted + 1;
            END LOOP;

        RAISE NOTICE 'Infrazioni migrate: %, già presenti: %', inserted, skipped;
    END
$$;

COMMIT;

-- Facoltativo: collegare le infrazioni migrate al Discord ID del membro, così
-- "/strike show" le riconosce anche se lo username cambia. Esempio:
--
-- UPDATE strikes
-- SET member_discord_id = '123456789012345678'
-- WHERE member_discord_id IS NULL
--   AND member_username = 'Roxas';
