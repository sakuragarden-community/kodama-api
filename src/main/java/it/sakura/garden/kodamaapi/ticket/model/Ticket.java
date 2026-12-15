package it.sakura.garden.kodamaapi.ticket.model;

import it.sakura.garden.kodamaapi.section.model.Section;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Richiesta di supporto aperta da un membro della community.
 *
 * <p>La conversazione avviene nel thread pubblico, privato fra il membro e il
 * bot; in modalità proxy lo Staff scrive invece in un secondo thread privato,
 * e il bot trascrive i messaggi da un thread all'altro senza rivelare chi sta
 * rispondendo.
 */
@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "member_discord_id", nullable = false, length = 32)
    private String memberDiscordId;

    @Column(name = "member_username", nullable = false, length = 100)
    private String memberUsername;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;

    @Column(name = "reason", nullable = false, columnDefinition = "text")
    private String reason;

    /**
     * Modalità dell'ultimo membro dello Staff che ha partecipato: {@code null}
     * finché nessuno partecipa. Informazione riservata allo Staff.
     */
    @Column(name = "is_proxy")
    private Boolean proxy;

    @Column(name = "is_open", nullable = false)
    private boolean open = true;

    /** Thread del membro della community. */
    @Column(name = "public_thread_id", nullable = false, unique = true, length = 32)
    private String publicThreadId;

    /** Thread dello Staff in modalità proxy; {@code null} finché nessuno partecipa in proxy. */
    @Column(name = "private_thread_id", unique = true, length = 32)
    private String privateThreadId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @ElementCollection
    @CollectionTable(name = "ticket_staff", joinColumns = @JoinColumn(name = "ticket_id"))
    private List<TicketStaff> staff = new ArrayList<>();

    protected Ticket() {
        // richiesto da JPA
    }

    public Ticket(String memberDiscordId, String memberUsername, Section section, String reason,
                  String publicThreadId) {
        this.memberDiscordId = memberDiscordId;
        this.memberUsername = memberUsername;
        this.section = section;
        this.reason = reason;
        this.publicThreadId = publicThreadId;
    }

    @PrePersist
    void applyDefaults() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    /** Aggiunge il membro dello Staff ai partecipanti, se non c'è già. */
    public void addStaff(TicketStaff member) {
        if (!staff.contains(member)) {
            staff.add(member);
        }
    }

    public Integer getId() {
        return id;
    }

    public String getMemberDiscordId() {
        return memberDiscordId;
    }

    public String getMemberUsername() {
        return memberUsername;
    }

    public Section getSection() {
        return section;
    }

    public String getReason() {
        return reason;
    }

    public Boolean getProxy() {
        return proxy;
    }

    public void setProxy(Boolean proxy) {
        this.proxy = proxy;
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public String getPublicThreadId() {
        return publicThreadId;
    }

    public String getPrivateThreadId() {
        return privateThreadId;
    }

    public void setPrivateThreadId(String privateThreadId) {
        this.privateThreadId = privateThreadId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<TicketStaff> getStaff() {
        return staff;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof Ticket ticket && id != null && id.equals(ticket.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Ticket{id=%d, memberDiscordId='%s', open=%s}".formatted(id, memberDiscordId, open);
    }
}
