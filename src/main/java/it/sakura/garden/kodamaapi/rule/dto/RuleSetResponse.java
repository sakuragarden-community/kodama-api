package it.sakura.garden.kodamaapi.rule.dto;

import java.util.List;

/**
 * Proiezione di un set di regole esposta dalle API.
 *
 * @param rules articoli del set ordinati per numero, ciascuno con i propri commi
 */
public record RuleSetResponse(
        Integer id,
        String code,
        String name,
        int position,
        List<RuleResponse> rules) {
}
