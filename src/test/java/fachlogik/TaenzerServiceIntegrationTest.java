package fachlogik;

import exception.GueltigkeitException;

import modell.Taenzer;

import datenzugriff.DatabaseManager;
import datenzugriff.TaenzerDAO;

import testhilfe.DatenBankTestBasis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integrationstests für den Anwendungsfall "Tänzer verwalten" mit einer tatsächlichen
 * (In-Memory-)Datenbank. Der Ausgangszustand wird vor jedem Test durch {@link DatenBankTestBasis}
 * aus schema.sql und testdata.sql neu hergestellt.
 * <p>
 * Wichtige Testdaten (siehe testdata.sql): Es gibt 6 Tänzer. Tänzer 1 hat eine Buchung
 * (darf nicht gelöscht werden), Tänzer 5 hat keine Buchung (darf gelöscht werden).
 */
public class TaenzerServiceIntegrationTest extends DatenBankTestBasis {

    private static final int TAENZER_MIT_BUCHUNG = 1;
    private static final int TAENZER_OHNE_BUCHUNG = 5;
    private static final int UNBEKANNTE_TAENZER_ID = 99;

    private TaenzerService service;

    /**
     * Erzeugt vor jedem Test einen TaenzerService mit der echten DAO.
     * Läuft nach dem Zurücksetzen der Datenbank in {@link DatenBankTestBasis}.
     */
    @BeforeEach
    void serviceAufbauen() {
        service = new TaenzerService(new TaenzerDAO());
    }

    /**
     * Anwendungsfall Tänzer verwalten, Normalfall (Anlegen mit Vereinheitlichung der Eingaben).
     * <p>
     * <b>Ausgangslage:</b> Es gibt 6 Tänzer; die IBAN des neuen Tänzers ist noch nicht vorhanden.<br>
     * <b>Aktion:</b> Tänzer mit Leerzeichen im Vornamen, Geschlecht "Weiblich" und einer IBAN mit Leerzeichen registrieren.<br>
     * <b>Erwartetes Ergebnis:</b> Es gibt einen Tänzer mehr; gespeichert sind der getrimmte Vorname,
     * das Geschlecht "w" und die IBAN ohne Leerzeichen.
     */
    @Test
    @DisplayName("Tänzer anlegen: Datensatz vorhanden, Eingaben vereinheitlicht")
    void taenzerWirdAngelegtUndVereinheitlicht() throws SQLException {
        int vorher = zaehleTaenzer();

        service.registriereTaenzer(new Taenzer("  Anna ", "Beispiel", "Weiblich", "DE89 3704 0044 0532 0130 00"));

        assertEquals(vorher + 1, zaehleTaenzer(), "Genau ein neuer Tänzer erwartet");
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT Vorname, Geschlecht FROM Taenzer WHERE IBAN = ?")) {
            pstmt.setString(1, "DE89370400440532013000");
            try (ResultSet rs = pstmt.executeQuery()) {
                assertTrue(rs.next(), "Tänzer muss mit der vereinheitlichten IBAN gespeichert sein");
                assertEquals("Anna", rs.getString("Vorname"));
                assertEquals("w", rs.getString("Geschlecht"));
            }
        }
    }

    /**
     * Anwendungsfall Tänzer verwalten, Normalfall (Löschen eines unreferenzierten Datensatzes).
     * <p>
     * <b>Ausgangslage:</b> Tänzer 5 existiert und hat keine Buchung.<br>
     * <b>Aktion:</b> Tänzer 5 löschen.<br>
     * <b>Erwartetes Ergebnis:</b> Es gibt einen Tänzer weniger und Tänzer 5 ist nicht mehr vorhanden.
     */
    @Test
    @DisplayName("Tänzer ohne Buchung kann gelöscht werden")
    void taenzerOhneBuchungWirdGeloescht() throws SQLException {
        int vorher = zaehleTaenzer();

        service.taenzerLoeschen(taenzerMitId(TAENZER_OHNE_BUCHUNG));

        assertEquals(vorher - 1, zaehleTaenzer());
        assertFalse(existiertTaenzer(TAENZER_OHNE_BUCHUNG), "Gelöschter Tänzer darf nicht mehr existieren");
    }

    /**
     * Fehlerfall: Löschen eines Tänzers, der in einer Buchung referenziert wird (Fremdschlüssel).
     * <p>
     * <b>Ausgangslage:</b> Tänzer 1 ist laut Testdaten in einer Buchung eingetragen.<br>
     * <b>Aktion:</b> Tänzer 1 löschen.<br>
     * <b>Erwartetes Ergebnis:</b> Fachliche Ablehnung mit {@link GueltigkeitException};
     * Anzahl der Tänzer unverändert und Tänzer 1 existiert weiterhin.
     */
    @Test
    @DisplayName("Tänzer mit Buchung kann nicht gelöscht werden (Fremdschlüssel)")
    void taenzerMitBuchungWirdNichtGeloescht() throws SQLException {
        int vorher = zaehleTaenzer();

        assertThrows(GueltigkeitException.class,
                () -> service.taenzerLoeschen(taenzerMitId(TAENZER_MIT_BUCHUNG)));

        assertEquals(vorher, zaehleTaenzer());
        assertTrue(existiertTaenzer(TAENZER_MIT_BUCHUNG));
    }

    /**
     * Fehlerfall: Löschen eines nicht vorhandenen Datensatzes.
     * <p>
     * <b>Ausgangslage:</b> Ein Tänzer mit der ID 99 existiert nicht.<br>
     * <b>Aktion:</b> Tänzer 99 löschen.<br>
     * <b>Erwartetes Ergebnis:</b> {@link GueltigkeitException} (fehlender Datensatz);
     * Anzahl der Tänzer unverändert.
     */
    @Test
    @DisplayName("Löschen eines unbekannten Tänzers wird abgelehnt")
    void unbekannterTaenzerKannNichtGeloeschtWerden() throws SQLException {
        int vorher = zaehleTaenzer();

        assertThrows(GueltigkeitException.class,
                () -> service.taenzerLoeschen(taenzerMitId(UNBEKANNTE_TAENZER_ID)));

        assertEquals(vorher, zaehleTaenzer());
    }

    // ---------------------------------------------------------------- Hilfsmethoden

    /**
     * Erstellt ein Taenzer-Objekt, das nur die ID enthält (wie es das Menü beim Löschen übergibt).
     *
     * @param id Die Tänzer-ID.
     * @return Das Taenzer-Objekt mit gesetzter ID.
     */
    private Taenzer taenzerMitId(int id) {
        Taenzer taenzer = new Taenzer();
        taenzer.setTaenzerID(id);
        return taenzer;
    }

    /**
     * Zählt die Tänzer über eine eigene, neue Verbindung (festgeschriebener Datenbestand).
     *
     * @return Die Anzahl der Tänzer in der Datenbank.
     */
    private int zaehleTaenzer() throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Taenzer")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /**
     * Prüft direkt in der Datenbank, ob ein Tänzer mit der ID existiert.
     *
     * @param id Die Tänzer-ID.
     * @return true, wenn der Datensatz existiert.
     */
    private boolean existiertTaenzer(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT 1 FROM Taenzer WHERE Taenzer_ID = ?")) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }
}
