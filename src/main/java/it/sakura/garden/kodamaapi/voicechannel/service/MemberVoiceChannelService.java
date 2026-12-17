package it.sakura.garden.kodamaapi.voicechannel.service;

import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelCreateRequest;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelResponse;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelUpdateRequest;
import org.springframework.data.domain.Pageable;

/** Logica di business delle stanze vocali create dai membri. */
public interface MemberVoiceChannelService {

    PageResponse<MemberVoiceChannelResponse> findAll(String memberDiscordId, Pageable pageable);

    MemberVoiceChannelResponse findById(Integer id);

    MemberVoiceChannelResponse findByChannelId(String discordChannelId);

    /**
     * @throws it.sakura.garden.kodamaapi.common.exception.DuplicateResourceException se il canale è già registrato
     * @throws it.sakura.garden.kodamaapi.common.exception.InvalidRequestException se il pubblico non è stato creato
     *         dallo stesso membro
     */
    MemberVoiceChannelResponse create(MemberVoiceChannelCreateRequest request);

    /**
     * @throws it.sakura.garden.kodamaapi.common.exception.InvalidRequestException se il pubblico non è stato creato
     *         dal membro della stanza
     */
    MemberVoiceChannelResponse update(Integer id, MemberVoiceChannelUpdateRequest request);

    void delete(Integer id);
}
