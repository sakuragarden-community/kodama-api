package it.sakura.garden.kodamaapi.strike.web;

import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.strike.dto.StrikeRequest;
import it.sakura.garden.kodamaapi.strike.dto.StrikeResponse;
import it.sakura.garden.kodamaapi.strike.service.StrikeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

/** API CRUD sulle infrazioni del log di moderazione, con i relativi provvedimenti. */
@RestController
@RequestMapping("/api/v1/strikes")
public class StrikeController {

    private final StrikeService strikeService;

    public StrikeController(StrikeService strikeService) {
        this.strikeService = strikeService;
    }

    /** Lista paginata in ordine cronologico, filtrabile per membro con {@code ?discordId=} e {@code ?username=}. */
    @GetMapping
    public PageResponse<StrikeResponse> list(
            @RequestParam(required = false) String discordId,
            @RequestParam(required = false) String username,
            @PageableDefault(size = 20)
            @SortDefault.SortDefaults({
                    @SortDefault(sort = "committedAt", direction = Sort.Direction.ASC),
                    @SortDefault(sort = "id", direction = Sort.Direction.ASC)
            }) Pageable pageable) {

        return strikeService.findAll(discordId, username, pageable);
    }

    @GetMapping("/{id}")
    public StrikeResponse getById(@PathVariable Integer id) {
        return strikeService.findById(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public ResponseEntity<StrikeResponse> create(@Valid @RequestBody StrikeRequest request,
                                                 UriComponentsBuilder uriBuilder) {
        StrikeResponse created = strikeService.create(request);

        return ResponseEntity
                .created(uriBuilder.path("/api/v1/strikes/{id}").buildAndExpand(created.id()).toUri())
                .body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public StrikeResponse update(@PathVariable Integer id, @Valid @RequestBody StrikeRequest request) {
        return strikeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        strikeService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
