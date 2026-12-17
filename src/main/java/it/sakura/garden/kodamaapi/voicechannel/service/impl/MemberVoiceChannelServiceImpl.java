package it.sakura.garden.kodamaapi.voicechannel.service.impl;

import it.sakura.garden.kodamaapi.common.exception.DuplicateResourceException;
import it.sakura.garden.kodamaapi.common.exception.InvalidRequestException;
import it.sakura.garden.kodamaapi.common.exception.ResourceNotFoundException;
import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelCreateRequest;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelResponse;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelUpdateRequest;
import it.sakura.garden.kodamaapi.voicechannel.mapper.MemberVoiceChannelMapper;
import it.sakura.garden.kodamaapi.voicechannel.model.MemberVoiceChannel;
import it.sakura.garden.kodamaapi.voicechannel.model.MemberVoiceChannelAudience;
import it.sakura.garden.kodamaapi.voicechannel.repository.MemberVoiceChannelAudienceRepository;
import it.sakura.garden.kodamaapi.voicechannel.repository.MemberVoiceChannelRepository;
import it.sakura.garden.kodamaapi.voicechannel.service.MemberVoiceChannelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Implementazione di {@link MemberVoiceChannelService}, con accesso ai dati delegato ai repository. */
@Service
@Transactional(readOnly = true)
public class MemberVoiceChannelServiceImpl implements MemberVoiceChannelService {

    private static final String RESOURCE = "MemberVoiceChannel";

    private static final Logger log = LoggerFactory.getLogger(MemberVoiceChannelServiceImpl.class);

    private final MemberVoiceChannelRepository voiceChannelRepository;
    private final MemberVoiceChannelAudienceRepository audienceRepository;
    private final MemberVoiceChannelMapper voiceChannelMapper;

    public MemberVoiceChannelServiceImpl(MemberVoiceChannelRepository voiceChannelRepository,
                                         MemberVoiceChannelAudienceRepository audienceRepository,
                                         MemberVoiceChannelMapper voiceChannelMapper) {
        this.voiceChannelRepository = voiceChannelRepository;
        this.audienceRepository = audienceRepository;
        this.voiceChannelMapper = voiceChannelMapper;
    }

    @Override
    public PageResponse<MemberVoiceChannelResponse> findAll(String memberDiscordId, Pageable pageable) {
        String member = memberDiscordId == null || memberDiscordId.isBlank() ? null : memberDiscordId.strip();
        return PageResponse.from(voiceChannelRepository.search(member, pageable), voiceChannelMapper::toResponse);
    }

    @Override
    public MemberVoiceChannelResponse findById(Integer id) {
        return voiceChannelMapper.toResponse(requireById(id));
    }

    @Override
    public MemberVoiceChannelResponse findByChannelId(String discordChannelId) {
        return voiceChannelMapper.toResponse(voiceChannelRepository.findByDiscordChannelId(discordChannelId)
                .orElseThrow(() -> ResourceNotFoundException.of(RESOURCE, "discordChannelId", discordChannelId)));
    }

    @Override
    @Transactional
    public MemberVoiceChannelResponse create(MemberVoiceChannelCreateRequest request) {
        if (voiceChannelRepository.existsByDiscordChannelId(request.discordChannelId())) {
            throw DuplicateResourceException.of(RESOURCE, "discordChannelId", request.discordChannelId());
        }

        MemberVoiceChannelAudience audience = resolveAudience(request.audienceId(), request.memberDiscordId());
        MemberVoiceChannel saved = voiceChannelRepository.save(voiceChannelMapper.toEntity(request, audience));
        log.info("Creata stanza vocale id={} memberDiscordId={} type={} audienceId={}", saved.getId(),
                saved.getMemberDiscordId(), saved.getType(), request.audienceId());

        return voiceChannelMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public MemberVoiceChannelResponse update(Integer id, MemberVoiceChannelUpdateRequest request) {
        MemberVoiceChannel channel = requireById(id);

        voiceChannelMapper.merge(channel, request, resolveAudience(request.audienceId(), channel.getMemberDiscordId()));
        log.info("Aggiornata stanza vocale id={} type={} audienceId={}", id, request.type(), request.audienceId());

        return voiceChannelMapper.toResponse(channel);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        voiceChannelRepository.delete(requireById(id));
        log.info("Eliminata stanza vocale id={}", id);
    }

    private MemberVoiceChannel requireById(Integer id) {
        return voiceChannelRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of(RESOURCE, "id", id));
    }

    /** Pubblico della stanza, {@code null} per tutta la community; deve appartenere al membro della stanza. */
    private MemberVoiceChannelAudience resolveAudience(Integer audienceId, String memberDiscordId) {
        if (audienceId == null) {
            return null;
        }

        MemberVoiceChannelAudience audience = audienceRepository.findById(audienceId)
                .orElseThrow(() -> ResourceNotFoundException.of("MemberVoiceChannelAudience", "id", audienceId));
        if (!audience.isOwnedBy(memberDiscordId)) {
            throw new InvalidRequestException(
                    "Il pubblico %d non è stato creato dal membro '%s'".formatted(audienceId, memberDiscordId));
        }
        return audience;
    }
}
