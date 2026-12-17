package it.sakura.garden.kodamaapi.voicechannel.dto;

import it.sakura.garden.kodamaapi.voicechannel.model.MemberVoiceChannelType;

import java.time.Instant;

/**
 * Proiezione di una stanza vocale esposta dalle API.
 *
 * @param audienceId pubblico della stanza, {@code null} se è aperta a tutta la community
 */
public record MemberVoiceChannelResponse(
        Integer id,
        String memberDiscordId,
        String memberUsername,
        MemberVoiceChannelType type,
        int maxParticipants,
        Integer audienceId,
        String discordChannelId,
        Instant createdAt) {
}
