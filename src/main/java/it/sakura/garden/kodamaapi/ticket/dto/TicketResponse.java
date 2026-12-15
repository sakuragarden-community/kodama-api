package it.sakura.garden.kodamaapi.ticket.dto;

import java.time.Instant;
import java.util.List;

/**
 * Proiezione di un ticket esposta dalle API.
 *
 * @param proxy modalità dell'ultimo membro dello Staff che ha partecipato,
 *              {@code null} finché nessuno partecipa
 * @param staff membri dello Staff che partecipano, nell'ordine di arrivo
 */
public record TicketResponse(
        Integer id,
        String memberDiscordId,
        String memberUsername,
        Integer sectionId,
        String sectionName,
        String reason,
        Boolean proxy,
        boolean isOpen,
        String publicThreadId,
        String privateThreadId,
        Instant createdAt,
        List<Staff> staff) {

    public record Staff(String discordId, String username) {
    }
}
