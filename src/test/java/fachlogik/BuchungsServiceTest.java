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
 * <p>
 * Wichtige Testdaten (siehe testdata.sql):
 * <ul>
 *   <li>Tänzer 5 (männlich) hat noch keine Buchung; Tänzerin 3 ist bereits für Veranstaltung 5 angemeldet.</li>
 *   <li>Veranstaltungen 4 bis 6 sind buchbar, Veranstaltung 2 ist vergangen, Veranstaltung 3 findet in 3 Tagen statt.</li>
 *   <li>Kleid 6 (männlich, Einzelkostüm) und Kleid 11 (männlich, Gruppenkostüm) sind frei;
 *       Kleid 5 ist bereits verliehen; Kleid 2 ist weiblich und frei.</li>
 * </ul>
 */
public class BuchungsServiceTest extends DatenBankTestBasis {

    private static final int TAENZER_OHNE_BUCHUNG = 5;
    private static final int VERANSTALTUNG_BUCHBAR = 5;
    private static final int KLEID_EINZEL_FREI = 6;
    private static final int KLEID_GRUPPE_FREI = 11;

    private BuchungsService buchungsService;

    /**
     * Erzeugt vor jedem Test einen BuchungsService mit den echten DAO-Klassen.
     * Läuft nach dem Zurücksetzen der Datenbank in {@link DatenBankTestBasis}.
     */
    @BeforeEach
    void serviceAufbauen() {
        buchungsService = erzeugeService(new BuchungDAO());
    }

    /**
     * Baut einen BuchungsService mit der übergebenen BuchungDAO auf.
     * Dadurch kann ein Test gezielt eine fehlerhafte DAO einsetzen (z. B. für den Rollback-Test).
     *
     * @param buchungDAO Die zu verwendende Buchung-DAO.
     * @return Der vollständig verdrahtete BuchungsService.
     */
    private BuchungsService erzeugeService(BuchungDAO buchungDAO) {
        KleidungDAO kleidungDAO = new KleidungDAO();
        return new BuchungsService(buchungDAO, new TaenzerDAO(), kleidungDAO,
                new VeranstaltungDAO(), new Kleidungsservice(kleidungDAO));
    }

    // ---------------------------------------------------------------- Normalfälle (Commit)

    /**
     * Anwendungsfall Buchung erstellen, Normalfall (Commit).
     * <p>
     * <b>Ausgangslage:</b> Tänzer 5 hat keine Buchung, Veranstaltung 5 ist buchbar, Kleid 6 ist ein freies Einzelkostüm.<br>
     * <b>Aktion:</b> Einzelbuchung (kein Team) für Tänzer 5, Veranstaltung 5 und Kleid 6 erstellen.<br>
     * <b>Erwartetes Ergebnis:</b> Es gibt genau eine Buchung mehr, die Gebühr beträgt 50.00
     * und Kleid 6 ist nicht mehr verfügbar (beide Schreibschritte wurden übernommen).
     */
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

    /**
     * Anwendungsfall Buchung erstellen, Normalfall für Teams (Gebührenregel).
     * <p>
     * <b>Ausgangslage:</b> Tänzer 5 hat keine Buchung, Kleid 11 ist ein freies Gruppenkostüm.<br>
     * <b>Aktion:</b> Teambuchung (Teil des Teams) für Tänzer 5, Veranstaltung 5 und Kleid 11 erstellen.<br>
     * <b>Erwartetes Ergebnis:</b> Die Gebühr beträgt 0.00 und Kleid 11 ist nicht mehr verfügbar.
     */
    @Test
    @DisplayName("Teambuchung mit Gruppenkostüm: Gebühr 0.00")
    void teambuchungIstGebuehrenfrei() throws SQLException {
        buchungsService.erstelleBuchung(neueBuchung(true, KLEID_GRUPPE_FREI));

        assertEquals(0, BigDecimal.ZERO.compareTo(holeGebuehr(VERANSTALTUNG_BUCHBAR, TAENZER_OHNE_BUCHUNG)),
                "Teams zahlen keine Gebühr");
        assertFalse(istVerfuegbar(KLEID_GRUPPE_FREI));
    }

    // ---------------------------------------------------------------- Rollback

    /**
     * Transaktion, Fehlerfall mit nachgewiesenem Rollback.
     * <p>
     * <b>Ausgangslage:</b> Kleid 6 ist verfügbar; die eingesetzte BuchungDAO wirft beim Einfügen absichtlich eine
     * SQLException. Der erste Schreibschritt (Kleidungsstatus ändern) gelingt also, der zweite (Buchung einfügen) scheitert.<br>
     * <b>Aktion:</b> Eine gültige Einzelbuchung erstellen.<br>
     * <b>Erwartetes Ergebnis:</b> Es wird eine {@link DatenbankException} geworfen. Der Datenbestand ist unverändert:
     * Kleid 6 ist weiterhin verfügbar, die Anzahl der Buchungen ist gleich und für Tänzer 5 existiert keine Buchung.
     */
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

    /**
     * Fehlerfall: Doppelbuchung.
     * <p>
     * <b>Ausgangslage:</b> Tänzerin 3 ist laut Testdaten bereits für Veranstaltung 5 angemeldet; Kleid 2 ist frei.<br>
     * <b>Aktion:</b> Tänzerin 3 erneut für Veranstaltung 5 buchen.<br>
     * <b>Erwartetes Ergebnis:</b> Ablehnung mit {@link BuchungBereitsVorhandenException};
     * die Anzahl der Buchungen bleibt gleich und Kleid 2 bleibt verfügbar.
     */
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

    /**
     * Fehlerfall: Kleidungsstück ist bereits verliehen.
     * <p>
     * <b>Ausgangslage:</b> Kleid 5 (männlich, Einzelkostüm) ist laut Testdaten bereits verliehen.<br>
     * <b>Aktion:</b> Tänzer 5 bucht als Einzeltänzer Kleid 5.<br>
     * <b>Erwartetes Ergebnis:</b> Ablehnung mit {@link KleidungsStatusException};
     * es entsteht keine Buchung und Kleid 5 bleibt als verliehen markiert.
     */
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

    /**
     * Fehlerfall: Geschlecht von Tänzer und Kleidungsstück passen nicht zusammen.
     * <p>
     * <b>Ausgangslage:</b> Tänzer 5 ist männlich, Kleid 2 ist weiblich und frei.<br>
     * <b>Aktion:</b> Tänzer 5 bucht Kleid 2.<br>
     * <b>Erwartetes Ergebnis:</b> Ablehnung mit {@link GueltigkeitException};
     * keine neue Buchung, Kleid 2 bleibt verfügbar.
     */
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

    /**
     * Grenzfall: Veranstaltung liegt weniger als eine Woche in der Zukunft.
     * <p>
     * <b>Ausgangslage:</b> Veranstaltung 3 findet laut Testdaten in 3 Tagen statt.<br>
     * <b>Aktion:</b> Tänzer 5 bucht Kleid 6 für Veranstaltung 3.<br>
     * <b>Erwartetes Ergebnis:</b> Ablehnung mit {@link GueltigkeitException};
     * keine neue Buchung, Kleid 6 bleibt verfügbar.
     */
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

    /**
     * Erstellt ein Buchung-Objekt für Tänzer 5 und die buchbare Veranstaltung 5.
     *
     * @param teilDesTeams true für eine Teambuchung, false für eine Einzelbuchung.
     * @param kleidID Die ID des zu buchenden Kleidungsstücks.
     * @return Die (noch nicht gespeicherte) Buchung.
     */
    private Buchung neueBuchung(boolean teilDesTeams, int kleidID) {
        Buchung buchung = new Buchung(VERANSTALTUNG_BUCHBAR, TAENZER_OHNE_BUCHUNG, kleidID);
        buchung.setTeilDesTeams(teilDesTeams);
        return buchung;
    }

    /**
     * Zählt die Zeilen der Tabelle Buchungen über eine eigene, neue Verbindung.
     * Dadurch wird der tatsächlich festgeschriebene Datenbestand geprüft (nicht eine offene Transaktion).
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

    /**
     * Liest den Verfügbarkeitsstatus eines Kleidungsstücks direkt aus der Datenbank.
     *
     * @param kleidID Die ID des Kleidungsstücks. Es muss in den Testdaten existieren.
     * @return true, wenn das Kleidungsstück verfügbar ist.
     */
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

    /**
     * Liest die Gebühr einer Buchung direkt aus der Datenbank.
     *
     * @param vatID Die ID der Veranstaltung.
     * @param taenzerID Die ID des Tänzers.
     * @return Die Gebühr der Buchung oder null, falls keine Buchung existiert.
     */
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