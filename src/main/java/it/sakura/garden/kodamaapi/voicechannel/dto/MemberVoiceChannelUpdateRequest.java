package it.sakura.garden.kodamaapi.voicechannel.dto;

import it.sakura.garden.kodamaapi.voicechannel.model.MemberVoiceChannelType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Payload di modifica di una stanza vocale: autore e canale Discord non
 * cambiano.
 *
 * @param audienceId pubblico creato dallo stesso membro della stanza; {@code null} per tutta la community
 */
public record MemberVoiceChannelUpdateRequest(

        @NotNull(message = "type è obbligatorio")
        MemberVoiceChannelType type,

        @NotNull(message = "maxParticipants è obbligatorio")
        @PositiveOrZero(message = "maxParticipants non può essere negativo")
        @Max(value = MAX_PARTICIPANTS, message = "maxParticipants non può superare " + MAX_PARTICIPANTS)
        Integer maxParticipants,

        Integer audienceId) {

    /** Limite massimo di persone di un canale vocale Discord. */
    public static final int MAX_PARTICIPANTS = 99;
}
