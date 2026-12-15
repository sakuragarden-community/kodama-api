package it.sakura.garden.kodamaapi.common.exception;

/**
 * Sollevata quando una richiesta, pur formalmente valida, viola una regola di
 * business verificabile solo dal service (es. un comma senza il proprio
 * articolo). Tradotta in {@code 400 Bad Request} dal {@code GlobalExceptionHandler}.
 */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
