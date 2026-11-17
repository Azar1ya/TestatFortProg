package testhilfe;

import datenzugriff.DatabaseManager;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

/**
 * Basis für Unit-Tests der Services. Die Validierung greift vor jedem Datenbankzugriff;
 * der Testmodus stellt sicher, dass auch bei einem unerwartet durchgelassenen Aufruf
 * nie die persönliche Datei-Datenbank verwendet wird.
 */
public abstract class UnitTestBasis {

    @BeforeAll
    protected static void testModusStarten() {
        DatabaseManager.aktiviereTestModus();
    }

    @AfterAll
    protected static void testModusBeenden() {
        DatabaseManager.deaktiviereTestModus();
    }
}