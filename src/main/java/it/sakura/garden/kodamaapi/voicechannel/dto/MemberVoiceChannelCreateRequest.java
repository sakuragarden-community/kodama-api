package it.sakura.garden.kodamaapi.voicechannel.dto;

import it.sakura.garden.kodamaapi.voicechannel.model.MemberVoiceChannelType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Payload di registrazione di una stanza vocale, già creata dal bot.
 *
 * @param maxParticipants numero massimo di partecipanti, da 0 (nessun limite) a
 *                        {@value MemberVoiceChannelUpdateRequest#MAX_PARTICIPANTS} come su Discord
 * @param audienceId      pubblico che può entrare nella stanza, creato dallo stesso
 *                        membro; {@code null} per tutta la community
 */
public record MemberVoiceChannelCreateRequest(

        @NotBlank(message = "memberDiscordId è obbligatorio")
        @Size(max = 32, message = "memberDiscordId non può superare i 32 caratteri")
        @Pattern(regexp = "\\d+", message = "memberDiscordId deve contenere solo cifre")
        String memberDiscordId,

        @NotBlank(message = "memberUsername è obbligatorio")
        @Size(max = 100, message = "memberUsername non può superare i 100 caratteri")
        String memberUsername,

        @NotNull(message = "type è obbligatorio")
        MemberVoiceChannelType type,

        @NotNull(message = "maxParticipants è obbligatorio")
        @PositiveOrZero(message = "maxParticipants non può essere negativo")
        @Max(value = MemberVoiceChannelUpdateRequest.MAX_PARTICIPANTS,
                message = "maxParticipants non può superare " + MemberVoiceChannelUpdateRequest.MAX_PARTICIPANTS)
        Integer maxParticipants,

        Integer audienceId,

        @NotBlank(message = "discordChannelId è obbligatorio")
        @Size(max = 32, message = "discordChannelId non può superare i 32 caratteri")
        @Pattern(regexp = "\\d+", message = "discordChannelId deve contenere solo cifre")
        String discordChannelId) {
}
