package it.sakura.garden.kodamaapi.rule.service;

import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.rule.dto.RuleSetResponse;
import it.sakura.garden.kodamaapi.rule.dto.RuleSetSyncRequest;
import org.springframework.data.domain.Pageable;

/** Logica di business dei set di regole e della loro sincronizzazione con {@code rules.json} del bot. */
public interface RuleSetService {

    PageResponse<RuleSetResponse> findAll(Pageable pageable);

    RuleSetResponse findById(Integer id);

    RuleSetResponse findByCode(String code);

    /**
     * Crea il set se non esiste e ne allinea nome, posizione e regole alla
     * richiesta: le regole sono riconosciute per riferimento ({@code "1"},
     * {@code "1a"}), così quelle invariate conservano l'id e lo storico delle
     * infrazioni che le citano.
     *
     * @throws it.sakura.garden.kodamaapi.common.exception.InvalidRequestException se un riferimento è
     *         duplicato o un comma non ha il proprio articolo nell'elenco
     * @throws it.sakura.garden.kodamaapi.common.exception.ResourceInUseException se andrebbe eliminata
     *         una regola citata da un'infrazione
     */
    RuleSetResponse sync(String code, RuleSetSyncRequest request);

    /**
     * Elimina il set con tutte le sue regole.
     *
     * @throws it.sakura.garden.kodamaapi.common.exception.ResourceInUseException se una delle regole è
     *         citata da un'infrazione
     */
    void delete(String code);
}
