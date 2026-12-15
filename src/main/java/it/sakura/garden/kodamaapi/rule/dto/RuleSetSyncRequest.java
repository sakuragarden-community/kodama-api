package it.sakura.garden.kodamaapi.rule.dto;

import it.sakura.garden.kodamaapi.rule.model.Rule;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Contenuto completo di un set di regole, come definito in {@code rules.json}
 * del bot: la sincronizzazione crea, aggiorna ed elimina le regole del set
 * perché corrispondano esattamente a questo elenco.
 *
 * @param position ordine del set rispetto agli altri, {@code 0} se omesso
 * @param rules    articoli e commi del set; per i commi {@code article} riporta
 *                 anche l'articolo padre (es. {@code "1a"}), che deve comparire
 *                 a sua volta nell'elenco
 */
public record RuleSetSyncRequest(

        @NotBlank(message = "name è obbligatorio")
        @Size(max = 100, message = "name non può superare i 100 caratteri")
        String name,

        @PositiveOrZero(message = "position non può essere negativo")
        Integer position,

        @NotNull(message = "rules è obbligatorio")
        List<@Valid @NotNull(message = "una regola non può essere nulla") Entry> rules) {

    public static final int CONTENT_MAX_LENGTH = 4000;

    /**
     * Regola del set.
     *
     * @param article numero dell'articolo (es. {@code "1"}) o articolo seguito
     *                dalla lettera del comma (es. {@code "1a"})
     * @param content      testo markdown della regola
     * @param shortContent versione breve della regola, max 60 caratteri
     */
    public record Entry(

            @NotBlank(message = "article è obbligatorio")
            @Pattern(regexp = "\\d{1,3}[a-z]?",
                    message = "article deve essere un numero (articolo) o un numero seguito da una lettera minuscola (comma), es. \"1\" o \"1a\"")
            String article,

            @NotBlank(message = "content è obbligatorio")
            @Size(max = CONTENT_MAX_LENGTH, message = "content non può superare i " + CONTENT_MAX_LENGTH + " caratteri")
            String content,

            @NotBlank(message = "shortContent è obbligatorio")
            @Size(max = Rule.SHORT_CONTENT_MAX_LENGTH,
                    message = "shortContent non può superare i " + Rule.SHORT_CONTENT_MAX_LENGTH + " caratteri")
            String shortContent) {
    }
}
