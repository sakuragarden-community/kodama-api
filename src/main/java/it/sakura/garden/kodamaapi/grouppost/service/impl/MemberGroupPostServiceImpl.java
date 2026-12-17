package it.sakura.garden.kodamaapi.grouppost.service.impl;

import it.sakura.garden.kodamaapi.common.exception.DuplicateResourceException;
import it.sakura.garden.kodamaapi.common.exception.InvalidRequestException;
import it.sakura.garden.kodamaapi.common.exception.ResourceNotFoundException;
import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.grouppost.dto.MemberGroupPostCreateRequest;
import it.sakura.garden.kodamaapi.grouppost.dto.MemberGroupPostResponse;
import it.sakura.garden.kodamaapi.grouppost.dto.MemberGroupPostUpdateRequest;
import it.sakura.garden.kodamaapi.grouppost.mapper.MemberGroupPostMapper;
import it.sakura.garden.kodamaapi.grouppost.model.MemberGroupPost;
import it.sakura.garden.kodamaapi.grouppost.model.MemberGroupPostType;
import it.sakura.garden.kodamaapi.grouppost.repository.MemberGroupPostRepository;
import it.sakura.garden.kodamaapi.grouppost.service.MemberGroupPostService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/** Implementazione di {@link MemberGroupPostService}, con accesso ai dati delegato al repository. */
@Service
@Transactional(readOnly = true)
public class MemberGroupPostServiceImpl implements MemberGroupPostService {

    private static final String RESOURCE = "MemberGroupPost";

    private static final Logger log = LoggerFactory.getLogger(MemberGroupPostServiceImpl.class);

    private final MemberGroupPostRepository memberGroupPostRepository;
    private final MemberGroupPostMapper memberGroupPostMapper;

    public MemberGroupPostServiceImpl(MemberGroupPostRepository memberGroupPostRepository,
                                      MemberGroupPostMapper memberGroupPostMapper) {
        this.memberGroupPostRepository = memberGroupPostRepository;
        this.memberGroupPostMapper = memberGroupPostMapper;
    }

    @Override
    public PageResponse<MemberGroupPostResponse> findAll(String memberDiscordId, Instant createdBefore,
                                                         Pageable pageable) {
        String member = memberDiscordId == null || memberDiscordId.isBlank() ? null : memberDiscordId.strip();
        Page<MemberGroupPost> posts;
        if (createdBefore == null) {
            posts = memberGroupPostRepository.search(member, pageable);
        } else if (member == null) {
            posts = memberGroupPostRepository.findByCreatedAtBefore(createdBefore, pageable);
        } else {
            posts = memberGroupPostRepository.findByMemberDiscordIdAndCreatedAtBefore(member, createdBefore, pageable);
        }
        return PageResponse.from(posts, memberGroupPostMapper::toResponse);
    }

    @Override
    public MemberGroupPostResponse findById(Integer id) {
        return memberGroupPostMapper.toResponse(requireById(id));
    }

    @Override
    public MemberGroupPostResponse findByThreadId(String discordThreadId) {
        return memberGroupPostMapper.toResponse(memberGroupPostRepository.findByDiscordThreadId(discordThreadId)
                .orElseThrow(() -> ResourceNotFoundException.of(RESOURCE, "discordThreadId", discordThreadId)));
    }

    @Override
    @Transactional
    public MemberGroupPostResponse create(MemberGroupPostCreateRequest request) {
        boolean hasGame = request.game() != null && !request.game().isBlank();
        if (request.type() == MemberGroupPostType.GAMES && !hasGame) {
            throw new InvalidRequestException("game è obbligatorio per gli annunci di tipo GAMES");
        }
        if (request.type() != MemberGroupPostType.GAMES && hasGame) {
            throw new InvalidRequestException("game è ammesso solo per gli annunci di tipo GAMES");
        }
        if (memberGroupPostRepository.existsByDiscordThreadId(request.discordThreadId())) {
            throw DuplicateResourceException.of(RESOURCE, "discordThreadId", request.discordThreadId());
        }

        MemberGroupPost saved = memberGroupPostRepository.save(memberGroupPostMapper.toEntity(request));
        log.info("Creato annuncio cerca gruppo id={} memberDiscordId={} type={}", saved.getId(),
                saved.getMemberDiscordId(), saved.getType());

        return memberGroupPostMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public MemberGroupPostResponse update(Integer id, MemberGroupPostUpdateRequest request) {
        MemberGroupPost post = requireById(id);

        memberGroupPostMapper.merge(post, request);
        log.info("Aggiornato annuncio cerca gruppo id={}", id);

        return memberGroupPostMapper.toResponse(post);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        memberGroupPostRepository.delete(requireById(id));
        log.info("Eliminato annuncio cerca gruppo id={}", id);
    }

    private MemberGroupPost requireById(Integer id) {
        return memberGroupPostRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of(RESOURCE, "id", id));
    }
}
