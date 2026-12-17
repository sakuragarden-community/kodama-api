package it.sakura.garden.kodamaapi.voicechannel.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Stanza vocale creata da un membro con "Crea Vocale". Il bot la elimina,
 * insieme al record, quando si svuota.
 *
 * <p>Senza {@link #audience} la stanza è aperta a tutta la community;
 * altrimenti possono entrarci solo il creatore e i membri del pubblico.
 */
@Entity
@Table(name = "member_voice_channels")
public class MemberVoiceChannel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "member_discord_id", nullable = false, length = 32)
    private String memberDiscordId;

    @Column(name = "member_username", nullable = false, length = 100)
    private String memberUsername;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 16)
    private MemberVoiceChannelType type;

    /** Numero massimo di partecipanti; {@code 0} indica nessun limite. */
    @Column(name = "max_participants", nullable = false)
    private int maxParticipants;

    /** Pubblico che può entrare nella stanza; {@code null} per tutta la community. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "audience_id")
    private MemberVoiceChannelAudience audience;

    @Column(name = "discord_channel_id", nullable = false, unique = true, length = 32)
    private String discordChannelId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected MemberVoiceChannel() {
        // richiesto da JPA
    }

    public MemberVoiceChannel(String memberDiscordId, String memberUsername, MemberVoiceChannelType type,
                              int maxParticipants, MemberVoiceChannelAudience audience, String discordChannelId) {
        this.memberDiscordId = memberDiscordId;
        this.memberUsername = memberUsername;
        this.type = type;
        this.maxParticipants = maxParticipants;
        this.audience = audience;
        this.discordChannelId = discordChannelId;
    }

    @PrePersist
    void applyDefaults() {
        if (createdAt == null) {
            createdAt = Instant.now();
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

    public MemberVoiceChannelType getType() {
        return type;
    }

    public void setType(MemberVoiceChannelType type) {
        this.type = type;
    }

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(int maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public MemberVoiceChannelAudience getAudience() {
        return audience;
    }

    public void setAudience(MemberVoiceChannelAudience audience) {
        this.audience = audience;
    }

    public String getDiscordChannelId() {
        return discordChannelId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof MemberVoiceChannel channel && id != null && id.equals(channel.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "MemberVoiceChannel{id=%d, memberDiscordId='%s', type=%s}".formatted(id, memberDiscordId, type);
    }
}
