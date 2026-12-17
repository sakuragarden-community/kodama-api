package it.sakura.garden.kodamaapi.voicechannel.service.impl;

import it.sakura.garden.kodamaapi.common.exception.ResourceInUseException;
import it.sakura.garden.kodamaapi.common.exception.ResourceNotFoundException;
import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelAudienceRequest;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelAudienceResponse;
import it.sakura.garden.kodamaapi.voicechannel.mapper.MemberVoiceChannelAudienceMapper;
import it.sakura.garden.kodamaapi.voicechannel.model.MemberVoiceChannelAudience;
import it.sakura.garden.kodamaapi.voicechannel.repository.MemberVoiceChannelAudienceRepository;
import it.sakura.garden.kodamaapi.voicechannel.repository.MemberVoiceChannelRepository;
import it.sakura.garden.kodamaapi.voicechannel.service.MemberVoiceChannelAudienceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Implementazione di {@link MemberVoiceChannelAudienceService}, con accesso ai dati delegato ai repository. */
@Service
@Transactional(readOnly = true)
public class MemberVoiceChannelAudienceServiceImpl implements MemberVoiceChannelAudienceService {

    private static final String RESOURCE = "MemberVoiceChannelAudience";

    private static final Logger log = LoggerFactory.getLogger(MemberVoiceChannelAudienceServiceImpl.class);

    private final MemberVoiceChannelAudienceRepository audienceRepository;
    private final MemberVoiceChannelRepository voiceChannelRepository;
    private final MemberVoiceChannelAudienceMapper audienceMapper;

    public MemberVoiceChannelAudienceServiceImpl(MemberVoiceChannelAudienceRepository audienceRepository,
                                                 MemberVoiceChannelRepository voiceChannelRepository,
                                                 MemberVoiceChannelAudienceMapper audienceMapper) {
        this.audienceRepository = audienceRepository;
        this.voiceChannelRepository = voiceChannelRepository;
        this.audienceMapper = audienceMapper;
    }

    @Override
    public PageResponse<MemberVoiceChannelAudienceResponse> findAll(String memberDiscordId, Pageable pageable) {
        String member = memberDiscordId == null || memberDiscordId.isBlank() ? null : memberDiscordId.strip();
        return PageResponse.from(audienceRepository.search(member, pageable), audienceMapper::toResponse);
    }

    @Override
    public MemberVoiceChannelAudienceResponse findById(Integer id) {
        return audienceMapper.toResponse(requireById(id));
    }

    @Override
    @Transactional
    public MemberVoiceChannelAudienceResponse create(MemberVoiceChannelAudienceRequest request) {
        MemberVoiceChannelAudience saved = audienceRepository.save(audienceMapper.toEntity(request));
        log.info("Creato pubblico id={} memberDiscordId={}", saved.getId(), saved.getMemberDiscordId());

        return audienceMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public MemberVoiceChannelAudienceResponse update(Integer id, MemberVoiceChannelAudienceRequest request) {
        MemberVoiceChannelAudience audience = requireOwned(id, request.memberDiscordId());

        audienceMapper.merge(audience, request);
        log.info("Aggiornato pubblico id={}", id);

        return audienceMapper.toResponse(audience);
    }

    @Override
    @Transactional
    public void delete(Integer id, String memberDiscordId) {
        MemberVoiceChannelAudience audience = memberDiscordId == null || memberDiscordId.isBlank()
                ? requireById(id)
                : requireOwned(id, memberDiscordId.strip());

        if (voiceChannelRepository.existsByAudienceId(id)) {
            throw ResourceInUseException.of(RESOURCE, id, "MemberVoiceChannel");
        }

        audienceRepository.delete(audience);
        log.info("Eliminato pubblico id={}", id);
    }

    private MemberVoiceChannelAudience requireById(Integer id) {
        return audienceRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of(RESOURCE, "id", id));
    }

    /**
     * Pubblico creato dal membro. Un pubblico altrui risulta inesistente, così
     * da non rivelare i pubblici degli altri membri.
     */
    private MemberVoiceChannelAudience requireOwned(Integer id, String memberDiscordId) {
        return audienceRepository.findById(id)
                .filter(audience -> audience.isOwnedBy(memberDiscordId))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "%s con id '%s' non trovato fra i pubblici del membro '%s'"
                                .formatted(RESOURCE, id, memberDiscordId)));
    }
}
