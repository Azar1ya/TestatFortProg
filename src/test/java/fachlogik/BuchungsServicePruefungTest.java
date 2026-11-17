package fachlogik;

import datenzugriff.BuchungDAO;
import datenzugriff.DatabaseManager;
import datenzugriff.KleidungDAO;
import datenzugriff.TaenzerDAO;
import datenzugriff.VeranstaltungDAO;

import exception.GueltigkeitException;

import testhilfe.DatenBankTestBasis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integrationstests für die frühen Eingabeprüfungen des Buchungsablaufs
 * ({@link BuchungsService#pruefeBuchbareVeranstaltung(int)} und {@link BuchungsService#pruefeTaenzerExistiert(int)}),
 * mit denen das Menü ungültige IDs sofort nach der Eingabe abfängt.
 * <p>
 * Wichtige Testdaten (siehe testdata.sql): Veranstaltung 5 ist buchbar, Veranstaltung 3 findet in 3 Tagen statt,
 * Veranstaltung 99 und Tänzer 99 existieren nicht, Tänzer 5 existiert.
 */
public class BuchungsServicePruefungTest extends DatenBankTestBasis {

    private BuchungsService service;

    /**
     * Erzeugt vor jedem Test einen BuchungsService mit den echten DAO-Klassen.
     * Läuft nach dem Zurücksetzen der Datenbank in {@link DatenBankTestBasis}.
     */
    @BeforeEach
    void serviceAufbauen() {
        KleidungDAO kleidungDAO = new KleidungDAO();
        service = new BuchungsService(new BuchungDAO(), new TaenzerDAO(), kleidungDAO,
                new VeranstaltungDAO(), new Kleidungsservice(kleidungDAO));
    }

    /**
     * Normalfall: Veranstaltung existiert und ist buchbar.
     * <p>
     * <b>Ausgangslage:</b> Veranstaltung 5 liegt in 4 Monaten.<br>
     * <b>Aktion:</b> Veranstaltung 5 prüfen.<br>
     * <b>Erwartetes Ergebnis:</b> Keine Ausnahme, die Eingabe ist gültig.
     */
    @Test
    @DisplayName("Buchbare Veranstaltung wird akzeptiert")
    void buchbareVeranstaltungWirdAkzeptiert() {
        assertDoesNotThrow(() -> service.pruefeBuchbareVeranstaltung(5));
    }

    /**
     * Grenzfall: Die Veranstaltung liegt genau eine Woche in der Zukunft (frühester erlaubter Zeitpunkt).
     * <p>
     * <b>Ausgangslage:</b> Eine neu angelegte Veranstaltung findet genau in 7 Tagen statt.<br>
     * <b>Aktion:</b> Diese Veranstaltung prüfen.<br>
     * <b>Erwartetes Ergebnis:</b> Keine Ausnahme, genau eine Woche reicht aus.
     */
    @Test
    @DisplayName("Grenzfall: Veranstaltung in genau 7 Tagen ist noch buchbar")
    void veranstaltungInGenauEinerWocheIstBuchbar() throws SQLException {
        int vatID;
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("INSERT INTO Veranstaltungen (VAT_Name, Datum) " +
                    "VALUES ('Grenzfall', DATEADD('DAY', 7, CURRENT_DATE))");
            try (ResultSet rs = stmt.executeQuery("SELECT MAX(VAT_ID) FROM Veranstaltungen")) {
                rs.next();
                vatID = rs.getInt(1);
            }
        }

        assertDoesNotThrow(() -> service.pruefeBuchbareVeranstaltung(vatID));
    }

    /**
     * Fehlerfall: Die Veranstaltung existiert nicht (fehlender Datensatz).
     * <p>
     * <b>Ausgangslage:</b> Eine Veranstaltung mit der ID 99 existiert nicht.<br>
     * <b>Aktion:</b> Veranstaltung 99 prüfen.<br>
     * <b>Erwartetes Ergebnis:</b> {@link GueltigkeitException} mit verständlicher Meldung.
     */
    @Test
    @DisplayName("Unbekannte Veranstaltung wird abgelehnt")
    void unbekannteVeranstaltungWirdAbgelehnt() {
        GueltigkeitException fehler = assertThrows(GueltigkeitException.class,
                () -> service.pruefeBuchbareVeranstaltung(99));

        assertTrue(fehler.getMessage().contains("Veranstaltung"));
    }

    /**
     * Fehlerfall: Die Veranstaltung liegt weniger als eine Woche in der Zukunft.
     * <p>
     * <b>Ausgangslage:</b> Veranstaltung 3 findet laut Testdaten in 3 Tagen statt.<br>
     * <b>Aktion:</b> Veranstaltung 3 prüfen.<br>
     * <b>Erwartetes Ergebnis:</b> {@link GueltigkeitException}, deren Meldung die Frist von einer Woche nennt.
     */
    @Test
    @DisplayName("Zu kurzfristige Veranstaltung wird abgelehnt")
    void zuKurzfristigeVeranstaltungWirdAbgelehnt() {
        GueltigkeitException fehler = assertThrows(GueltigkeitException.class,
                () -> service.pruefeBuchbareVeranstaltung(3));

        assertTrue(fehler.getMessage().contains("eine Woche"));
    }

    /**
     * Normalfall: Der Tänzer existiert.
     * <p>
     * <b>Ausgangslage:</b> Tänzer 5 existiert.<br>
     * <b>Aktion:</b> Tänzer 5 prüfen.<br>
     * <b>Erwartetes Ergebnis:</b> Keine Ausnahme.
     */
    @Test
    @DisplayName("Vorhandener Tänzer wird akzeptiert")
    void vorhandenerTaenzerWirdAkzeptiert() {
        assertDoesNotThrow(() -> service.pruefeTaenzerExistiert(5));
    }

    /**
     * Fehlerfall: Der Tänzer existiert nicht (fehlender Datensatz).
     * <p>
     * <b>Ausgangslage:</b> Ein Tänzer mit der ID 99 existiert nicht.<br>
     * <b>Aktion:</b> Tänzer 99 prüfen.<br>
     * <b>Erwartetes Ergebnis:</b> {@link GueltigkeitException} mit verständlicher Meldung.
     */
    @Test
    @DisplayName("Unbekannter Tänzer wird abgelehnt")
    void unbekannterTaenzerWirdAbgelehnt() {
        GueltigkeitException fehler = assertThrows(GueltigkeitException.class,
                () -> service.pruefeTaenzerExistiert(99));

        assertTrue(fehler.getMessage().contains("Tänzer"));
    }
}