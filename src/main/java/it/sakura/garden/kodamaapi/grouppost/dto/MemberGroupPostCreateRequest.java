package it.sakura.garden.kodamaapi.grouppost.dto;

import it.sakura.garden.kodamaapi.grouppost.model.MemberGroupPostType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Payload di registrazione di un annuncio del cerca gruppo, già pubblicato
 * dal bot.
 *
 * @param game            valore del gioco scelto: obbligatorio per gli annunci
 *                        {@link MemberGroupPostType#GAMES}, assente per gli altri
 * @param discordThreadId thread dell'annuncio, con lo stesso ID del messaggio
 */
public record MemberGroupPostCreateRequest(

        @NotBlank(message = "memberDiscordId è obbligatorio")
        @Size(max = 32, message = "memberDiscordId non può superare i 32 caratteri")
        @Pattern(regexp = "\\d+", message = "memberDiscordId deve contenere solo cifre")
        String memberDiscordId,

        @NotBlank(message = "memberUsername è obbligatorio")
        @Size(max = 100, message = "memberUsername non può superare i 100 caratteri")
        String memberUsername,

        @NotNull(message = "type è obbligatorio")
        MemberGroupPostType type,

        @Size(max = 50, message = "game non può superare i 50 caratteri")
        String game,

        @NotBlank(message = "content è obbligatorio")
        @Size(max = MemberGroupPostUpdateRequest.CONTENT_MAX_LENGTH,
                message = "content non può superare i " + MemberGroupPostUpdateRequest.CONTENT_MAX_LENGTH + " caratteri")
        String content,

        @NotBlank(message = "discordThreadId è obbligatorio")
        @Size(max = 32, message = "discordThreadId non può superare i 32 caratteri")
        @Pattern(regexp = "\\d+", message = "discordThreadId deve contenere solo cifre")
        String discordThreadId) {
}
