package it.sakura.garden.kodamaapi.rule.dto;

import java.util.List;

/**
 * Proiezione di una regola esposta dalle API, con i commi annidati sotto il
 * proprio articolo.
 *
 * @param article   numero dell'articolo o lettera del comma, come in database
 * @param reference    riferimento completo, es. {@code "1"} o {@code "1a"}
 * @param shortContent versione breve della regola; {@code null} se non ancora sincronizzata
 * @param children  commi dell'articolo, ordinati per lettera; vuoto per un comma
 */
public record RuleResponse(
        Integer id,
        String article,
        String reference,
        String content,
        String shortContent,
        List<RuleResponse> children) {
}
