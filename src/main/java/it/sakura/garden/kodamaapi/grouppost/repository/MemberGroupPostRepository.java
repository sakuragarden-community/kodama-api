package it.sakura.garden.kodamaapi.grouppost.repository;

import it.sakura.garden.kodamaapi.grouppost.model.MemberGroupPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

/** Accesso alla persistenza per {@link MemberGroupPost}. */
@Repository
public interface MemberGroupPostRepository extends JpaRepository<MemberGroupPost, Integer> {

    Optional<MemberGroupPost> findByDiscordThreadId(String discordThreadId);

    boolean existsByDiscordThreadId(String discordThreadId);

    /** Lista filtrata per autore; il filtro assente non viene applicato. */
    @Query("""
            select p from MemberGroupPost p
            where (cast(:memberDiscordId as String) is null or p.memberDiscordId = cast(:memberDiscordId as String))
            """)
    Page<MemberGroupPost> search(@Param("memberDiscordId") String memberDiscordId, Pageable pageable);

    /**
     * Annunci pubblicati prima dell'istante, es. quelli scaduti. Metodi separati da {@link #search}: un
     * {@code Instant} nullo arriva a PostgreSQL senza tipo e non si può confrontare.
     */
    Page<MemberGroupPost> findByCreatedAtBefore(Instant createdBefore, Pageable pageable);

    Page<MemberGroupPost> findByMemberDiscordIdAndCreatedAtBefore(String memberDiscordId, Instant createdBefore,
                                                                  Pageable pageable);
}
