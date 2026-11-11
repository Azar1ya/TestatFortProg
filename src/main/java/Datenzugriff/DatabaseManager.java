package Datenzugriff;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Verwaltet den Aufbau der Datenbankverbindungen für die Anwendung und die Tests.
 */
public class DatabaseManager {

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
    private static final String INIT_URL = FILE_URL + ";INIT=RUNSCRIPT FROM 'classpath:schema.sql'\\;RUNSCRIPT FROM 'classpath:data.sql'";

    // In-Memory-URL für die schnelle Nutzung in den Tests
    private static final String MEMORY_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;";

    private static final String USER = "sa";
    private static final String PASSWORD = "1234";

    /**
     * Baut die Datenbankstruktur frisch auf und füllt sie mit Testdaten.
     * Darf nur ein einziges Mal beim Programmstart aufgerufen werden.
     */
    public static void initialisiereDatenbank() {
        // Wir bauen einmalig eine Verbindung mit der INIT_URL auf.
        // H2 führt die Skripte aus, danach schließt der try-Block die Verbindung sofort wieder.
        try (Connection conn = DriverManager.getConnection(INIT_URL, USER, PASSWORD)) {
            System.out.println("Datenbank wurde erfolgreich initialisiert und mit Startdaten befüllt.");
        } catch (SQLException e) {
            System.err.println("Kritischer Fehler beim Datenbank-Setup: " + e.getMessage());
            System.exit(1); // Bricht das Programm ab, wenn die DB nicht gebaut werden konnte
        }
    }

    /**
     * Je nachdem ob testModus den Wert 'true' oder 'false' hat, wird eine Verbindung entweder
     * zu einer
     *
     * @return Die aktive (Test-)Datenbankverbindung
     * @throws SQLException Falls der Verbindungsaufbau zur Datenbank fehlschlägt
     */
    public static Connection getConnection() throws SQLException {
        if (testModus) {
            return DriverManager.getConnection(MEMORY_URL, USER, PASSWORD);
        }
        return DriverManager.getConnection(FILE_URL, USER, PASSWORD);
    }
}