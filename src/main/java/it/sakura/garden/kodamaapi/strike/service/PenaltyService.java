package it.sakura.garden.kodamaapi.strike.service;

import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.strike.dto.PenaltyResponse;
import org.springframework.data.domain.Pageable;

/** Consultazione dei provvedimenti, indipendente dalle infrazioni a cui appartengono. */
public interface PenaltyService {

    /** Provvedimenti applicati a un membro, con gli stessi filtri di {@link StrikeService#findAll}. */
    PageResponse<PenaltyResponse> findAll(String discordId, String username, Pageable pageable);
}
