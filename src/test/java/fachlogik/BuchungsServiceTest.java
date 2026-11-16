package fachlogik;

import datenzugriff.BuchungDAO;
import datenzugriff.DatabaseManager;
import datenzugriff.KleidungDAO;
import datenzugriff.TaenzerDAO;
import datenzugriff.VeranstaltungDAO;

import exception.BuchungBereitsVorhandenException;
import exception.DatenbankException;
import exception.GueltigkeitException;
import exception.KleidungsStatusException;

import modell.Buchung;

import testhilfe.DatenBankTestBasis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integrationstests für den Anwendungsfall "Buchung erstellen" mit einer tatsächlichen
 * (In-Memory-)Datenbank. Der Ausgangszustand wird vor jedem Test durch {@link DatenBankTestBasis}
 * aus schema.sql und testdata.sql neu hergestellt.
 *
 * Testdaten (siehe testdata.sql): Tänzer 5 (m) hat keine Buchung; Veranstaltungen 4-6 sind buchbar,
 * 2 (vergangen) und 3 (weniger als 1 Woche) nicht; Kleid 6 (Einzel, m) und Kleid 11 (Gruppe, m) sind frei.
 */

public class BuchungsServiceTest extends DatenBankTestBasis {

    private static final int TAENZER_OHNE_BUCHUNG = 5;
    private static final int VERANSTALTUNG_BUCHBAR = 5;
    private static final int KLEID_EINZEL_FREI = 6;
    private static final int KLEID_GRUPPE_FREI = 11;

    private BuchungsService buchungsService;

    @BeforeEach
    void serviceAufbauen() {
        buchungsService = erzeugeService(new BuchungDAO());
    }

    private BuchungsService erzeugeService(BuchungDAO buchungDAO) {
        KleidungDAO kleidungDAO = new KleidungDAO();
        return new BuchungsService(buchungDAO, new TaenzerDAO(), kleidungDAO,
                new VeranstaltungDAO(), new Kleidungsservice(kleidungDAO));
    }

    // ---------------------------------------------------------------- Normalfälle (Commit)

    @Test
    @DisplayName("Einzelbuchung: Buchung gespeichert, Gebühr 50.00, Kleidung nicht mehr verfügbar")
    void einzelbuchungWirdGespeichert() throws SQLException {
        int buchungenVorher = zaehleBuchungen();

        buchungsService.erstelleBuchung(neueBuchung(false, KLEID_EINZEL_FREI));

        assertEquals(buchungenVorher + 1, zaehleBuchungen(), "Genau eine neue Buchung erwartet");
        assertEquals(0, new BigDecimal("50.00").compareTo(holeGebuehr(VERANSTALTUNG_BUCHBAR, TAENZER_OHNE_BUCHUNG)),
                "Einzelbuchung kostet 50.00");
        assertFalse(istVerfuegbar(KLEID_EINZEL_FREI), "Gebuchte Kleidung muss als verliehen markiert sein");
    }

    @Test
    @DisplayName("Teambuchung mit Gruppenkostüm: Gebühr 0.00")
    void teambuchungIstGebuehrenfrei() throws SQLException {
        buchungsService.erstelleBuchung(neueBuchung(true, KLEID_GRUPPE_FREI));

        assertEquals(0, BigDecimal.ZERO.compareTo(holeGebuehr(VERANSTALTUNG_BUCHBAR, TAENZER_OHNE_BUCHUNG)),
                "Teams zahlen keine Gebühr");
        assertFalse(istVerfuegbar(KLEID_GRUPPE_FREI));
    }

    // ---------------------------------------------------------------- Rollback

    @Test
    @DisplayName("Rollback: Fehler beim 2. Schreibschritt lässt Kleidungsstatus und Buchungen unverändert")
    void fehlerBeimZweitenSchreibschrittMachtAllesRueckgaengig() throws SQLException {
        // Der 1. Schreibschritt (UPDATE Kleidung) gelingt, der 2. (INSERT Buchung) scheitert absichtlich.
        BuchungDAO fehlerhafteDAO = new BuchungDAO() {
            @Override
            public void insertBuchung(Connection connection, Buchung b) throws SQLException {
                throw new SQLException("Absichtlich ausgelöster Fehler beim Speichern der Buchung");
            }
        };
        BuchungsService service = erzeugeService(fehlerhafteDAO);

        assertTrue(istVerfuegbar(KLEID_EINZEL_FREI), "Ausgangslage: Kleidung ist verfügbar");
        int buchungenVorher = zaehleBuchungen();

        assertThrows(DatenbankException.class,
                () -> service.erstelleBuchung(neueBuchung(false, KLEID_EINZEL_FREI)));

        // Der Datenbestand wird geprüft, nicht nur die Exception
        assertTrue(istVerfuegbar(KLEID_EINZEL_FREI), "Rollback: Kleidungsstatus muss unverändert sein");
        assertEquals(buchungenVorher, zaehleBuchungen(), "Rollback: keine neue Buchung");
        assertNull(holeGebuehr(VERANSTALTUNG_BUCHBAR, TAENZER_OHNE_BUCHUNG));
    }

    // ---------------------------------------------------------------- Fachliche Ablehnungen

    @Test
    @DisplayName("Doppelbuchung desselben Tänzers für dieselbe Veranstaltung wird abgelehnt")
    void doppelbuchungWirdAbgelehnt() throws SQLException {
        // Tänzerin 3 ist laut Testdaten bereits für Veranstaltung 5 angemeldet; Kleid 2 (w) ist frei
        Buchung doppelt = new Buchung(VERANSTALTUNG_BUCHBAR, 3, 2);
        int buchungenVorher = zaehleBuchungen();

        assertThrows(BuchungBereitsVorhandenException.class, () -> buchungsService.erstelleBuchung(doppelt));

        assertEquals(buchungenVorher, zaehleBuchungen());
        assertTrue(istVerfuegbar(2), "Kleidung darf nicht verändert werden");
    }

    @Test
    @DisplayName("Bereits verliehenes Kleidungsstück wird abgelehnt, nichts wird gespeichert")
    void verlieheneKleidungWirdAbgelehnt() throws SQLException {
        // Kleid 5 (m, Einzel) ist laut Testdaten bereits verliehen
        int buchungenVorher = zaehleBuchungen();

        assertThrows(KleidungsStatusException.class,
                () -> buchungsService.erstelleBuchung(neueBuchung(false, 5)));

        assertEquals(buchungenVorher, zaehleBuchungen());
        assertFalse(istVerfuegbar(5), "Status bleibt 'verliehen'");
    }

    @Test
    @DisplayName("Geschlecht von Tänzer und Kleidung passen nicht zusammen: Ablehnung")
    void falschesGeschlechtWirdAbgelehnt() throws SQLException {
        // Tänzer 5 ist männlich, Kleid 2 ist weiblich
        int buchungenVorher = zaehleBuchungen();

        assertThrows(GueltigkeitException.class,
                () -> buchungsService.erstelleBuchung(neueBuchung(false, 2)));

        assertEquals(buchungenVorher, zaehleBuchungen());
        assertTrue(istVerfuegbar(2));
    }

    @Test
    @DisplayName("Veranstaltung weniger als 1 Woche entfernt: Ablehnung")
    void zuKurzfristigeVeranstaltungWirdAbgelehnt() throws SQLException {
        // Veranstaltung 3 findet laut Testdaten in 3 Tagen statt
        Buchung zuSpaet = new Buchung(3, TAENZER_OHNE_BUCHUNG, KLEID_EINZEL_FREI);
        int buchungenVorher = zaehleBuchungen();

        assertThrows(GueltigkeitException.class, () -> buchungsService.erstelleBuchung(zuSpaet));

        assertEquals(buchungenVorher, zaehleBuchungen());
        assertTrue(istVerfuegbar(KLEID_EINZEL_FREI));
    }

    // ---------------------------------------------------------------- Hilfsmethoden

    private Buchung neueBuchung(boolean teilDesTeams, int kleidID) {
        Buchung buchung = new Buchung(VERANSTALTUNG_BUCHBAR, TAENZER_OHNE_BUCHUNG, kleidID);
        buchung.setTeilDesTeams(teilDesTeams);
        return buchung;
    }

    private int zaehleBuchungen() throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Buchungen")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private boolean istVerfuegbar(int kleidID) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT Verfuegbarkeit FROM Kleidung WHERE Kleid_ID = ?")) {
            pstmt.setInt(1, kleidID);
            try (ResultSet rs = pstmt.executeQuery()) {
                assertTrue(rs.next(), "Kleidung " + kleidID + " muss in den Testdaten existieren");
                return rs.getBoolean(1);
            }
        }
    }

    /** Liefert die Gebühr der Buchung oder null, falls keine Buchung existiert. */
    private BigDecimal holeGebuehr(int vatID, int taenzerID) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT Gebuehr FROM Buchungen WHERE VAT_ID = ? AND Taenzer_ID = ?")) {
            pstmt.setInt(1, vatID);
            pstmt.setInt(2, taenzerID);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : null;
            }
        }
    }
}