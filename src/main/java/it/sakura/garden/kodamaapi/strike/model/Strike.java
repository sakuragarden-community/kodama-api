package it.sakura.garden.kodamaapi.strike.model;

import it.sakura.garden.kodamaapi.rule.model.Rule;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Infrazione commessa da un membro, con le regole infrante e i provvedimenti
 * applicati.
 *
 * <p>Membro e Staff sono registrati per Discord ID e username e non come
 * riferimento a {@code Member}: il log resta integro anche per chi ha lasciato
 * il server. L'ID del membro e i dati dello Staff possono mancare solo nelle
 * infrazioni migrate dal vecchio log scritto a mano.
 */
@Entity
@Table(name = "strikes")
public class Strike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "member_discord_id", length = 32)
    private String memberDiscordId;

    @Column(name = "member_username", nullable = false, length = 100)
    private String memberUsername;

    /** Momento in cui l'infrazione è stata commessa. */
    @Column(name = "committed_at", nullable = false)
    private Instant committedAt;

    /** Membro dello Staff che ha segnalato l'infrazione. */
    @Column(name = "staff_discord_id", length = 32)
    private String staffDiscordId;

    @Column(name = "staff_username", length = 100)
    private String staffUsername;

    @Column(name = "reason", nullable = false, columnDefinition = "text")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 16)
    private StrikeSeverity severity;

    /** Array JSON stringato dei messaggi segnalati e/o cancellati; {@code null} se non registrati. */
    @Column(name = "messages", columnDefinition = "text")
    private String messages;

    @ManyToMany
    @JoinTable(name = "strike_rules",
            joinColumns = @JoinColumn(name = "strike_id"),
            inverseJoinColumns = @JoinColumn(name = "rule_id"))
    private Set<Rule> rules = new HashSet<>();

    @OneToMany(mappedBy = "strike", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Penalty> penalties = new ArrayList<>();

    protected Strike() {
        // richiesto da JPA
    }

    public Strike(String memberDiscordId, String memberUsername, Instant committedAt, String staffDiscordId,
                  String staffUsername, String reason, StrikeSeverity severity, String messages) {
        this.memberDiscordId = memberDiscordId;
        this.memberUsername = memberUsername;
        this.committedAt = committedAt;
        this.staffDiscordId = staffDiscordId;
        this.staffUsername = staffUsername;
        this.reason = reason;
        this.severity = severity;
        this.messages = messages;
    }

    /** Sostituisce i provvedimenti dell'infrazione, collegandoli a essa. */
    public void replacePenalties(List<Penalty> newPenalties) {
        penalties.clear();
        newPenalties.forEach(penalty -> {
            penalty.setStrike(this);
            penalties.add(penalty);
        });
    }

    public void replaceRules(Set<Rule> newRules) {
        rules.clear();
        rules.addAll(newRules);
    }

    public Integer getId() {
        return id;
    }

    public String getMemberDiscordId() {
        return memberDiscordId;
    }

    public void setMemberDiscordId(String memberDiscordId) {
        this.memberDiscordId = memberDiscordId;
    }

    public String getMemberUsername() {
        return memberUsername;
    }

    public void setMemberUsername(String memberUsername) {
        this.memberUsername = memberUsername;
    }

    public Instant getCommittedAt() {
        return committedAt;
    }

    public void setCommittedAt(Instant committedAt) {
        this.committedAt = committedAt;
    }

    public String getStaffDiscordId() {
        return staffDiscordId;
    }

    public void setStaffDiscordId(String staffDiscordId) {
        this.staffDiscordId = staffDiscordId;
    }

    public String getStaffUsername() {
        return staffUsername;
    }

    public void setStaffUsername(String staffUsername) {
        this.staffUsername = staffUsername;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public StrikeSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(StrikeSeverity severity) {
        this.severity = severity;
    }

    public String getMessages() {
        return messages;
    }

    public void setMessages(String messages) {
        this.messages = messages;
    }

    public Set<Rule> getRules() {
        return rules;
    }

    public List<Penalty> getPenalties() {
        return penalties;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof Strike strike && id != null && id.equals(strike.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Strike{id=%d, memberUsername='%s', severity=%s}".formatted(id, memberUsername, severity);
    }
}
