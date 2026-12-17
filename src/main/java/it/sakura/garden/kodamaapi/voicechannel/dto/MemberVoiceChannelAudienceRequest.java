package it.sakura.garden.kodamaapi.voicechannel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Payload di creazione e modifica di un pubblico.
 *
 * <p>In modifica {@code memberDiscordId} deve essere quello di chi ha creato il
 * pubblico: i pubblici sono personali.
 *
 * @param label     nome del pubblico, mostrato nelle select del bot: max
 *                  {@value #LABEL_MAX_LENGTH} caratteri come la label di un'opzione Discord
 * @param usernames username Discord (non i soprannomi) dei membri del pubblico,
 *                  al massimo {@value #USERNAMES_MAX_SIZE} come le scelte di una
 *                  select Discord; i duplicati vengono ignorati
 */
public record MemberVoiceChannelAudienceRequest(

        @NotBlank(message = "memberDiscordId è obbligatorio")
        @Size(max = 32, message = "memberDiscordId non può superare i 32 caratteri")
        @Pattern(regexp = "\\d+", message = "memberDiscordId deve contenere solo cifre")
        String memberDiscordId,

        @NotBlank(message = "memberUsername è obbligatorio")
        @Size(max = 100, message = "memberUsername non può superare i 100 caratteri")
        String memberUsername,

        @NotBlank(message = "label è obbligatorio")
        @Size(max = LABEL_MAX_LENGTH, message = "label non può superare i " + LABEL_MAX_LENGTH + " caratteri")
        String label,

        @NotEmpty(message = "usernames deve contenere almeno un membro")
        @Size(max = USERNAMES_MAX_SIZE, message = "usernames non può contenere più di " + USERNAMES_MAX_SIZE + " membri")
        List<
                @NotBlank(message = "usernames non può contenere username vuoti")
                @Size(max = 32, message = "un username non può superare i 32 caratteri")
                @Pattern(regexp = "[^,]+", message = "un username non può contenere virgole")
                        String> usernames) {

    public static final int LABEL_MAX_LENGTH = 100;
    public static final int USERNAMES_MAX_SIZE = 25;
}
