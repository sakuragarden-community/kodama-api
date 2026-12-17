package it.sakura.garden.kodamaapi.voicechannel.mapper;

import it.sakura.garden.kodamaapi.common.mapper.EntityMapper;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelAudienceRequest;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelAudienceResponse;
import it.sakura.garden.kodamaapi.voicechannel.model.MemberVoiceChannelAudience;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Mapper fra {@link MemberVoiceChannelAudience} e i suoi DTO: converte la
 * lista degli username nel testo separato da virgola salvato sul database.
 */
@Component
public class MemberVoiceChannelAudienceMapper implements EntityMapper<MemberVoiceChannelAudience,
        MemberVoiceChannelAudienceRequest, MemberVoiceChannelAudienceRequest, MemberVoiceChannelAudienceResponse> {

    @Override
    public MemberVoiceChannelAudience toEntity(MemberVoiceChannelAudienceRequest request) {
        return new MemberVoiceChannelAudience(request.memberDiscordId(), request.memberUsername(),
                request.label().strip(), joinUsernames(request.usernames()));
    }

    /** Il creatore non cambia: si aggiornano il suo username, se nel frattempo è cambiato, il nome e i membri. */
    @Override
    public void merge(MemberVoiceChannelAudience audience, MemberVoiceChannelAudienceRequest request) {
        audience.setMemberUsername(request.memberUsername());
        audience.setLabel(request.label().strip());
        audience.setUsernames(joinUsernames(request.usernames()));
    }

    @Override
    public MemberVoiceChannelAudienceResponse toResponse(MemberVoiceChannelAudience audience) {
        return new MemberVoiceChannelAudienceResponse(audience.getId(), audience.getMemberDiscordId(),
                audience.getMemberUsername(), audience.getLabel(), splitUsernames(audience.getUsernames()), audience.getCreatedAt());
    }

    /**
     * Normalizza gli username come li salva Discord (minuscoli, senza la
     * {@code @} iniziale) e li unisce senza duplicati, nell'ordine ricevuto.
     */
    private static String joinUsernames(List<String> usernames) {
        return String.join(MemberVoiceChannelAudience.USERNAME_SEPARATOR, usernames.stream()
                .map(username -> username.strip().replaceFirst("^@", "").toLowerCase(Locale.ROOT))
                .filter(username -> !username.isEmpty())
                .distinct()
                .toList());
    }

    private static List<String> splitUsernames(String usernames) {
        return Arrays.stream(usernames.split(MemberVoiceChannelAudience.USERNAME_SEPARATOR))
                .filter(username -> !username.isBlank())
                .toList();
    }
}
