package it.sakura.garden.kodamaapi.strike.service;

import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.strike.dto.StrikeRequest;
import it.sakura.garden.kodamaapi.strike.dto.StrikeResponse;
import org.springframework.data.domain.Pageable;

/** Logica di business delle infrazioni e dei relativi provvedimenti. */
public interface StrikeService {

    /**
     * Infrazioni di un membro, cercato per Discord ID o, per le infrazioni
     * migrate senza ID, per username; tutte se entrambi i filtri sono assenti.
     */
    PageResponse<StrikeResponse> findAll(String discordId, String username, Pageable pageable);

    StrikeResponse findById(Integer id);

    StrikeResponse create(StrikeRequest request);

    /** Aggiornamento completo: regole e provvedimenti vengono sostituiti da quelli della richiesta. */
    StrikeResponse update(Integer id, StrikeRequest request);

    void delete(Integer id);
}
