package it.sakura.garden.kodamaapi.ticket.service;

import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.ticket.dto.TicketCreateRequest;
import it.sakura.garden.kodamaapi.ticket.dto.TicketJoinRequest;
import it.sakura.garden.kodamaapi.ticket.dto.TicketResponse;
import org.springframework.data.domain.Pageable;

/** Logica di business dei ticket di supporto. */
public interface TicketService {

    PageResponse<TicketResponse> findAll(Boolean open, String memberDiscordId, Pageable pageable);

    TicketResponse findById(Integer id);

    /** Ticket a cui appartiene il thread, del membro o dello Staff. */
    TicketResponse findByThreadId(String threadId);

    TicketResponse create(TicketCreateRequest request);

    /**
     * Registra la partecipazione di un membro dello Staff e la modalità con cui
     * partecipa.
     *
     * @throws it.sakura.garden.kodamaapi.common.exception.InvalidStateException se il ticket è chiuso
     * @throws it.sakura.garden.kodamaapi.common.exception.InvalidRequestException se in modalità proxy
     *         manca il thread dello Staff
     */
    TicketResponse join(Integer id, TicketJoinRequest request);

    /** @throws it.sakura.garden.kodamaapi.common.exception.InvalidStateException se è già chiuso */
    TicketResponse close(Integer id);

    /** @throws it.sakura.garden.kodamaapi.common.exception.InvalidStateException se è già aperto */
    TicketResponse reopen(Integer id);
}
