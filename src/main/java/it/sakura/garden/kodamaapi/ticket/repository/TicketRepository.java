package it.sakura.garden.kodamaapi.ticket.repository;

import it.sakura.garden.kodamaapi.ticket.model.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Accesso alla persistenza per {@link Ticket}. */
@Repository
public interface TicketRepository extends JpaRepository<Ticket, Integer> {

    /** Ticket a cui appartiene il thread, sia quello del membro sia quello dello Staff. */
    @Query("select t from Ticket t where t.publicThreadId = :threadId or t.privateThreadId = :threadId")
    Optional<Ticket> findByThreadId(@Param("threadId") String threadId);

    /** Lista filtrata per stato e per autore; i filtri assenti non vengono applicati. */
    @Query("""
            select t from Ticket t
            where (cast(:open as Boolean) is null or t.open = cast(:open as Boolean))
              and (cast(:memberDiscordId as String) is null or t.memberDiscordId = cast(:memberDiscordId as String))
            """)
    Page<Ticket> search(@Param("open") Boolean open, @Param("memberDiscordId") String memberDiscordId,
                        Pageable pageable);
}
