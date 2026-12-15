package it.sakura.garden.kodamaapi.strike.service.impl;

import it.sakura.garden.kodamaapi.common.exception.InvalidRequestException;
import it.sakura.garden.kodamaapi.common.exception.ResourceNotFoundException;
import it.sakura.garden.kodamaapi.rule.mapper.RuleMapper;
import it.sakura.garden.kodamaapi.rule.repository.RuleRepository;
import it.sakura.garden.kodamaapi.strike.dto.PenaltyRequest;
import it.sakura.garden.kodamaapi.strike.dto.StrikeRequest;
import it.sakura.garden.kodamaapi.strike.dto.StrikeResponse;
import it.sakura.garden.kodamaapi.strike.mapper.StrikeMapper;
import it.sakura.garden.kodamaapi.strike.model.PenaltyType;
import it.sakura.garden.kodamaapi.strike.model.StrikeSeverity;
import it.sakura.garden.kodamaapi.strike.repository.StrikeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Verifica le regole di business delle infrazioni: provvedimenti, messaggi registrati e regole infrante. */
@ExtendWith(MockitoExtension.class)
class StrikeServiceImplTest {

    @Mock
    private StrikeRepository strikeRepository;

    @Mock
    private RuleRepository ruleRepository;

    private StrikeServiceImpl strikeService;

    @BeforeEach
    void setUp() {
        strikeService = new StrikeServiceImpl(strikeRepository, ruleRepository, new StrikeMapper(new RuleMapper()),
                JsonMapper.builder().build());
    }

    private static StrikeRequest request(String messages, List<Integer> ruleIds, PenaltyRequest... penalties) {
        return new StrikeRequest("111", "membro", null, "222", "staff", "  Motivazione  ", StrikeSeverity.MODERATE,
                messages, ruleIds, List.of(penalties));
    }

    @Test
    @DisplayName("l'infrazione viene salvata con i provvedimenti collegati e la data corrente se omessa")
    void createLinksPenalties() {
        when(strikeRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        StrikeResponse response = strikeService.create(request("[]", null,
                new PenaltyRequest(PenaltyType.TIMEOUT, 7), new PenaltyRequest(PenaltyType.WARNING, null)));

        assertThat(response.reason()).isEqualTo("Motivazione");
        assertThat(response.committedAt()).isNotNull();
        assertThat(response.penalties()).extracting(penalty -> penalty.type())
                .containsExactly(PenaltyType.WARNING, PenaltyType.TIMEOUT);
        assertThat(response.rules()).isEmpty();
    }

    @Test
    @DisplayName("un timeout senza durata viene rifiutato")
    void timeoutRequiresDuration() {
        StrikeRequest request = request(null, null, new PenaltyRequest(PenaltyType.TIMEOUT, null));

        assertThatThrownBy(() -> strikeService.create(request))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("TIMEOUT");
        verify(strikeRepository, never()).save(any());
    }

    @Test
    @DisplayName("i messaggi registrati devono essere un array JSON")
    void messagesMustBeJsonArray() {
        StrikeRequest request = request("{\"id\": 1}", null, new PenaltyRequest(PenaltyType.WARNING, null));

        assertThatThrownBy(() -> strikeService.create(request))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("messages");
    }

    @Test
    @DisplayName("una regola infranta inesistente produce un 404")
    void unknownRuleIsNotFound() {
        when(ruleRepository.findAllById(any())).thenReturn(List.of());
        StrikeRequest request = request(null, List.of(42), new PenaltyRequest(PenaltyType.WARNING, null));

        assertThatThrownBy(() -> strikeService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("42");
    }
}
