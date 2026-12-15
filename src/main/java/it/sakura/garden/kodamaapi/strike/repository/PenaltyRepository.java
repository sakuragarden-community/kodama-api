package it.sakura.garden.kodamaapi.strike.repository;

import it.sakura.garden.kodamaapi.strike.model.Penalty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Accesso alla persistenza per {@link Penalty}. */
@Repository
public interface PenaltyRepository extends JpaRepository<Penalty, Integer> {

    /**
     * Provvedimenti applicati a un membro, con gli stessi criteri di ricerca di
     * {@link StrikeRepository#search}, senza caricare le infrazioni.
     */
    @Query("""
            select p from Penalty p join p.strike s
            where (cast(:discordId as String) is null and cast(:username as String) is null)
               or s.memberDiscordId = cast(:discordId as String)
               or (s.memberDiscordId is null and lower(s.memberUsername) = lower(cast(:username as String)))
            """)
    Page<Penalty> search(@Param("discordId") String discordId, @Param("username") String username,
                         Pageable pageable);
}
