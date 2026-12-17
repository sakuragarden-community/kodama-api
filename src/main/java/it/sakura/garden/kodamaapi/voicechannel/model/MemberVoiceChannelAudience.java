package it.sakura.garden.kodamaapi.voicechannel.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Pubblico personale di un membro ("Crea Pubblico"): i membri della community
 * che possono entrare nelle stanze vocali create con questo pubblico.
 *
 * <p>I membri sono salvati per username Discord (non per soprannome), separati
 * da virgola. Un pubblico può essere modificato o eliminato solo da chi l'ha
 * creato.
 */
@Entity
@Table(name = "member_voice_channel_audiences")
public class MemberVoiceChannelAudience {

    /** Separatore degli username in {@link #usernames}. */
    public static final String USERNAME_SEPARATOR = ",";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "member_discord_id", nullable = false, length = 32)
    private String memberDiscordId;

    @Column(name = "member_username", nullable = false, length = 100)
    private String memberUsername;

    /** Nome del pubblico, con cui il membro lo riconosce nelle select del bot. */
    @Column(name = "label", nullable = false, length = 100)
    private String label;

    /** Username Discord dei membri del pubblico, separati da {@link #USERNAME_SEPARATOR}. */
    @Column(name = "usernames", nullable = false, columnDefinition = "text")
    private String usernames;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected MemberVoiceChannelAudience() {
        // richiesto da JPA
    }

    public MemberVoiceChannelAudience(String memberDiscordId, String memberUsername, String label, String usernames) {
        this.memberDiscordId = memberDiscordId;
        this.memberUsername = memberUsername;
        this.label = label;
        this.usernames = usernames;
    }

    @PrePersist
    void applyDefaults() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    /** Indica se il pubblico è stato creato dal membro. */
    public boolean isOwnedBy(String discordId) {
        return memberDiscordId.equals(discordId);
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

    public void setMemberUsername(String memberUsername) {
        this.memberUsername = memberUsername;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getUsernames() {
        return usernames;
    }

    public void setUsernames(String usernames) {
        this.usernames = usernames;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof MemberVoiceChannelAudience audience && id != null && id.equals(audience.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "MemberVoiceChannelAudience{id=%d, memberDiscordId='%s'}".formatted(id, memberDiscordId);
    }
}
