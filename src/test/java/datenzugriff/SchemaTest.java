package datenzugriff;

import testhilfe.DatenBankTestBasis;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;
//Halo
/**
 * Tests, dass das tatsächlich angelegte Datenbankschema die Datenbeziehungen schützt
 * (Fremdschlüssel und Eindeutigkeit der Tabelle Buchungen). Die Tests schreiben absichtlich direkt per SQL,
 * um das Schema unabhängig von der Fachlogik zu prüfen.
 * <p>
 * Wichtige Testdaten (testdata.sql): Veranstaltung 1, Tänzer 1 und Kleid 1 existieren;
 * die Buchung (Veranstaltung 1, Tänzer 1) existiert bereits.
 */
public class SchemaTest extends DatenBankTestBasis {
    /**
     * Wirksamkeit der Fremdschlüssel.
     * <p>
     * <b>Ausgangslage:</b> Die Tabelle Buchungen enthält die Testdaten; die IDs 999 existieren in keiner Tabelle.<br>
     * <b>Aktion:</b> Eine Buchung mit unbekannter Veranstaltung, mit unbekanntem Tänzer und mit unbekannter Kleidung
     * direkt in die Datenbank einfügen.<br>
     * <b>Erwartetes Ergebnis:</b> Jeder Versuch scheitert mit einer SQLException der Constraint-Klasse (SQLState 23);
     * die Anzahl der Buchungen bleibt unverändert.
     */
    @Test
    @DisplayName("Fremdschlüssel: Buchung mit unbekannter Veranstaltung, Tänzer oder Kleidung wird von der DB abgelehnt")
    void fremdschluesselVerhindernUngueltigeBuchungen() throws SQLException {
        int vorher = zaehleBuchungen();

        assertConstraintVerletzung(() -> fuegeBuchungEin(999, 2, 2));  // unbekannte Veranstaltung
        assertConstraintVerletzung(() -> fuegeBuchungEin(4, 999, 2));  // unbekannter Tänzer
        assertConstraintVerletzung(() -> fuegeBuchungEin(4, 2, 999));  // unbekannte Kleidung

        assertEquals(vorher, zaehleBuchungen());
    }

    /**
     * Wirksamkeit der Eindeutigkeitsbedingung (ein Tänzer pro Veranstaltung nur einmal).
     * <p>
     * <b>Ausgangslage:</b> Tänzer 1 ist laut Testdaten bereits für Veranstaltung 1 gebucht.<br>
     * <b>Aktion:</b> Dieselbe Kombination aus Veranstaltung 1 und Tänzer 1 mit einem anderen Kleid erneut einfügen.<br>
     * <b>Erwartetes Ergebnis:</b> SQLException der Constraint-Klasse (SQLState 23…); die Anzahl der Buchungen bleibt unverändert.
     */
    @Test
    @DisplayName("Eindeutigkeit: dieselbe Kombination aus Veranstaltung und Tänzer wird von der DB abgelehnt")
    void doppelteKombinationWirdVonDerDatenbankAbgelehnt() throws SQLException {
        int vorher = zaehleBuchungen();

        assertConstraintVerletzung(() -> fuegeBuchungEin(1, 1, 2));

        assertEquals(vorher, zaehleBuchungen());
    }

    // ---------------------------------------------------------------- Hilfsmethoden

    /**
     * Ein SQL-Schritt, der eine SQLException werfen darf.
     */
    @FunctionalInterface
    private interface SqlSchritt {
        void ausfuehren() throws SQLException;
    }

    /**
     * Prüft, dass der übergebene Schritt an einer Constraint-Verletzung der Datenbank scheitert.
     *
     * @param schritt Der auszuführende SQL-Schritt.
     */
    private void assertConstraintVerletzung(SqlSchritt schritt) {
        SQLException fehler = assertThrows(SQLException.class, schritt::ausfuehren);
        assertNotNull(fehler.getSQLState());
        assertTrue(fehler.getSQLState().startsWith("23"),
                "Erwartet wurde eine Constraint-Verletzung (SQLState 23…), war: " + fehler.getSQLState());
    }

    /**
     * Fügt direkt per SQL eine Einzelbuchung (Gebühr 50.00) ein, ohne die Fachlogik zu verwenden.
     *
     * @param vatID Die ID der Veranstaltung.
     * @param taenzerID Die ID des Tänzers.
     * @param kleidID Die ID des Kleidungsstücks.
     */
    private void fuegeBuchungEin(int vatID, int taenzerID, int kleidID) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "INSERT INTO Buchungen (VAT_ID, Taenzer_ID, Kleid_ID, TeilDesTeams, Gebuehr) " +
                             "VALUES (?, ?, ?, false, 50.00)")) {
            pstmt.setInt(1, vatID);
            pstmt.setInt(2, taenzerID);
            pstmt.setInt(3, kleidID);
            pstmt.executeUpdate();
        }
    }

    /**
     * Zählt die Buchungen über eine eigene, neue Verbindung (festgeschriebener Datenbestand).
     *
     * @return Die Anzahl der Buchungen in der Datenbank.
     */
    private int zaehleBuchungen() throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Buchungen")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}