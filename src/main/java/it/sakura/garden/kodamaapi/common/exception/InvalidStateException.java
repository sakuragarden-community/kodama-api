package it.sakura.garden.kodamaapi.common.exception;

/**
 * Sollevata quando un'operazione non è ammessa nello stato attuale della
 * risorsa (es. partecipare a un ticket chiuso). Tradotta in {@code 409 Conflict}
 * dal {@code GlobalExceptionHandler}.
 */
public class InvalidStateException extends RuntimeException {

    public InvalidStateException(String message) {
        super(message);
    }
}
