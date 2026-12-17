package it.sakura.garden.kodamaapi.grouppost.mapper;

import it.sakura.garden.kodamaapi.common.mapper.EntityMapper;
import it.sakura.garden.kodamaapi.grouppost.dto.MemberGroupPostCreateRequest;
import it.sakura.garden.kodamaapi.grouppost.dto.MemberGroupPostResponse;
import it.sakura.garden.kodamaapi.grouppost.dto.MemberGroupPostUpdateRequest;
import it.sakura.garden.kodamaapi.grouppost.model.MemberGroupPost;
import org.springframework.stereotype.Component;

/** Mapper fra {@link MemberGroupPost} e i suoi DTO. */
@Component
public class MemberGroupPostMapper implements
        EntityMapper<MemberGroupPost, MemberGroupPostCreateRequest, MemberGroupPostUpdateRequest, MemberGroupPostResponse> {

    @Override
    public MemberGroupPost toEntity(MemberGroupPostCreateRequest request) {
        return new MemberGroupPost(request.memberDiscordId(), request.memberUsername(), request.type(),
                game(request.game()), request.content().strip(), request.discordThreadId());
    }

    @Override
    public void merge(MemberGroupPost post, MemberGroupPostUpdateRequest request) {
        post.setContent(request.content().strip());
    }

    @Override
    public MemberGroupPostResponse toResponse(MemberGroupPost post) {
        return new MemberGroupPostResponse(post.getId(), post.getMemberDiscordId(), post.getMemberUsername(),
                post.getType(), post.getGame(), post.getContent(), post.getDiscordThreadId(), post.getCreatedAt());
    }

    /** Un gioco vuoto equivale a nessun gioco. */
    private static String game(String game) {
        return game == null || game.isBlank() ? null : game.strip();
    }
}
