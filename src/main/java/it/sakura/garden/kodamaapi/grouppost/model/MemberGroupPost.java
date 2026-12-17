package it.sakura.garden.kodamaapi.grouppost.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Annuncio pubblicato da un membro nel canale del cerca gruppo.
 *
 * <p>Il thread dell'annuncio nasce dal messaggio e ne condivide l'ID, quindi
 * {@link #discordThreadId} identifica su Discord sia il thread sia il
 * messaggio. Dopo la pubblicazione si può modificare solo il contenuto.
 */
@Entity
@Table(name = "member_group_posts")
public class MemberGroupPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "member_discord_id", nullable = false, length = 32)
    private String memberDiscordId;

    @Column(name = "member_username", nullable = false, length = 100)
    private String memberUsername;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 16)
    private MemberGroupPostType type;

    /** Valore del gioco scelto, presente solo negli annunci {@link MemberGroupPostType#GAMES}. */
    @Column(name = "game", length = 50)
    private String game;

    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "discord_thread_id", nullable = false, unique = true, length = 32)
    private String discordThreadId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected MemberGroupPost() {
        // richiesto da JPA
    }

    public MemberGroupPost(String memberDiscordId, String memberUsername, MemberGroupPostType type, String game,
                           String content, String discordThreadId) {
        this.memberDiscordId = memberDiscordId;
        this.memberUsername = memberUsername;
        this.type = type;
        this.game = game;
        this.content = content;
        this.discordThreadId = discordThreadId;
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

    public MemberGroupPostType getType() {
        return type;
    }

    public String getGame() {
        return game;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getDiscordThreadId() {
        return discordThreadId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof MemberGroupPost post && id != null && id.equals(post.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "MemberGroupPost{id=%d, memberDiscordId='%s', type=%s}".formatted(id, memberDiscordId, type);
    }
}
