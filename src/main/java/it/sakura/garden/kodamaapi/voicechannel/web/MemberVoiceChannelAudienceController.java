package it.sakura.garden.kodamaapi.voicechannel.web;

import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelAudienceRequest;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelAudienceResponse;
import it.sakura.garden.kodamaapi.voicechannel.service.MemberVoiceChannelAudienceService;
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

/** API CRUD dei pubblici personali con cui i membri limitano l'accesso alle proprie stanze vocali. */
@RestController
@RequestMapping("/api/v1/member-voice-channel-audiences")
public class MemberVoiceChannelAudienceController {

    private final MemberVoiceChannelAudienceService audienceService;

    public MemberVoiceChannelAudienceController(MemberVoiceChannelAudienceService audienceService) {
        this.audienceService = audienceService;
    }

    @GetMapping
    public PageResponse<MemberVoiceChannelAudienceResponse> list(
            @RequestParam(required = false) String memberDiscordId,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {

        return audienceService.findAll(memberDiscordId, pageable);
    }

    @GetMapping("/{id}")
    public MemberVoiceChannelAudienceResponse getById(@PathVariable Integer id) {
        return audienceService.findById(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public ResponseEntity<MemberVoiceChannelAudienceResponse> create(
            @Valid @RequestBody MemberVoiceChannelAudienceRequest request, UriComponentsBuilder uriBuilder) {

        MemberVoiceChannelAudienceResponse created = audienceService.create(request);

        return ResponseEntity
                .created(uriBuilder.path("/api/v1/member-voice-channel-audiences/{id}")
                        .buildAndExpand(created.id()).toUri())
                .body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public MemberVoiceChannelAudienceResponse update(@PathVariable Integer id,
                                                     @Valid @RequestBody MemberVoiceChannelAudienceRequest request) {
        return audienceService.update(id, request);
    }

    /** Con {@code memberDiscordId} elimina il pubblico solo se è stato creato da quel membro. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id,
                                       @RequestParam(required = false) String memberDiscordId) {
        audienceService.delete(id, memberDiscordId);

        return ResponseEntity.noContent().build();
    }
}
