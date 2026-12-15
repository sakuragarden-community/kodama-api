-- Strumenti di moderazione: regolamento, log di moderazione e ticket di supporto.

-- Entità "RuleSet": set di regole pubblicato in un canale dedicato del server
-- (es. "Regole Fondamentali di Condotta"). "code" è l'identificativo del set in
-- "rules.json" del bot, usato per sincronizzarlo senza conoscerne l'id.
CREATE TABLE rule_sets
(
    id       SERIAL PRIMARY KEY,
    code     VARCHAR(50)  NOT NULL,
    name     VARCHAR(100) NOT NULL,
    position INTEGER      NOT NULL DEFAULT 0,

    CONSTRAINT uq_rule_sets_code UNIQUE (code)
);

-- Entità "Rule": articolo (numerico, es. "1") o comma (alfabetico, es. "a")
-- di un set di regole. La dipendenza di un comma dal proprio articolo sta in
-- "rule_relations".
CREATE TABLE rules
(
    id          SERIAL PRIMARY KEY,
    rule_set_id INTEGER     NOT NULL,
    article     VARCHAR(10) NOT NULL,
    content     TEXT        NOT NULL,

    CONSTRAINT fk_rules_rule_set FOREIGN KEY (rule_set_id) REFERENCES rule_sets (id)
);

CREATE INDEX idx_rules_rule_set_id ON rules (rule_set_id);

-- Relazione padre → figlio fra regole: un comma ha un solo articolo padre.
CREATE TABLE rule_relations
(
    parent_rule_id INTEGER NOT NULL,
    child_rule_id  INTEGER NOT NULL,

    CONSTRAINT pk_rule_relations PRIMARY KEY (child_rule_id),
    CONSTRAINT fk_rule_relations_parent FOREIGN KEY (parent_rule_id) REFERENCES rules (id) ON DELETE CASCADE,
    CONSTRAINT fk_rule_relations_child FOREIGN KEY (child_rule_id) REFERENCES rules (id) ON DELETE CASCADE,
    CONSTRAINT ck_rule_relations_not_self CHECK (parent_rule_id <> child_rule_id)
);

CREATE INDEX idx_rule_relations_parent_rule_id ON rule_relations (parent_rule_id);

-- Entità "Strike": infrazione commessa da un membro. I membri sono registrati
-- per Discord ID e username, e non come riferimento a "members", così il log
-- resta integro anche per chi ha lasciato il server o non è mai stato
-- registrato (es. le infrazioni migrate dal vecchio log scritto a mano, dove
-- l'ID e lo Staff che ha segnalato possono mancare).
-- "messages" è l'array JSON stringato dei messaggi segnalati e/o cancellati.
CREATE TABLE strikes
(
    id                SERIAL PRIMARY KEY,
    member_discord_id VARCHAR(32),
    member_username   VARCHAR(100) NOT NULL,
    committed_at      TIMESTAMPTZ  NOT NULL,
    staff_discord_id  VARCHAR(32),
    staff_username    VARCHAR(100),
    reason            TEXT         NOT NULL,
    severity          VARCHAR(16)  NOT NULL,
    messages          TEXT,

    CONSTRAINT ck_strikes_severity CHECK (severity IN ('MINOR', 'MODERATE', 'SEVERE'))
);

CREATE INDEX idx_strikes_member_discord_id ON strikes (member_discord_id);
CREATE INDEX idx_strikes_committed_at ON strikes (committed_at);

-- Regole infrante da un'infrazione. Una regola ancora citata da un'infrazione
-- non può essere eliminata.
CREATE TABLE strike_rules
(
    strike_id INTEGER NOT NULL,
    rule_id   INTEGER NOT NULL,

    CONSTRAINT pk_strike_rules PRIMARY KEY (strike_id, rule_id),
    CONSTRAINT fk_strike_rules_strike FOREIGN KEY (strike_id) REFERENCES strikes (id) ON DELETE CASCADE,
    CONSTRAINT fk_strike_rules_rule FOREIGN KEY (rule_id) REFERENCES rules (id)
);

CREATE INDEX idx_strike_rules_rule_id ON strike_rules (rule_id);

-- Entità "Penalty": provvedimento applicato per un'infrazione.
-- "duration_days" è la durata in giorni, se il provvedimento ne ha una.
CREATE TABLE penalties
(
    id            SERIAL PRIMARY KEY,
    strike_id     INTEGER     NOT NULL,
    type          VARCHAR(16) NOT NULL,
    duration_days INTEGER,

    CONSTRAINT fk_penalties_strike FOREIGN KEY (strike_id) REFERENCES strikes (id) ON DELETE CASCADE,
    CONSTRAINT ck_penalties_type CHECK (type IN ('WARNING', 'TIMEOUT', 'KICK', 'BAN')),
    CONSTRAINT ck_penalties_duration_positive CHECK (duration_days IS NULL OR duration_days > 0)
);

CREATE INDEX idx_penalties_strike_id ON penalties (strike_id);

-- Entità "Ticket": richiesta di supporto aperta da un membro. Il thread
-- pubblico è quello del membro, il privato quello dello Staff in modalità
-- proxy. "is_proxy" resta NULL finché nessuno dello Staff partecipa.
CREATE TABLE tickets
(
    id                SERIAL PRIMARY KEY,
    member_discord_id VARCHAR(32)  NOT NULL,
    member_username   VARCHAR(100) NOT NULL,
    section_id        INTEGER      NOT NULL,
    reason            TEXT         NOT NULL,
    is_proxy          BOOLEAN,
    is_open           BOOLEAN      NOT NULL DEFAULT TRUE,
    public_thread_id  VARCHAR(32)  NOT NULL,
    private_thread_id VARCHAR(32),
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_tickets_section FOREIGN KEY (section_id) REFERENCES sections (id),
    CONSTRAINT uq_tickets_public_thread_id UNIQUE (public_thread_id),
    CONSTRAINT uq_tickets_private_thread_id UNIQUE (private_thread_id)
);

CREATE INDEX idx_tickets_member_discord_id ON tickets (member_discord_id);

-- Membri dello Staff che partecipano a un ticket.
CREATE TABLE ticket_staff
(
    ticket_id  INTEGER      NOT NULL,
    discord_id VARCHAR(32)  NOT NULL,
    username   VARCHAR(100) NOT NULL,

    CONSTRAINT pk_ticket_staff PRIMARY KEY (ticket_id, discord_id),
    CONSTRAINT fk_ticket_staff_ticket FOREIGN KEY (ticket_id) REFERENCES tickets (id) ON DELETE CASCADE
);
