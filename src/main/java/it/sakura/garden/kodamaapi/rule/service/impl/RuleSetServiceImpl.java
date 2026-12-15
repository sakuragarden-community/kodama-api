package it.sakura.garden.kodamaapi.rule.service.impl;

import it.sakura.garden.kodamaapi.common.exception.InvalidRequestException;
import it.sakura.garden.kodamaapi.common.exception.ResourceInUseException;
import it.sakura.garden.kodamaapi.common.exception.ResourceNotFoundException;
import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.rule.dto.RuleSetResponse;
import it.sakura.garden.kodamaapi.rule.dto.RuleSetSyncRequest;
import it.sakura.garden.kodamaapi.rule.mapper.RuleMapper;
import it.sakura.garden.kodamaapi.rule.model.Rule;
import it.sakura.garden.kodamaapi.rule.model.RuleSet;
import it.sakura.garden.kodamaapi.rule.repository.RuleRepository;
import it.sakura.garden.kodamaapi.rule.repository.RuleSetRepository;
import it.sakura.garden.kodamaapi.rule.service.RuleSetService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Implementazione di {@link RuleSetService}, con accesso ai dati delegato ai repository. */
@Service
@Transactional(readOnly = true)
public class RuleSetServiceImpl implements RuleSetService {

    private static final String RESOURCE = "RuleSet";

    /** Codice del set: la chiave usata in {@code rules.json}. */
    private static final Pattern CODE_PATTERN = Pattern.compile("[A-Za-z0-9_-]{1,50}");

    /** Riferimento di una regola nel JSON: numero dell'articolo e, per un comma, la sua lettera. */
    private static final Pattern REFERENCE_PATTERN = Pattern.compile("(\\d{1,3})([a-z])?");

    private static final Logger log = LoggerFactory.getLogger(RuleSetServiceImpl.class);

    private final RuleSetRepository ruleSetRepository;
    private final RuleRepository ruleRepository;
    private final RuleMapper ruleMapper;

    public RuleSetServiceImpl(RuleSetRepository ruleSetRepository, RuleRepository ruleRepository,
                              RuleMapper ruleMapper) {
        this.ruleSetRepository = ruleSetRepository;
        this.ruleRepository = ruleRepository;
        this.ruleMapper = ruleMapper;
    }

    @Override
    public PageResponse<RuleSetResponse> findAll(Pageable pageable) {
        return PageResponse.from(ruleSetRepository.findAll(pageable), ruleMapper::toResponse);
    }

    @Override
    public RuleSetResponse findById(Integer id) {
        return ruleMapper.toResponse(ruleSetRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of(RESOURCE, "id", id)));
    }

    @Override
    public RuleSetResponse findByCode(String code) {
        return ruleMapper.toResponse(requireByCode(code));
    }

    @Override
    @Transactional
    public RuleSetResponse sync(String code, RuleSetSyncRequest request) {
        if (!CODE_PATTERN.matcher(code).matches()) {
            throw new InvalidRequestException(
                    "Il codice del set '%s' non è valido: sono ammessi lettere, cifre, '_' e '-' (max 50)".formatted(code));
        }

        List<ParsedRule> entries = parse(request.rules());
        int position = request.position() != null ? request.position() : 0;

        RuleSet ruleSet = ruleSetRepository.findByCode(code)
                .orElseGet(() -> ruleSetRepository.save(new RuleSet(code, request.name(), position)));
        ruleSet.setName(request.name());
        ruleSet.setPosition(position);

        Map<String, ParsedRule> wanted = entries.stream()
                .collect(Collectors.toMap(ParsedRule::reference, entry -> entry));
        Map<String, Rule> current = ruleSet.getRules().stream()
                .collect(Collectors.toMap(Rule::getReference, rule -> rule, (first, second) -> first, HashMap::new));

        List<Rule> removed = current.values().stream()
                .filter(rule -> !wanted.containsKey(rule.getReference()))
                .toList();
        deleteRules(ruleSet, removed);
        removed.forEach(rule -> current.remove(rule.getReference()));

        int created = 0;
        int updated = 0;
        // Gli articoli precedono i propri commi (vedi parse), così il padre esiste sempre già
        for (ParsedRule entry : entries) {
            Rule rule = current.get(entry.reference());
            if (rule != null) {
                if (!rule.getContent().equals(entry.content())
                        || !entry.shortContent().equals(rule.getShortContent())) {
                    rule.setContent(entry.content());
                    rule.setShortContent(entry.shortContent());
                    updated++;
                }
                continue;
            }

            Rule parent = entry.parentReference() != null ? current.get(entry.parentReference()) : null;
            rule = ruleRepository.save(new Rule(ruleSet, entry.article(), entry.content(), entry.shortContent(), parent));
            ruleSet.getRules().add(rule);
            current.put(entry.reference(), rule);
            created++;
        }

        log.info("Sincronizzato rule set code={} id={}: {} regole create, {} aggiornate, {} eliminate",
                code, ruleSet.getId(), created, updated, removed.size());

        return ruleMapper.toResponse(ruleSet);
    }

    @Override
    @Transactional
    public void delete(String code) {
        RuleSet ruleSet = requireByCode(code);

        deleteRules(ruleSet, List.copyOf(ruleSet.getRules()));
        ruleSetRepository.delete(ruleSet);
        log.info("Eliminato rule set code={} id={}", code, ruleSet.getId());
    }

    /**
     * Elimina le regole indicate, prima i commi e poi gli articoli. Fallisce
     * senza toccare nulla se una di esse è citata da un'infrazione.
     */
    private void deleteRules(RuleSet ruleSet, List<Rule> rules) {
        if (rules.isEmpty()) {
            return;
        }

        List<Integer> referencedIds = ruleRepository.findIdsReferencedByStrikes(
                rules.stream().map(Rule::getId).toList());
        if (!referencedIds.isEmpty()) {
            String references = rules.stream()
                    .filter(rule -> referencedIds.contains(rule.getId()))
                    .sorted(RuleMapper.READING_ORDER)
                    .map(Rule::getReference)
                    .collect(Collectors.joining(", "));
            throw new ResourceInUseException(
                    "Le regole %s del set '%s' sono citate da almeno un'infrazione e non possono essere eliminate"
                            .formatted(references, ruleSet.getCode()));
        }

        List<Rule> children = rules.stream().filter(rule -> rule.getParent() != null).toList();
        List<Rule> articles = rules.stream().filter(rule -> rule.getParent() == null).toList();

        ruleRepository.deleteAll(children);
        ruleRepository.flush();
        ruleRepository.deleteAll(articles);
        ruleRepository.flush();
        ruleSet.getRules().removeAll(rules);
    }

    /**
     * Traduce i riferimenti del JSON ({@code "1"}, {@code "1a"}) in articolo e
     * comma, verificando che non ci siano duplicati e che ogni comma abbia il
     * proprio articolo. Ritorna prima gli articoli e poi i commi, ciascuno
     * nell'ordine della richiesta.
     */
    private List<ParsedRule> parse(List<RuleSetSyncRequest.Entry> entries) {
        Map<String, ParsedRule> parsed = new LinkedHashMap<>();

        for (RuleSetSyncRequest.Entry entry : entries) {
            Matcher matcher = REFERENCE_PATTERN.matcher(entry.article());
            if (!matcher.matches()) {
                throw new InvalidRequestException("L'articolo '%s' non è valido".formatted(entry.article()));
            }

            // "01" e "1" indicano lo stesso articolo
            String number = String.valueOf(Integer.parseInt(matcher.group(1)));
            String letter = matcher.group(2);
            ParsedRule rule = letter == null
                    ? new ParsedRule(number, null, number, entry.content().strip(), entry.shortContent().strip())
                    : new ParsedRule(number + letter, number, letter, entry.content().strip(),
                    entry.shortContent().strip());

            if (parsed.putIfAbsent(rule.reference(), rule) != null) {
                throw new InvalidRequestException("L'articolo '%s' è ripetuto".formatted(rule.reference()));
            }
        }

        List<ParsedRule> articles = new ArrayList<>();
        List<ParsedRule> children = new ArrayList<>();
        for (ParsedRule rule : parsed.values()) {
            if (rule.parentReference() == null) {
                articles.add(rule);
            } else if (!parsed.containsKey(rule.parentReference())) {
                throw new InvalidRequestException("Il comma '%s' non ha l'articolo '%s' a cui appartenere"
                        .formatted(rule.reference(), rule.parentReference()));
            } else {
                children.add(rule);
            }
        }

        articles.addAll(children);
        return articles;
    }

    private RuleSet requireByCode(String code) {
        return ruleSetRepository.findByCode(code)
                .orElseThrow(() -> ResourceNotFoundException.of(RESOURCE, "code", code));
    }

    /**
     * Regola del JSON già scomposta.
     *
     * @param reference       riferimento completo, es. {@code "1a"}
     * @param parentReference articolo padre per un comma, {@code null} per un articolo
     * @param article         valore salvato in database: il numero o la lettera
     */
    private record ParsedRule(String reference, String parentReference, String article, String content,
                              String shortContent) {
    }
}
