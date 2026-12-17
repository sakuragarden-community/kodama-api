package it.sakura.garden.kodamaapi.voicechannel.dto;

import java.time.Instant;
import java.util.List;

/**
 * Proiezione di un pubblico esposta dalle API.
 *
 * @param label     nome del pubblico
 * @param usernames username Discord dei membri del pubblico, nell'ordine in cui sono stati salvati
 */
public record MemberVoiceChannelAudienceResponse(
        Integer id,
        String memberDiscordId,
        String memberUsername,
        String label,
        List<String> usernames,
        Instant createdAt) {
}
