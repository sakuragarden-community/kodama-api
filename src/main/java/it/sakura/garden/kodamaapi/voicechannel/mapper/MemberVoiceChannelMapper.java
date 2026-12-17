package it.sakura.garden.kodamaapi.voicechannel.mapper;

import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelCreateRequest;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelResponse;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelUpdateRequest;
import it.sakura.garden.kodamaapi.voicechannel.model.MemberVoiceChannel;
import it.sakura.garden.kodamaapi.voicechannel.model.MemberVoiceChannelAudience;
import org.springframework.stereotype.Component;

/**
 * Factory e proiettore per {@link MemberVoiceChannel}. Non implementa
 * {@code EntityMapper}: il pubblico referenziato arriva dal service.
 */
@Component
public class MemberVoiceChannelMapper {

    public MemberVoiceChannel toEntity(MemberVoiceChannelCreateRequest request, MemberVoiceChannelAudience audience) {
        return new MemberVoiceChannel(request.memberDiscordId(), request.memberUsername(), request.type(),
                request.maxParticipants(), audience, request.discordChannelId());
    }

    public void merge(MemberVoiceChannel channel, MemberVoiceChannelUpdateRequest request,
                      MemberVoiceChannelAudience audience) {
        channel.setType(request.type());
        channel.setMaxParticipants(request.maxParticipants());
        channel.setAudience(audience);
    }

    public MemberVoiceChannelResponse toResponse(MemberVoiceChannel channel) {
        MemberVoiceChannelAudience audience = channel.getAudience();

        return new MemberVoiceChannelResponse(channel.getId(), channel.getMemberDiscordId(),
                channel.getMemberUsername(), channel.getType(), channel.getMaxParticipants(),
                audience != null ? audience.getId() : null, channel.getDiscordChannelId(), channel.getCreatedAt());
    }
}
