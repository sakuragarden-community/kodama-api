package it.sakura.garden.kodamaapi.grouppost.web;

import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.grouppost.dto.MemberGroupPostCreateRequest;
import it.sakura.garden.kodamaapi.grouppost.dto.MemberGroupPostResponse;
import it.sakura.garden.kodamaapi.grouppost.dto.MemberGroupPostUpdateRequest;
import it.sakura.garden.kodamaapi.grouppost.service.MemberGroupPostService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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

import java.time.Instant;

/**
 * API CRUD degli annunci del cerca gruppo. Il bot pubblica messaggio e thread
 * su Discord e ne registra qui il riferimento.
 */
@RestController
@RequestMapping("/api/v1/member-group-posts")
public class MemberGroupPostController {

    private final MemberGroupPostService memberGroupPostService;

    public MemberGroupPostController(MemberGroupPostService memberGroupPostService) {
        this.memberGroupPostService = memberGroupPostService;
    }

    @GetMapping
    public PageResponse<MemberGroupPostResponse> list(
            @RequestParam(required = false) String memberDiscordId,
            @RequestParam(required = false) Instant createdBefore,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {

        return memberGroupPostService.findAll(memberDiscordId, createdBefore, pageable);
    }

    @GetMapping("/{id}")
    public MemberGroupPostResponse getById(@PathVariable Integer id) {
        return memberGroupPostService.findById(id);
    }

    /** Lookup per thread Discord dell'annuncio, che ha lo stesso ID del messaggio. */
    @GetMapping("/by-thread/{threadId}")
    public MemberGroupPostResponse getByThreadId(@PathVariable String threadId) {
        return memberGroupPostService.findByThreadId(threadId);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public ResponseEntity<MemberGroupPostResponse> create(@Valid @RequestBody MemberGroupPostCreateRequest request,
                                                          UriComponentsBuilder uriBuilder) {
        MemberGroupPostResponse created = memberGroupPostService.create(request);

        return ResponseEntity
                .created(uriBuilder.path("/api/v1/member-group-posts/{id}").buildAndExpand(created.id()).toUri())
                .body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public MemberGroupPostResponse update(@PathVariable Integer id,
                                          @Valid @RequestBody MemberGroupPostUpdateRequest request) {
        return memberGroupPostService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        memberGroupPostService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
