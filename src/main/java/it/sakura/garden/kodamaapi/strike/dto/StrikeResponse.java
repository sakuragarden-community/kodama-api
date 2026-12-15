package it.sakura.garden.kodamaapi.strike.dto;

import it.sakura.garden.kodamaapi.rule.dto.RuleSummaryResponse;
import it.sakura.garden.kodamaapi.strike.model.StrikeSeverity;

import java.time.Instant;
import java.util.List;

/**
 * Proiezione di un'infrazione esposta dalle API.
 *
 * @param memberDiscordId {@code null} solo per le infrazioni migrate dal vecchio log
 * @param messages        array JSON stringato dei messaggi segnalati e/o cancellati
 * @param rules           regole infrante, nell'ordine del regolamento
 */
public record StrikeResponse(
        Integer id,
        String memberDiscordId,
        String memberUsername,
        Instant committedAt,
        String staffDiscordId,
        String staffUsername,
        String reason,
        StrikeSeverity severity,
        String messages,
        List<RuleSummaryResponse> rules,
        List<PenaltyResponse> penalties) {
}
