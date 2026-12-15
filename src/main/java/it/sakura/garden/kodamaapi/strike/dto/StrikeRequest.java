package it.sakura.garden.kodamaapi.strike.dto;

import it.sakura.garden.kodamaapi.strike.model.StrikeSeverity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

/**
 * Payload di creazione e aggiornamento di un'infrazione, con i provvedimenti.
 *
 * @param committedAt momento dell'infrazione, l'istante della richiesta se omesso
 * @param messages    array JSON stringato dei messaggi segnalati e/o cancellati
 * @param ruleIds     regole infrante, anche nessuna
 * @param penalties   almeno un provvedimento
 */
public record StrikeRequest(

        @NotBlank(message = "memberDiscordId è obbligatorio")
        @Size(max = 32, message = "memberDiscordId non può superare i 32 caratteri")
        @Pattern(regexp = "\\d+", message = "memberDiscordId deve contenere solo cifre")
        String memberDiscordId,

        @NotBlank(message = "memberUsername è obbligatorio")
        @Size(max = 100, message = "memberUsername non può superare i 100 caratteri")
        String memberUsername,

        Instant committedAt,

        @NotBlank(message = "staffDiscordId è obbligatorio")
        @Size(max = 32, message = "staffDiscordId non può superare i 32 caratteri")
        @Pattern(regexp = "\\d+", message = "staffDiscordId deve contenere solo cifre")
        String staffDiscordId,

        @NotBlank(message = "staffUsername è obbligatorio")
        @Size(max = 100, message = "staffUsername non può superare i 100 caratteri")
        String staffUsername,

        @NotBlank(message = "reason è obbligatorio")
        @Size(max = REASON_MAX_LENGTH, message = "reason non può superare i " + REASON_MAX_LENGTH + " caratteri")
        String reason,

        @NotNull(message = "severity è obbligatorio")
        StrikeSeverity severity,

        @Size(max = MESSAGES_MAX_LENGTH, message = "messages non può superare i " + MESSAGES_MAX_LENGTH + " caratteri")
        String messages,

        List<@NotNull(message = "l'id di una regola non può essere nullo") Integer> ruleIds,

        @NotEmpty(message = "penalties deve contenere almeno un provvedimento")
        List<@Valid @NotNull(message = "un provvedimento non può essere nullo") PenaltyRequest> penalties) {

    public static final int REASON_MAX_LENGTH = 4000;
    public static final int MESSAGES_MAX_LENGTH = 200_000;
}
