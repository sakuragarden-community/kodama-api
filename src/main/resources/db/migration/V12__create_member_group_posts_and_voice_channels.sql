-- Funzioni della community: annunci di "Cerca Gruppo", stanze di "Crea Vocale"
-- e pubblici di "Crea Pubblico". Come per i ticket, i membri sono registrati
-- per Discord ID e username e non come riferimento a "members".

-- Entità "MemberGroupPost": annuncio pubblicato nel canale del cerca gruppo.
-- Il thread dell'annuncio nasce dal messaggio e ne condivide l'ID, quindi
-- "discord_thread_id" identifica sia il thread sia il messaggio.
-- "game" è il valore del gioco scelto dal bot, presente solo negli annunci di
-- tipo GAMES.
CREATE TABLE member_group_posts
(
    id                SERIAL PRIMARY KEY,
    member_discord_id VARCHAR(32)  NOT NULL,
    member_username   VARCHAR(100) NOT NULL,
    type              VARCHAR(16)  NOT NULL,
    game              VARCHAR(50),
    content           TEXT         NOT NULL,
    discord_thread_id VARCHAR(32)  NOT NULL,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_member_group_posts_discord_thread_id UNIQUE (discord_thread_id),
    CONSTRAINT ck_member_group_posts_type CHECK (type IN ('SOCIAL', 'ART', 'GAMES')),
    CONSTRAINT ck_member_group_posts_game CHECK ((type = 'GAMES') = (game IS NOT NULL))
);

CREATE INDEX idx_member_group_posts_member_discord_id ON member_group_posts (member_discord_id);
CREATE INDEX idx_member_group_posts_created_at ON member_group_posts (created_at);

-- Entità "MemberVoiceChannelAudience": pubblico personale di un membro, cioè
-- l'elenco degli username Discord (non i soprannomi) separati da virgola.
CREATE TABLE member_voice_channel_audiences
(
    id                SERIAL PRIMARY KEY,
    member_discord_id VARCHAR(32)  NOT NULL,
    member_username   VARCHAR(100) NOT NULL,
    usernames         TEXT         NOT NULL,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_member_voice_channel_audiences_member_discord_id ON member_voice_channel_audiences (member_discord_id);

-- Entità "MemberVoiceChannel": stanza vocale creata da un membro. Senza
-- pubblico ("audience_id" NULL) la stanza è aperta a tutta la community; un
-- pubblico usato da una stanza non può essere eliminato.
CREATE TABLE member_voice_channels
(
    id                 SERIAL PRIMARY KEY,
    member_discord_id  VARCHAR(32)  NOT NULL,
    member_username    VARCHAR(100) NOT NULL,
    type               VARCHAR(16)  NOT NULL,
    max_participants   INTEGER      NOT NULL,
    audience_id        INTEGER,
    discord_channel_id VARCHAR(32)  NOT NULL,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_member_voice_channels_audience FOREIGN KEY (audience_id)
        REFERENCES member_voice_channel_audiences (id),
    CONSTRAINT uq_member_voice_channels_discord_channel_id UNIQUE (discord_channel_id),
    CONSTRAINT ck_member_voice_channels_type CHECK (type IN ('CHILL', 'NSFW', 'FOCUS')),
    CONSTRAINT ck_member_voice_channels_max_participants CHECK (max_participants BETWEEN 0 AND 99)
);

CREATE INDEX idx_member_voice_channels_member_discord_id ON member_voice_channels (member_discord_id);
CREATE INDEX idx_member_voice_channels_audience_id ON member_voice_channels (audience_id);
