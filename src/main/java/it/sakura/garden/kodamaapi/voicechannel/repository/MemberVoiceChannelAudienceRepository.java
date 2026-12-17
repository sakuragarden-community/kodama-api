package it.sakura.garden.kodamaapi.voicechannel.repository;

import it.sakura.garden.kodamaapi.voicechannel.model.MemberVoiceChannelAudience;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Accesso alla persistenza per {@link MemberVoiceChannelAudience}. */
@Repository
public interface MemberVoiceChannelAudienceRepository extends JpaRepository<MemberVoiceChannelAudience, Integer> {

    /** Lista filtrata per autore; il filtro assente non viene applicato. */
    @Query("""
            select a from MemberVoiceChannelAudience a
            where (cast(:memberDiscordId as String) is null or a.memberDiscordId = cast(:memberDiscordId as String))
            """)
    Page<MemberVoiceChannelAudience> search(@Param("memberDiscordId") String memberDiscordId, Pageable pageable);
}
