package it.sakura.garden.kodamaapi.voicechannel.repository;

import it.sakura.garden.kodamaapi.voicechannel.model.MemberVoiceChannel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Accesso alla persistenza per {@link MemberVoiceChannel}. */
@Repository
public interface MemberVoiceChannelRepository extends JpaRepository<MemberVoiceChannel, Integer> {

    Optional<MemberVoiceChannel> findByDiscordChannelId(String discordChannelId);

    boolean existsByDiscordChannelId(String discordChannelId);

    boolean existsByAudienceId(Integer audienceId);

    /** Lista filtrata per autore; il filtro assente non viene applicato. */
    @Query("""
            select c from MemberVoiceChannel c
            where (cast(:memberDiscordId as String) is null or c.memberDiscordId = cast(:memberDiscordId as String))
            """)
    Page<MemberVoiceChannel> search(@Param("memberDiscordId") String memberDiscordId, Pageable pageable);
}
