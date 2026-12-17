package it.sakura.garden.kodamaapi.voicechannel.web;

import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelCreateRequest;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelResponse;
import it.sakura.garden.kodamaapi.voicechannel.dto.MemberVoiceChannelUpdateRequest;
import it.sakura.garden.kodamaapi.voicechannel.service.MemberVoiceChannelService;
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

/**
 * API CRUD delle stanze vocali create dai membri. Il bot crea ed elimina il
 * canale su Discord e ne registra qui il riferimento.
 */
@RestController
@RequestMapping("/api/v1/member-voice-channels")
public class MemberVoiceChannelController {

    private final MemberVoiceChannelService voiceChannelService;

    public MemberVoiceChannelController(MemberVoiceChannelService voiceChannelService) {
        this.voiceChannelService = voiceChannelService;
    }

    @GetMapping
    public PageResponse<MemberVoiceChannelResponse> list(
            @RequestParam(required = false) String memberDiscordId,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {

        return voiceChannelService.findAll(memberDiscordId, pageable);
    }

    @GetMapping("/{id}")
    public MemberVoiceChannelResponse getById(@PathVariable Integer id) {
        return voiceChannelService.findById(id);
    }

    /** Lookup per ID del canale vocale Discord. */
    @GetMapping("/by-channel/{channelId}")
    public MemberVoiceChannelResponse getByChannelId(@PathVariable String channelId) {
        return voiceChannelService.findByChannelId(channelId);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public ResponseEntity<MemberVoiceChannelResponse> create(@Valid @RequestBody MemberVoiceChannelCreateRequest request,
                                                             UriComponentsBuilder uriBuilder) {
        MemberVoiceChannelResponse created = voiceChannelService.create(request);

        return ResponseEntity
                .created(uriBuilder.path("/api/v1/member-voice-channels/{id}").buildAndExpand(created.id()).toUri())
                .body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public MemberVoiceChannelResponse update(@PathVariable Integer id,
                                             @Valid @RequestBody MemberVoiceChannelUpdateRequest request) {
        return voiceChannelService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('BOT', 'ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        voiceChannelService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
