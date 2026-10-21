package Exception;

public class BuchungBereitsVorhandenException extends RuntimeException {
    public BuchungBereitsVorhandenException(String message) {
        super(message);
    }
}
