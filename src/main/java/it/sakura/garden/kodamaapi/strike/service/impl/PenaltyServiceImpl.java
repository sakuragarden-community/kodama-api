package it.sakura.garden.kodamaapi.strike.service.impl;

import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.strike.dto.PenaltyResponse;
import it.sakura.garden.kodamaapi.strike.mapper.StrikeMapper;
import it.sakura.garden.kodamaapi.strike.repository.PenaltyRepository;
import it.sakura.garden.kodamaapi.strike.service.PenaltyService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Implementazione di {@link PenaltyService}, con accesso ai dati delegato al repository. */
@Service
@Transactional(readOnly = true)
public class PenaltyServiceImpl implements PenaltyService {

    private final PenaltyRepository penaltyRepository;
    private final StrikeMapper strikeMapper;

    public PenaltyServiceImpl(PenaltyRepository penaltyRepository, StrikeMapper strikeMapper) {
        this.penaltyRepository = penaltyRepository;
        this.strikeMapper = strikeMapper;
    }

    @Override
    public PageResponse<PenaltyResponse> findAll(String discordId, String username, Pageable pageable) {
        return PageResponse.from(penaltyRepository.search(blankToNull(discordId), blankToNull(username), pageable),
                strikeMapper::toResponse);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
