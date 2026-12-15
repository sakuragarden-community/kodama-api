package it.sakura.garden.kodamaapi.rule.mapper;

import it.sakura.garden.kodamaapi.rule.dto.RuleResponse;
import it.sakura.garden.kodamaapi.rule.dto.RuleSetResponse;
import it.sakura.garden.kodamaapi.rule.dto.RuleSummaryResponse;
import it.sakura.garden.kodamaapi.rule.model.Rule;
import it.sakura.garden.kodamaapi.rule.model.RuleSet;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Proiettore di set di regole e regole. Non implementa {@code EntityMapper}:
 * le regole non si creano da una singola richiesta ma dalla sincronizzazione
 * di un intero set, che spetta al service.
 */
@Component
public class RuleMapper {

    /**
     * Ordine di lettura delle regole: per set, poi per numero dell'articolo
     * (numerico, così {@code "10"} segue {@code "9"}), con ogni comma subito
     * dopo il proprio articolo in ordine di lettera.
     */
    public static final Comparator<Rule> READING_ORDER = Comparator
            .comparingInt((Rule rule) -> rule.getRuleSet().getPosition())
            .thenComparing(rule -> rule.getRuleSet().getCode())
            .thenComparingInt(RuleMapper::articleNumber)
            .thenComparing(rule -> rule.getParent() == null ? "" : rule.getArticle());

    public RuleSetResponse toResponse(RuleSet ruleSet) {
        Map<Integer, List<Rule>> childrenByParent = ruleSet.getRules().stream()
                .filter(rule -> rule.getParent() != null)
                .collect(Collectors.groupingBy(rule -> rule.getParent().getId()));

        List<RuleResponse> rules = ruleSet.getRules().stream()
                .filter(rule -> rule.getParent() == null)
                .sorted(READING_ORDER)
                .map(rule -> toResponse(rule, childrenByParent.getOrDefault(rule.getId(), List.of())))
                .toList();

        return new RuleSetResponse(ruleSet.getId(), ruleSet.getCode(), ruleSet.getName(), ruleSet.getPosition(),
                rules);
    }

    public RuleSummaryResponse toSummary(Rule rule) {
        RuleSet ruleSet = rule.getRuleSet();

        return new RuleSummaryResponse(rule.getId(), ruleSet.getCode(), ruleSet.getName(), rule.getReference(),
                rule.getContent(), rule.getShortContent());
    }

    /** Riferimenti alle regole nell'ordine di lettura del regolamento. */
    public List<RuleSummaryResponse> toSummaryList(Collection<Rule> rules) {
        return rules.stream().sorted(READING_ORDER).map(this::toSummary).toList();
    }

    private RuleResponse toResponse(Rule rule, List<Rule> children) {
        List<RuleResponse> childResponses = children.stream()
                .sorted(READING_ORDER)
                .map(child -> toResponse(child, List.of()))
                .toList();

        return new RuleResponse(rule.getId(), rule.getArticle(), rule.getReference(), rule.getContent(),
                rule.getShortContent(), childResponses);
    }

    /** Numero dell'articolo della regola o, per un comma, del suo articolo padre. */
    private static int articleNumber(Rule rule) {
        Rule article = rule.getParent() == null ? rule : rule.getParent();
        return Integer.parseInt(article.getArticle());
    }
}
