package it.sakura.garden.kodamaapi.ticket.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/** Membro dello Staff che partecipa a un {@link Ticket}, riconosciuto dal proprio Discord ID. */
@Embeddable
public class TicketStaff {

    @Column(name = "discord_id", nullable = false, length = 32)
    private String discordId;

    @Column(name = "username", nullable = false, length = 100)
    private String username;

    protected TicketStaff() {
        // richiesto da JPA
    }

    public TicketStaff(String discordId, String username) {
        this.discordId = discordId;
        this.username = username;
    }

    public String getDiscordId() {
        return discordId;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof TicketStaff staff && Objects.equals(discordId, staff.discordId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(discordId);
    }
}
