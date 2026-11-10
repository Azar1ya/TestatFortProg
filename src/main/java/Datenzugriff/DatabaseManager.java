package Datenzugriff;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Verwaltet den Aufbau der Datenbankverbindungen für die Anwendung und die Tests.
 */
public class DatabaseManager {

    // Locale Verbindung: DB wird in der Datei ./data/testatdb.mv.db gespeichert

    // DB_CLOSE_DELAY=-1 wird benötigt, damit die Datenbank beim Schließen
    // der Verbindungen nicht sofort beendet wird
    private static final String FILE_URL = "jdbc:h2:./data/testatdb;AUTO_SERVER=TRUE;DB_CLOSE_DELAY=-1";

    // In-Memory-URL für die schnelle Nutzung in den Tests
    private static final String MEMORY_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;";

    private static final String USER = "sa";
    private static final String PASSWORD = "1234";

    /**
     * Baut eine Verbindung zur lokalen, dateibasierten H2-Datenbank auf (Produktivbetrieb).
     *
     * @return Die aktive Datenbankverbindung.
     * @throws SQLException Für den Fall, wenn der Verbindungsaufbau zur Datenbank fehlschlägt.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(FILE_URL, USER, PASSWORD);
    }

    /**
     * Baut eine Verbindung zu einer flüchtigen In-Memory-Datenbank auf,
     * die ideal für schnelle und isolierte Unit-Tests ist.
     *
     * @return Die aktive Test-Datenbankverbindung.
     * @throws SQLException Für den Fall, wenn der Verbindungsaufbau zur Testdatenbank fehlschlägt.
     */
    public static Connection getTestConnection() throws SQLException {
        return DriverManager.getConnection(MEMORY_URL, USER, PASSWORD);
    }
}