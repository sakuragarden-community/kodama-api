package it.sakura.garden.kodamaapi.rule.dto;

/**
 * Riferimento compatto a una regola, con il set di appartenenza: è la forma con
 * cui le regole infrante compaiono nelle infrazioni.
 *
 * @param reference    riferimento completo, es. {@code "1"} o {@code "1a"}
 * @param shortContent versione breve della regola; {@code null} se non ancora sincronizzata
 */
public record RuleSummaryResponse(
        Integer id,
        String ruleSetCode,
        String ruleSetName,
        String reference,
        String content,
        String shortContent) {
}
