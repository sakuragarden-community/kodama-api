package it.sakura.garden.kodamaapi.ticket.mapper;

import it.sakura.garden.kodamaapi.section.model.Section;
import it.sakura.garden.kodamaapi.ticket.dto.TicketCreateRequest;
import it.sakura.garden.kodamaapi.ticket.dto.TicketResponse;
import it.sakura.garden.kodamaapi.ticket.model.Ticket;
import org.springframework.stereotype.Component;

/**
 * Factory e proiettore per {@link Ticket}. Non implementa {@code EntityMapper}:
 * la sezione referenziata arriva dal service e un ticket non si aggiorna in
 * blocco, ma con operazioni dedicate (partecipazione, chiusura, riapertura).
 */
@Component
public class TicketMapper {

    public Ticket toEntity(TicketCreateRequest request, Section section) {
        return new Ticket(request.memberDiscordId(), request.memberUsername(), section, request.reason().strip(),
                request.publicThreadId());
    }

    public TicketResponse toResponse(Ticket ticket) {
        Section section = ticket.getSection();

        return new TicketResponse(ticket.getId(), ticket.getMemberDiscordId(), ticket.getMemberUsername(),
                section.getId(), section.getName(), ticket.getReason(), ticket.getProxy(), ticket.isOpen(),
                ticket.getPublicThreadId(), ticket.getPrivateThreadId(), ticket.getCreatedAt(),
                ticket.getStaff().stream()
                        .map(staff -> new TicketResponse.Staff(staff.getDiscordId(), staff.getUsername()))
                        .toList());
    }
}
