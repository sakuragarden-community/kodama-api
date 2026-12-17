package it.sakura.garden.kodamaapi.grouppost.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Payload di modifica di un annuncio: dopo la pubblicazione cambia solo il
 * contenuto. Il limite segue la descrizione di un embed Discord.
 */
public record MemberGroupPostUpdateRequest(

        @NotBlank(message = "content è obbligatorio")
        @Size(max = CONTENT_MAX_LENGTH, message = "content non può superare i " + CONTENT_MAX_LENGTH + " caratteri")
        String content) {

    public static final int CONTENT_MAX_LENGTH = 4000;
}
