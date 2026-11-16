package exception;

/**
 * Wird geworfen, wenn ein Tänzer bereits für die ausgewählte Veranstaltung registriert ist,
 * um Doppelbuchungen zu verhindern.
 */
public class BuchungBereitsVorhandenException extends GueltigkeitException {
    public BuchungBereitsVorhandenException(String message) {
        super(message);
    }
}
