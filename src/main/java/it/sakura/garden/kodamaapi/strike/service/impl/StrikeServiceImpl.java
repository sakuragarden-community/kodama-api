package it.sakura.garden.kodamaapi.strike.service.impl;

import it.sakura.garden.kodamaapi.common.exception.InvalidRequestException;
import it.sakura.garden.kodamaapi.common.exception.ResourceNotFoundException;
import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.rule.model.Rule;
import it.sakura.garden.kodamaapi.rule.repository.RuleRepository;
import it.sakura.garden.kodamaapi.strike.dto.PenaltyRequest;
import it.sakura.garden.kodamaapi.strike.dto.StrikeRequest;
import it.sakura.garden.kodamaapi.strike.dto.StrikeResponse;
import it.sakura.garden.kodamaapi.strike.mapper.StrikeMapper;
import it.sakura.garden.kodamaapi.strike.model.PenaltyType;
import it.sakura.garden.kodamaapi.strike.model.Strike;
import it.sakura.garden.kodamaapi.strike.repository.StrikeRepository;
import it.sakura.garden.kodamaapi.strike.service.StrikeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Implementazione di {@link StrikeService}, con accesso ai dati delegato ai repository. */
@Service
@Transactional(readOnly = true)
public class StrikeServiceImpl implements StrikeService {

    private static final String RESOURCE = "Strike";

    private static final Logger log = LoggerFactory.getLogger(StrikeServiceImpl.class);

    private final StrikeRepository strikeRepository;
    private final RuleRepository ruleRepository;
    private final StrikeMapper strikeMapper;
    private final JsonMapper jsonMapper;

    public StrikeServiceImpl(StrikeRepository strikeRepository, RuleRepository ruleRepository,
                             StrikeMapper strikeMapper, JsonMapper jsonMapper) {
        this.strikeRepository = strikeRepository;
        this.ruleRepository = ruleRepository;
        this.strikeMapper = strikeMapper;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public PageResponse<StrikeResponse> findAll(String discordId, String username, Pageable pageable) {
        return PageResponse.from(strikeRepository.search(blankToNull(discordId), blankToNull(username), pageable),
                strikeMapper::toResponse);
    }

    @Override
    public StrikeResponse findById(Integer id) {
        return strikeMapper.toResponse(requireById(id));
    }

    @Override
    @Transactional
    public StrikeResponse create(StrikeRequest request) {
        validate(request);

        Strike strike = strikeMapper.toEntity(request);
        strike.replaceRules(requireRules(request.ruleIds()));
        strike.replacePenalties(strikeMapper.toPenalties(request));

        Strike saved = strikeRepository.save(strike);
        log.info("Creata strike id={} memberDiscordId={} severity={}", saved.getId(), saved.getMemberDiscordId(),
                saved.getSeverity());

        return strikeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public StrikeResponse update(Integer id, StrikeRequest request) {
        Strike strike = requireById(id);
        validate(request);

        strikeMapper.merge(strike, request);
        strike.replaceRules(requireRules(request.ruleIds()));
        strike.replacePenalties(strikeMapper.toPenalties(request));
        log.info("Aggiornata strike id={}", id);

        return strikeMapper.toResponse(strike);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        strikeRepository.delete(requireById(id));
        log.info("Eliminata strike id={}", id);
    }

    /** Regole di business non esprimibili con le annotazioni di validazione. */
    private void validate(StrikeRequest request) {
        for (PenaltyRequest penalty : request.penalties()) {
            if (penalty.type() == PenaltyType.TIMEOUT && penalty.durationDays() == null) {
                throw new InvalidRequestException("Un provvedimento di tipo TIMEOUT richiede durationDays");
            }
        }

        String messages = request.messages();
        if (messages != null && !messages.isBlank() && !isJsonArray(messages)) {
            throw new InvalidRequestException("messages deve essere un array JSON stringato");
        }
    }

    private boolean isJsonArray(String json) {
        try {
            return jsonMapper.readTree(json).isArray();
        } catch (JacksonException exception) {
            return false;
        }
    }

    /** Regole infrante indicate dalla richiesta; {@code 404} se una non esiste. */
    private Set<Rule> requireRules(List<Integer> ruleIds) {
        if (ruleIds == null || ruleIds.isEmpty()) {
            return Set.of();
        }

        Set<Integer> ids = new LinkedHashSet<>(ruleIds);
        List<Rule> rules = ruleRepository.findAllById(ids);
        if (rules.size() != ids.size()) {
            Set<Integer> found = rules.stream().map(Rule::getId).collect(Collectors.toSet());
            Integer missing = ids.stream().filter(ruleId -> !found.contains(ruleId)).findFirst().orElseThrow();
            throw ResourceNotFoundException.of("Rule", "id", missing);
        }
        return new HashSet<>(rules);
    }

    private Strike requireById(Integer id) {
        return strikeRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of(RESOURCE, "id", id));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
