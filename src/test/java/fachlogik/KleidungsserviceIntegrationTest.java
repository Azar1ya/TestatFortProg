package fachlogik;

import datenzugriff.DatabaseManager;
import datenzugriff.KleidungDAO;

import exception.GueltigkeitException;
import exception.KleidungsStatusException;

import modell.Kleidung;

import testhilfe.DatenBankTestBasis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integrationstests für den Anwendungsfall "Kleidung verwalten" (Anlegen, parametrisierte Suche,
 * Verfügbarkeit ändern) mit einer tatsächlichen (In-Memory-)Datenbank. Der Ausgangszustand wird vor
 * jedem Test durch {@link DatenBankTestBasis} aus schema.sql und testdata.sql neu hergestellt.
 * <p>
 * Wichtige Testdaten (siehe testdata.sql): Es gibt 12 Kleidungsstücke.
 * Kleid 1 ist verliehen, Kleid 6 (männlich, S, Standard, Einzelkostüm) ist frei,
 * für männlich, Größe XS gibt es kein Kleidungsstück.
 */
public class KleidungsserviceIntegrationTest extends DatenBankTestBasis {

    private static final int KLEID_VERLIEHEN = 1;
    private static final int KLEID_FREI = 6;
    private static final int UNBEKANNTE_KLEID_ID = 99;

    private Kleidungsservice service;

    /**
     * Erzeugt vor jedem Test einen Kleidungsservice mit der echten DAO.
     * Läuft nach dem Zurücksetzen der Datenbank in {@link DatenBankTestBasis}.
     */
    @BeforeEach
    void serviceAufbauen() {
        service = new Kleidungsservice(new KleidungDAO());
    }

    // ---------------------------------------------------------------- Anlegen

    /**
     * Anwendungsfall Kleidung verwalten, Normalfall (Anlegen mit Vereinheitlichung der Eingaben).
     * <p>
     * <b>Ausgangslage:</b> Es gibt 12 Kleidungsstücke, "Testkleid" ist nicht vorhanden.<br>
     * <b>Aktion:</b> Kleidungsstück mit Größe " m ", Geschlecht "Weiblich" und Kleidungsart "Standard" registrieren.<br>
     * <b>Erwartetes Ergebnis:</b> Es gibt ein Kleidungsstück mehr; gespeichert sind Größe "M", Geschlecht "w",
     * Kleidungsart "Std", als Gruppenkostüm markiert und verfügbar.
     */
    @Test
    @DisplayName("Kleidung anlegen: Datensatz vorhanden, Eingaben vereinheitlicht, verfügbar")
    void kleidungWirdAngelegtUndVereinheitlicht() throws SQLException {
        int vorher = zaehleKleidung();

        service.registriereKleidung(new Kleidung("Testkleid", " m ", "Weiblich", "Standard", true));

        assertEquals(vorher + 1, zaehleKleidung(), "Genau ein neues Kleidungsstück erwartet");
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT Groesse, Geschlecht, Kleidungsart, Gruppenkostuem, Verfuegbarkeit " +
                             "FROM Kleidung WHERE Beschreibung = ?")) {
            pstmt.setString(1, "Testkleid");
            try (ResultSet rs = pstmt.executeQuery()) {
                assertTrue(rs.next(), "Das neue Kleidungsstück muss gespeichert sein");
                assertEquals("M", rs.getString("Groesse"));
                assertEquals("w", rs.getString("Geschlecht"));
                assertEquals("Std", rs.getString("Kleidungsart"));
                assertTrue(rs.getBoolean("Gruppenkostuem"));
                assertTrue(rs.getBoolean("Verfuegbarkeit"), "Neue Kleidung ist standardmäßig verfügbar");
            }
        }
    }

    // ---------------------------------------------------------------- Parametrisierte Suche

    /**
     * Parametrisierte Suche, Normalfall.
     * <p>
     * <b>Ausgangslage:</b> Nur Kleid 6 ist männlich, Größe S, Standard, Einzelkostüm und verfügbar.<br>
     * <b>Aktion:</b> Nach verfügbarer Kleidung mit Geschlecht "m", Größe "S", Art "Std" und ohne Gruppenkostüm suchen.<br>
     * <b>Erwartetes Ergebnis:</b> Genau ein Treffer mit der Kleid-ID 6.
     */
    @Test
    @DisplayName("Suche liefert genau das passende, verfügbare Kleidungsstück")
    void sucheLiefertPassendesKleidungsstueck() {
        Kleidung filter = new Kleidung();
        filter.setGeschlecht("m");
        filter.setGroesse("S");
        filter.setKleidungsart("Std");
        filter.setGruppenKostuem(false);

        List<Kleidung> treffer = service.sucheKleidungFuerBuchung(filter);

        assertEquals(1, treffer.size());
        assertEquals(KLEID_FREI, treffer.getFirst().getKleidID());
    }

    /**
     * Parametrisierte Suche, Fehlerfall (kein Treffer).
     * <p>
     * <b>Ausgangslage:</b> Es gibt kein männliches Kleidungsstück in Größe XS.<br>
     * <b>Aktion:</b> Nach männlicher Kleidung in Größe "XS", Art "Lat", ohne Gruppenkostüm suchen.<br>
     * <b>Erwartetes Ergebnis:</b> {@link GueltigkeitException} (keine Kleidung gefunden).
     */
    @Test
    @DisplayName("Suche ohne Treffer wird fachlich gemeldet")
    void sucheOhneTrefferWirdGemeldet() {
        Kleidung filter = new Kleidung();
        filter.setGeschlecht("m");
        filter.setGroesse("XS");
        filter.setKleidungsart("Lat");
        filter.setGruppenKostuem(false);

        assertThrows(GueltigkeitException.class, () -> service.sucheKleidungFuerBuchung(filter));
    }

    /**
     * Sicherheitsfall: Benutzereingaben werden als SQL-Parameter gebunden (keine SQL-Injection).
     * <p>
     * <b>Ausgangslage:</b> Die Tabelle Kleidung enthält 12 Datensätze.<br>
     * <b>Aktion:</b> Die DAO-Suche mit Größe <code>S'; DROP TABLE Kleidung; --</code> und danach mit
     * <code>' OR '1'='1</code> aufrufen.<br>
     * <b>Erwartetes Ergebnis:</b> Beide Suchen liefern keine Treffer (die Eingabe wird als Text behandelt,
     * nicht als SQL); die Tabelle existiert weiterhin mit 12 Datensätzen.
     */
    @Test
    @DisplayName("SQL-Injection in der Suche bleibt wirkungslos (Parameterbindung)")
    void sqlInjectionInDerSucheBleibtWirkungslos() throws SQLException {
        KleidungDAO dao = new KleidungDAO();

        try (Connection conn = DatabaseManager.getConnection()) {
            assertTrue(dao.ladeParametrisierteKleidung(conn, filterMitGroesse("S'; DROP TABLE Kleidung; --")).isEmpty());
            assertTrue(dao.ladeParametrisierteKleidung(conn, filterMitGroesse("' OR '1'='1")).isEmpty());
        }

        assertEquals(12, zaehleKleidung(), "Die Tabelle muss unverändert vorhanden sein");
    }

    // ---------------------------------------------------------------- Verfügbarkeit ändern

    /**
     * Anwendungsfall Verfügbarkeit ändern, Normalfall.
     * <p>
     * <b>Ausgangslage:</b> Kleid 1 ist laut Testdaten verliehen (nicht verfügbar).<br>
     * <b>Aktion:</b> Verfügbarkeit von Kleid 1 auf "verfügbar" setzen.<br>
     * <b>Erwartetes Ergebnis:</b> Kleid 1 ist in der Datenbank als verfügbar gespeichert.
     */
    @Test
    @DisplayName("Verfügbarkeit ändern: Status wird in der Datenbank übernommen")
    void verfuegbarkeitWirdGeaendert() throws SQLException {
        assertFalse(istVerfuegbar(KLEID_VERLIEHEN), "Ausgangslage: Kleid 1 ist verliehen");

        service.kleidungUpdateVerfuegbarkeit(new Kleidung(KLEID_VERLIEHEN, true));

        assertTrue(istVerfuegbar(KLEID_VERLIEHEN));
    }

    /**
     * Anwendungsfall Verfügbarkeit ändern, Fehlerfall (Status ist bereits gesetzt).
     * <p>
     * <b>Ausgangslage:</b> Kleid 1 ist bereits als verliehen markiert.<br>
     * <b>Aktion:</b> Verfügbarkeit von Kleid 1 erneut auf "nicht verfügbar" setzen.<br>
     * <b>Erwartetes Ergebnis:</b> Ablehnung mit {@link KleidungsStatusException}; der Status bleibt "nicht verfügbar".
     */
    @Test
    @DisplayName("Gleicher Verfügbarkeitsstatus wird abgelehnt")
    void gleicherStatusWirdAbgelehnt() throws SQLException {
        assertThrows(KleidungsStatusException.class,
                () -> service.kleidungUpdateVerfuegbarkeit(new Kleidung(KLEID_VERLIEHEN, false)));

        assertFalse(istVerfuegbar(KLEID_VERLIEHEN));
    }

    /**
     * Fehlerfall: Das Kleidungsstück existiert nicht (fehlender Datensatz).
     * <p>
     * <b>Ausgangslage:</b> Kleidung mit der ID 99 existiert nicht.<br>
     * <b>Aktion:</b> Verfügbarkeit von Kleid 99 ändern.<br>
     * <b>Erwartetes Ergebnis:</b> {@link GueltigkeitException}; die Anzahl der Kleidungsstücke bleibt unverändert.
     */
    @Test
    @DisplayName("Unbekannte Kleid-ID bei der Statusänderung wird abgelehnt")
    void unbekannteKleidIdWirdAbgelehnt() throws SQLException {
        int vorher = zaehleKleidung();

        assertThrows(GueltigkeitException.class,
                () -> service.kleidungUpdateVerfuegbarkeit(new Kleidung(UNBEKANNTE_KLEID_ID, true)));

        assertEquals(vorher, zaehleKleidung());
    }

    // ---------------------------------------------------------------- Hilfsmethoden

    /**
     * Erstellt einen Suchfilter für verfügbare männliche Standard-Einzelkostüme mit der angegebenen Größe.
     *
     * @param groesse Der (auch ungewöhnliche) Größenwert für die Suche.
     * @return Das Filterobjekt für die DAO-Suche.
     */
    private Kleidung filterMitGroesse(String groesse) {
        Kleidung filter = new Kleidung();
        filter.setVerfuegbarkeit(true);
        filter.setGroesse(groesse);
        filter.setGeschlecht("m");
        filter.setKleidungsart("Std");
        filter.setGruppenKostuem(false);
        return filter;
    }

    /**
     * Zählt die Kleidungsstücke über eine eigene, neue Verbindung (festgeschriebener Datenbestand).
     *
     * @return Die Anzahl der Kleidungsstücke in der Datenbank.
     */
    private int zaehleKleidung() throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Kleidung")) {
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
}
