package testhilfe;

import datenzugriff.DatabaseManager;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gemeinsame Basis für alle Tests mit einer tatsächlichen Datenbank.
 * Vor JEDEM Test wird die In-Memory-Datenbank vollständig geleert und aus den
 * SQL-Skripten neu aufgebaut. Dadurch ist jeder Test unabhängig von anderen Tests
 * und vom persönlichen Datenbestand der Datei-Datenbank.
 */
public abstract class DatenBankTestBasis {
    /**
     * Schaltet auf die In-Memory-Datenbank um und stellt den definierten Ausgangszustand her:
     * Schema (src/main/resources/schema.sql) und Testdaten (src/test/resources/testdata.sql).
     */
    @BeforeEach
    protected void datenbankZuruecksetzen() throws SQLException {
        DatabaseManager.aktiviereTestModus();

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DROP ALL OBJECTS");
            stmt.execute("RUNSCRIPT FROM 'classpath:schema.sql' CHARSET 'UTF-8'");
            stmt.execute("RUNSCRIPT FROM 'classpath:testdata.sql' CHARSET 'UTF-8'");
        }
    }

    /**
     * Wird einmal nach allen Tests einer Klasse ausgeführt und schaltet zurück auf den Normalbetrieb,
     * damit der Testmodus nicht in andere Klassen derselben JVM durchsickert.
     */
    @AfterAll
    protected static void testModusBeenden() {
        DatabaseManager.deaktiviereTestModus();
    }
}