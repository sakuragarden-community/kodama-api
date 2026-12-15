package it.sakura.garden.kodamaapi.strike.model;

/** Tipo di provvedimento applicato per un'infrazione. */
public enum PenaltyType {
    /** Richiamo in privato. */
    WARNING,
    /** Timeout: richiede una durata in giorni. */
    TIMEOUT,
    KICK,
    BAN
}
