package it.sakura.garden.kodamaapi.strike.mapper;

import it.sakura.garden.kodamaapi.rule.mapper.RuleMapper;
import it.sakura.garden.kodamaapi.strike.dto.PenaltyRequest;
import it.sakura.garden.kodamaapi.strike.dto.PenaltyResponse;
import it.sakura.garden.kodamaapi.strike.dto.StrikeRequest;
import it.sakura.garden.kodamaapi.strike.dto.StrikeResponse;
import it.sakura.garden.kodamaapi.strike.model.Penalty;
import it.sakura.garden.kodamaapi.strike.model.Strike;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

/**
 * Factory e proiettore per {@link Strike} e {@link Penalty}. Non implementa
 * {@code EntityMapper}: le regole infrante arrivano dal service.
 */
@Component
public class StrikeMapper {

    private final RuleMapper ruleMapper;

    public StrikeMapper(RuleMapper ruleMapper) {
        this.ruleMapper = ruleMapper;
    }

    /** Nuova infrazione, senza regole né provvedimenti: li collega il service. */
    public Strike toEntity(StrikeRequest request) {
        return new Strike(request.memberDiscordId(), request.memberUsername(), committedAt(request),
                request.staffDiscordId(), request.staffUsername(), request.reason().strip(), request.severity(),
                messages(request));
    }

    public void merge(Strike strike, StrikeRequest request) {
        strike.setMemberDiscordId(request.memberDiscordId());
        strike.setMemberUsername(request.memberUsername());
        strike.setCommittedAt(committedAt(request));
        strike.setStaffDiscordId(request.staffDiscordId());
        strike.setStaffUsername(request.staffUsername());
        strike.setReason(request.reason().strip());
        strike.setSeverity(request.severity());
        strike.setMessages(messages(request));
    }

    public List<Penalty> toPenalties(StrikeRequest request) {
        return request.penalties().stream().map(this::toPenalty).toList();
    }

    public StrikeResponse toResponse(Strike strike) {
        List<PenaltyResponse> penalties = strike.getPenalties().stream()
                .sorted(Comparator.comparing(Penalty::getType))
                .map(this::toResponse)
                .toList();

        return new StrikeResponse(strike.getId(), strike.getMemberDiscordId(), strike.getMemberUsername(),
                strike.getCommittedAt(), strike.getStaffDiscordId(), strike.getStaffUsername(), strike.getReason(),
                strike.getSeverity(), strike.getMessages(), ruleMapper.toSummaryList(strike.getRules()), penalties);
    }

    public PenaltyResponse toResponse(Penalty penalty) {
        Strike strike = penalty.getStrike();

        return new PenaltyResponse(penalty.getId(), strike.getId(), strike.getCommittedAt(), penalty.getType(),
                penalty.getDurationDays());
    }

    private Penalty toPenalty(PenaltyRequest request) {
        return new Penalty(request.type(), request.durationDays());
    }

    /** Senza una data esplicita l'infrazione è registrata nel momento della richiesta. */
    private static Instant committedAt(StrikeRequest request) {
        return request.committedAt() != null ? request.committedAt() : Instant.now();
    }

    /** Un elenco di messaggi vuoto equivale a nessun messaggio registrato. */
    private static String messages(StrikeRequest request) {
        String messages = request.messages();
        return messages == null || messages.isBlank() ? null : messages.strip();
    }
}
