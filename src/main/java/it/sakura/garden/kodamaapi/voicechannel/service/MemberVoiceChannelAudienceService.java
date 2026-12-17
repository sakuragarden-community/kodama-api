package it.sakura.garden.kodamaapi.voicechannel.service;

import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelAudienceRequest;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelAudienceResponse;
import org.springframework.data.domain.Pageable;

/**
 * Logica di business dei pubblici delle stanze vocali. I pubblici sono
 * personali: solo chi li ha creati può modificarli o eliminarli.
 */
public interface MemberVoiceChannelAudienceService {

    PageResponse<MemberVoiceChannelAudienceResponse> findAll(String memberDiscordId, Pageable pageable);

    MemberVoiceChannelAudienceResponse findById(Integer id);

    MemberVoiceChannelAudienceResponse create(MemberVoiceChannelAudienceRequest request);

    /**
     * @throws it.sakura.garden.kodamaapi.common.exception.ResourceNotFoundException se il pubblico non esiste o
     *         non è stato creato da {@code request.memberDiscordId()}
     */
    MemberVoiceChannelAudienceResponse update(Integer id, MemberVoiceChannelAudienceRequest request);

    /**
     * @param memberDiscordId se valorizzato, il pubblico deve essere stato creato da questo membro
     * @throws it.sakura.garden.kodamaapi.common.exception.ResourceNotFoundException se il pubblico non esiste o
     *         non è stato creato da {@code memberDiscordId}
     * @throws it.sakura.garden.kodamaapi.common.exception.ResourceInUseException se una stanza vocale lo usa
     */
    void delete(Integer id, String memberDiscordId);
}
