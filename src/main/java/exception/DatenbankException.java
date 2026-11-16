package exception;

/**
 * Kapselt technische SQL-Fehler auf der Datenbankschicht als RuntimeException,
 * um die höheren Schichten (Service, Menü) von SQL-spezifischen Imports freizuhalten.
 */
public class DatenbankException extends RuntimeException {
    public DatenbankException(String message, Throwable cause) {
        super(message,  cause);
    }
}
