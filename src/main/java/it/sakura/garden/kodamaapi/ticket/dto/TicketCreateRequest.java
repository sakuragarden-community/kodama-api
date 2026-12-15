package it.sakura.garden.kodamaapi.ticket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Payload di apertura di un ticket.
 *
 * @param publicThreadId thread privato già creato dal bot per il membro
 */
public record TicketCreateRequest(

        @NotBlank(message = "memberDiscordId è obbligatorio")
        @Size(max = 32, message = "memberDiscordId non può superare i 32 caratteri")
        @Pattern(regexp = "\\d+", message = "memberDiscordId deve contenere solo cifre")
        String memberDiscordId,

        @NotBlank(message = "memberUsername è obbligatorio")
        @Size(max = 100, message = "memberUsername non può superare i 100 caratteri")
        String memberUsername,

        @NotNull(message = "sectionId è obbligatorio")
        Integer sectionId,

        @NotBlank(message = "reason è obbligatorio")
        @Size(max = REASON_MAX_LENGTH, message = "reason non può superare i " + REASON_MAX_LENGTH + " caratteri")
        String reason,

        @NotBlank(message = "publicThreadId è obbligatorio")
        @Size(max = 32, message = "publicThreadId non può superare i 32 caratteri")
        @Pattern(regexp = "\\d+", message = "publicThreadId deve contenere solo cifre")
        String publicThreadId) {

    public static final int REASON_MAX_LENGTH = 4000;
}
