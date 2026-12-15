package it.sakura.garden.kodamaapi.strike.repository;

import it.sakura.garden.kodamaapi.strike.model.Strike;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Accesso alla persistenza per {@link Strike}. */
@Repository
public interface StrikeRepository extends JpaRepository<Strike, Integer> {

    /**
     * Infrazioni di un membro, cercato per Discord ID; le infrazioni senza ID
     * (migrate dal vecchio log) sono riconosciute per username, senza
     * distinzione fra maiuscole e minuscole. Senza alcun filtro ritorna tutte
     * le infrazioni.
     *
     * <p>I parametri sono convertiti esplicitamente a stringa: un {@code null}
     * senza tipo arriverebbe a PostgreSQL come {@code bytea}, su cui
     * {@code lower} non è definita.
     */
    @Query("""
            select s from Strike s
            where (cast(:discordId as String) is null and cast(:username as String) is null)
               or s.memberDiscordId = cast(:discordId as String)
               or (s.memberDiscordId is null and lower(s.memberUsername) = lower(cast(:username as String)))
            """)
    Page<Strike> search(@Param("discordId") String discordId, @Param("username") String username,
                        Pageable pageable);
}
