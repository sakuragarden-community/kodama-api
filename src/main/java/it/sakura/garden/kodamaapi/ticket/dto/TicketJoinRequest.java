package it.sakura.garden.kodamaapi.ticket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Partecipazione di un membro dello Staff a un ticket.
 *
 * @param proxy           {@code true} per partecipare in modalità proxy
 * @param privateThreadId thread dello Staff: obbligatorio in modalità proxy se
 *                        il ticket non ne ha ancora uno, altrimenti ignorato
 */
public record TicketJoinRequest(

        @NotBlank(message = "discordId è obbligatorio")
        @Size(max = 32, message = "discordId non può superare i 32 caratteri")
        @Pattern(regexp = "\\d+", message = "discordId deve contenere solo cifre")
        String discordId,

        @NotBlank(message = "username è obbligatorio")
        @Size(max = 100, message = "username non può superare i 100 caratteri")
        String username,

        @NotNull(message = "proxy è obbligatorio")
        Boolean proxy,

        @Size(max = 32, message = "privateThreadId non può superare i 32 caratteri")
        @Pattern(regexp = "\\d+", message = "privateThreadId deve contenere solo cifre")
        String privateThreadId) {
}
