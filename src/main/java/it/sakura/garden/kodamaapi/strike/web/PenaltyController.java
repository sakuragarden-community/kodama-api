package it.sakura.garden.kodamaapi.strike.web;

import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.strike.dto.PenaltyResponse;
import it.sakura.garden.kodamaapi.strike.service.PenaltyService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Consultazione dei provvedimenti applicati ai membri, senza le infrazioni a
 * cui appartengono. Si creano e modificano insieme all'infrazione, da
 * {@code /strikes}.
 */
@RestController
@RequestMapping("/api/v1/penalties")
public class PenaltyController {

    private final PenaltyService penaltyService;

    public PenaltyController(PenaltyService penaltyService) {
        this.penaltyService = penaltyService;
    }

    @GetMapping
    public PageResponse<PenaltyResponse> list(
            @RequestParam(required = false) String discordId,
            @RequestParam(required = false) String username,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {

        return penaltyService.findAll(discordId, username, pageable);
    }
}
