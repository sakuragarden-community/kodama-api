package it.sakura.garden.kodamaapi.strike.dto;

import it.sakura.garden.kodamaapi.strike.model.PenaltyType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Provvedimento da applicare per un'infrazione.
 *
 * @param durationDays durata in giorni: obbligatoria per {@code TIMEOUT},
 *                     facoltativa per gli altri tipi
 */
public record PenaltyRequest(

        @NotNull(message = "type è obbligatorio")
        PenaltyType type,

        @Positive(message = "durationDays deve essere maggiore di zero")
        Integer durationDays) {
}
