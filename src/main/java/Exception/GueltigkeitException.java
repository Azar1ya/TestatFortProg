package Exception;

/**
 * Eigene fachliche Exception für die Unterscheidung von System- und Logikschichten
 */
public class GueltigkeitException extends IllegalArgumentException {
    public GueltigkeitException(String message) {
        super(message);
    }
}
