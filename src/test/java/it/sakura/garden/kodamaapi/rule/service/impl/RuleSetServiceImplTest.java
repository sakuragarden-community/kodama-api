package it.sakura.garden.kodamaapi.rule.service.impl;

import it.sakura.garden.kodamaapi.common.exception.InvalidRequestException;
import it.sakura.garden.kodamaapi.common.exception.ResourceInUseException;
import it.sakura.garden.kodamaapi.rule.dto.RuleResponse;
import it.sakura.garden.kodamaapi.rule.dto.RuleSetResponse;
import it.sakura.garden.kodamaapi.rule.dto.RuleSetSyncRequest;
import it.sakura.garden.kodamaapi.rule.mapper.RuleMapper;
import it.sakura.garden.kodamaapi.rule.model.Rule;
import it.sakura.garden.kodamaapi.rule.model.RuleSet;
import it.sakura.garden.kodamaapi.rule.repository.RuleRepository;
import it.sakura.garden.kodamaapi.rule.repository.RuleSetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Verifica la sincronizzazione dei set di regole: gerarchia articoli/commi, validazione ed eliminazioni. */
@ExtendWith(MockitoExtension.class)
class RuleSetServiceImplTest {

    @Mock
    private RuleSetRepository ruleSetRepository;

    @Mock
    private RuleRepository ruleRepository;

    private RuleSetServiceImpl ruleSetService;

    private final AtomicInteger ids = new AtomicInteger();

    @BeforeEach
    void setUp() {
        ruleSetService = new RuleSetServiceImpl(ruleSetRepository, ruleRepository, new RuleMapper());
    }

    private static RuleSetSyncRequest.Entry entry(String article, String content) {
        return new RuleSetSyncRequest.Entry(article, content, "Breve " + article);
    }

    /** Simula il salvataggio assegnando un id progressivo. */
    private <T> T withId(T entity) {
        ReflectionTestUtils.setField(entity, "id", ids.incrementAndGet());
        return entity;
    }

    @Test
    @DisplayName("i commi del JSON diventano figli del proprio articolo, con la sola lettera come articolo")
    void syncBuildsHierarchy() {
        when(ruleSetRepository.findByCode("fundamental")).thenReturn(Optional.empty());
        when(ruleSetRepository.save(any())).thenAnswer(invocation -> withId(invocation.getArgument(0)));
        when(ruleRepository.save(any())).thenAnswer(invocation -> withId(invocation.getArgument(0)));

        // Il comma precede il proprio articolo e l'articolo 10 precede il 2: conta il riferimento, non l'ordine
        RuleSetResponse response = ruleSetService.sync("fundamental", new RuleSetSyncRequest(
                "Regole Fondamentali", 1, List.of(
                        entry("1b", "Comma b"),
                        entry("10", "Articolo dieci"),
                        entry("01", "Articolo uno"),
                        entry("1a", "Comma a"),
                        entry("2", "Articolo due"))));

        assertThat(response.name()).isEqualTo("Regole Fondamentali");
        assertThat(response.rules()).extracting(RuleResponse::reference).containsExactly("1", "2", "10");

        RuleResponse first = response.rules().getFirst();
        assertThat(first.article()).isEqualTo("1");
        assertThat(first.children()).extracting(RuleResponse::article).containsExactly("a", "b");
        assertThat(first.children()).extracting(RuleResponse::reference).containsExactly("1a", "1b");
    }

    @Test
    @DisplayName("un comma senza il proprio articolo viene rifiutato")
    void syncRejectsOrphanChild() {
        RuleSetSyncRequest request = new RuleSetSyncRequest("Set", 0, List.of(entry("3a", "Comma orfano")));

        assertThatThrownBy(() -> ruleSetService.sync("set", request))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("3a");
        verify(ruleSetRepository, never()).save(any());
    }

    @Test
    @DisplayName("un articolo ripetuto viene rifiutato, anche se scritto con zeri iniziali")
    void syncRejectsDuplicates() {
        RuleSetSyncRequest request = new RuleSetSyncRequest("Set", 0, List.of(entry("1", "Uno"), entry("01", "Uno bis")));

        assertThatThrownBy(() -> ruleSetService.sync("set", request))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("ripetuto");
    }

    @Test
    @DisplayName("le regole invariate conservano l'id, quelle modificate vengono aggiornate")
    void syncKeepsExistingRules() {
        RuleSet ruleSet = withId(new RuleSet("set", "Set", 0));
        Rule article = withId(new Rule(ruleSet, "1", "Vecchio testo", "Breve 1", null));
        Rule comma = withId(new Rule(ruleSet, "a", "Comma", "Breve 1a", article));
        ruleSet.getRules().addAll(List.of(article, comma));
        when(ruleSetRepository.findByCode("set")).thenReturn(Optional.of(ruleSet));

        RuleSetResponse response = ruleSetService.sync("set", new RuleSetSyncRequest("Set", 0, List.of(
                entry("1", "Nuovo testo"), entry("1a", "Comma"))));

        assertThat(response.rules().getFirst().id()).isEqualTo(article.getId());
        assertThat(response.rules().getFirst().content()).isEqualTo("Nuovo testo");
        assertThat(response.rules().getFirst().shortContent()).isEqualTo("Breve 1");
        assertThat(response.rules().getFirst().children().getFirst().id()).isEqualTo(comma.getId());
        verify(ruleRepository, never()).save(any());
    }

    @Test
    @DisplayName("non si possono eliminare regole citate da un'infrazione")
    void syncRefusesToDeleteReferencedRules() {
        RuleSet ruleSet = withId(new RuleSet("set", "Set", 0));
        Rule article = withId(new Rule(ruleSet, "1", "Articolo", "Breve 1", null));
        Rule comma = withId(new Rule(ruleSet, "a", "Comma", "Breve 1a", article));
        ruleSet.getRules().addAll(List.of(article, comma));
        when(ruleSetRepository.findByCode("set")).thenReturn(Optional.of(ruleSet));
        when(ruleRepository.findIdsReferencedByStrikes(anyCollection())).thenReturn(List.of(comma.getId()));

        RuleSetSyncRequest request = new RuleSetSyncRequest("Set", 0, List.of(entry("1", "Articolo")));

        assertThatThrownBy(() -> ruleSetService.sync("set", request))
                .isInstanceOf(ResourceInUseException.class)
                .hasMessageContaining("1a");
        verify(ruleRepository, never()).deleteAll(any());
    }
}
