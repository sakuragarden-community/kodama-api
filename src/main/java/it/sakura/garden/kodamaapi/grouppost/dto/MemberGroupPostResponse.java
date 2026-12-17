package it.sakura.garden.kodamaapi.grouppost.dto;

import it.sakura.garden.kodamaapi.grouppost.model.MemberGroupPostType;

import java.time.Instant;

/** Proiezione di un annuncio del cerca gruppo esposta dalle API. */
public record MemberGroupPostResponse(
        Integer id,
        String memberDiscordId,
        String memberUsername,
        MemberGroupPostType type,
        String game,
        String content,
        String discordThreadId,
        Instant createdAt) {
}
