package it.sakura.garden.kodamaapi.rule.web;

import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.rule.dto.RuleSetResponse;
import it.sakura.garden.kodamaapi.rule.dto.RuleSetSyncRequest;
import it.sakura.garden.kodamaapi.rule.service.RuleSetService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API dei set di regole. La scrittura avviene solo per sincronizzazione di un
 * intero set, a partire da {@code rules.json} del bot (comando {@code /setup}).
 */
@RestController
@RequestMapping("/api/v1/rule-sets")
public class RuleSetController {

    private final RuleSetService ruleSetService;

    public RuleSetController(RuleSetService ruleSetService) {
        this.ruleSetService = ruleSetService;
    }

    @GetMapping
    public PageResponse<RuleSetResponse> list(
            @PageableDefault(size = 20, sort = "position", direction = Sort.Direction.ASC) Pageable pageable) {

        return ruleSetService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public RuleSetResponse getById(@PathVariable Integer id) {
        return ruleSetService.findById(id);
    }

    @GetMapping("/by-code/{code}")
    public RuleSetResponse getByCode(@PathVariable String code) {
        return ruleSetService.findByCode(code);
    }

    /** Crea o allinea il set al contenuto inviato (upsert idempotente). */
    @PutMapping("/by-code/{code}")
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public RuleSetResponse sync(@PathVariable String code, @Valid @RequestBody RuleSetSyncRequest request) {
        return ruleSetService.sync(code, request);
    }

    @DeleteMapping("/by-code/{code}")
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable String code) {
        ruleSetService.delete(code);

        return ResponseEntity.noContent().build();
    }
}
