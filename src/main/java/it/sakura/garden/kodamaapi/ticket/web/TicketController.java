package it.sakura.garden.kodamaapi.ticket.web;

import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.ticket.dto.TicketCreateRequest;
import it.sakura.garden.kodamaapi.ticket.dto.TicketJoinRequest;
import it.sakura.garden.kodamaapi.ticket.dto.TicketResponse;
import it.sakura.garden.kodamaapi.ticket.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * API dei ticket di supporto. Dopo l'apertura un ticket cambia solo con
 * operazioni dedicate: partecipazione dello Staff, chiusura e riapertura.
 */
@RestController
@RequestMapping("/api/v1/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    public PageResponse<TicketResponse> list(
            @RequestParam(required = false) Boolean open,
            @RequestParam(required = false) String memberDiscordId,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {

        return ticketService.findAll(open, memberDiscordId, pageable);
    }

    @GetMapping("/{id}")
    public TicketResponse getById(@PathVariable Integer id) {
        return ticketService.findById(id);
    }

    /** Lookup per thread Discord, sia quello del membro sia quello dello Staff. */
    @GetMapping("/by-thread/{threadId}")
    public TicketResponse getByThreadId(@PathVariable String threadId) {
        return ticketService.findByThreadId(threadId);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody TicketCreateRequest request,
                                                 UriComponentsBuilder uriBuilder) {
        TicketResponse created = ticketService.create(request);

        return ResponseEntity
                .created(uriBuilder.path("/api/v1/tickets/{id}").buildAndExpand(created.id()).toUri())
                .body(created);
    }

    @PostMapping("/{id}/staff")
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public TicketResponse join(@PathVariable Integer id, @Valid @RequestBody TicketJoinRequest request) {
        return ticketService.join(id, request);
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public TicketResponse close(@PathVariable Integer id) {
        return ticketService.close(id);
    }

    @PostMapping("/{id}/reopen")
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public TicketResponse reopen(@PathVariable Integer id) {
        return ticketService.reopen(id);
    }
}
