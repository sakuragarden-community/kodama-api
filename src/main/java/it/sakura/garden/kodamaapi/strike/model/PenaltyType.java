package it.sakura.garden.kodamaapi.strike.model;

/** Tipo di provvedimento applicato per un'infrazione. */
public enum PenaltyType {
    /** Richiamo in privato. */
    WARNING,
    /** Cancellazione da Discord dei messaggi registrati con l'infrazione. */
    DELETE_MESSAGES,
    /** Timeout: richiede una durata in giorni. */
    TIMEOUT,
    KICK,
    BAN
}
