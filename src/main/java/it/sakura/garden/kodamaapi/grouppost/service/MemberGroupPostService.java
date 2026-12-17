package it.sakura.garden.kodamaapi.grouppost.service;

import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.grouppost.dto.MemberGroupPostCreateRequest;
import it.sakura.garden.kodamaapi.grouppost.dto.MemberGroupPostResponse;
import it.sakura.garden.kodamaapi.grouppost.dto.MemberGroupPostUpdateRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;

/** Logica di business degli annunci del cerca gruppo. */
public interface MemberGroupPostService {

    /**
     * @param memberDiscordId solo gli annunci del membro, se valorizzato
     * @param createdBefore   solo gli annunci pubblicati prima dell'istante, se valorizzato
     */
    PageResponse<MemberGroupPostResponse> findAll(String memberDiscordId, Instant createdBefore, Pageable pageable);

    MemberGroupPostResponse findById(Integer id);

    MemberGroupPostResponse findByThreadId(String discordThreadId);

    /**
     * @throws it.sakura.garden.kodamaapi.common.exception.InvalidRequestException se il gioco manca in un annuncio
     *         {@code GAMES} o è presente in un annuncio di altro tipo
     * @throws it.sakura.garden.kodamaapi.common.exception.DuplicateResourceException se il thread è già registrato
     */
    MemberGroupPostResponse create(MemberGroupPostCreateRequest request);

    /** Modifica il contenuto dell'annuncio, l'unico campo modificabile. */
    MemberGroupPostResponse update(Integer id, MemberGroupPostUpdateRequest request);

    void delete(Integer id);
}
