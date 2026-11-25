package datenzugriff;

import exception.DatenbankException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Verwaltet den Aufbau der Datenbankverbindungen für die Anwendung und die Tests.
 */
public class DatabaseManager {

    // Nur für Tests: überschreibt die Verbindungs-URL, z. B. um einen Verbindungsfehler zu simulieren
    private static String urlUeberschreibung = null;
    public static void setzeUrlFuerTest(String url) {urlUeberschreibung = url;}
    public static void setzeUrlZurueck() {urlUeberschreibung = null;}

    private static boolean testModus = false;

    public static void aktiviereTestModus() {
        testModus = true;
    }

    /**
     * Schaltet den Testmodus wieder aus.
     * Danach liefert getConnection() wieder die Verbindung zur normalen Datei-Datenbank.
     */
    public static void deaktiviereTestModus() {
        testModus = false;
    }

    // Locale Verbindung: DB wird in der Datei ./data/testatdb.mv.db gespeichert

    // DB_CLOSE_DELAY=-1 wird benötigt, damit die Datenbank beim Schließen
    // der Verbindungen nicht sofort beendet wird

    // Die Standard-URL OHNE Init (für den normalen Betrieb)
    private static final String FILE_URL = "jdbc:h2:./data/testatdb;AUTO_SERVER=TRUE;DB_CLOSE_DELAY=-1;";

    // Die Setup-URL MIT Init (nur für den allerersten Start)
    private static final String fINIT_URL = FILE_URL + "INIT=RUNSCRIPT FROM 'classpath:schema.sql'\\;RUNSCRIPT FROM 'classpath:demo-data.sql'";

    // In-Memory-URL für die schnelle Nutzung in den Tests
    private static final String MEMORY_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;";

    private static final String USER = "sa";
    private static final String PASSWORD = "1234";

    /**
     * Baut die Datenbankstruktur bzw. verwendet die bestehende Datenbank.
     * Darf nur ein einziges Mal beim Programmstart aufgerufen werden.
     */
    public static void initialisiereDatenbank() {
        // Skripte nur beim allerersten Start (Datei existiert noch nicht)
        boolean erstStart = !java.nio.file.Files.exists(java.nio.file.Path.of("data", "testatdb.mv.db"));
        String url = erstStart ? fINIT_URL : FILE_URL;

        try (Connection conn = DriverManager.getConnection(url, USER, PASSWORD)) {
            System.out.println(erstStart
                    ? "Datenbank wurde neu aufgebaut und mit Startdaten befüllt."
                    : "Bestehende Datenbank wird verwendet.");
        } catch (SQLException e) {
            throw new DatenbankException("Kritischer Fehler beim Datenbank-Setup: ", e);
        }
    }

    /**
     * Je nachdem ob testModus den Wert 'true' oder 'false' hat, wird eine Verbindung entweder
     * zu einer testatdb oder testdb hergestellt.
     *
     * @return Die aktive (Test-)Datenbankverbindung.
     * @throws SQLException Falls der Verbindungsaufbau zur Datenbank fehlschlägt.
     */
    public static Connection getConnection() throws SQLException {
        if (urlUeberschreibung != null) {
            return DriverManager.getConnection(urlUeberschreibung, USER, PASSWORD);
        }
        if (testModus) {
            return DriverManager.getConnection(MEMORY_URL, USER, PASSWORD);
        }
        return DriverManager.getConnection(FILE_URL, USER, PASSWORD);
    }
}