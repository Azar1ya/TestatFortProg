package Exception;

/**
 * Wird geworfen, wenn eine Aktion aufgrund des aktuellen Verfügbarkeitsstatus
 * eines Kleidungsstücks fachlich nicht zulässig ist (z.B. Ausleihe eines bereits verliehenen Kleids).
 */
public class KleidungsStatusException extends GueltigkeitException {
    public KleidungsStatusException(String message) {
        super(message);
    }
}
