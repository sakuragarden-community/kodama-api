package it.sakura.garden.kodamaapi.strike.dto;

import it.sakura.garden.kodamaapi.strike.model.PenaltyType;

import java.time.Instant;

/**
 * Proiezione di un provvedimento esposta dalle API.
 *
 * @param strikeId    infrazione per cui è stato applicato
 * @param committedAt momento dell'infrazione, per ordinare i provvedimenti senza caricarla
 */
public record PenaltyResponse(
        Integer id,
        Integer strikeId,
        Instant committedAt,
        PenaltyType type,
        Integer durationDays) {
}
