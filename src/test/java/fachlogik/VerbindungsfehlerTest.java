package fachlogik;

import datenzugriff.BuchungDAO;
import datenzugriff.DatabaseManager;
import datenzugriff.KleidungDAO;
import datenzugriff.TaenzerDAO;
import datenzugriff.VeranstaltungDAO;

import exception.DatenbankException;

import modell.Buchung;

import testhilfe.UnitTestBasis;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests zur Fehlerbehandlung bei einem Ausfall beziehungsweise einer fehlgeschlagenen Verbindung zur Datenbank.
 * <p>
 * Die Verbindungs-URL wird über {@link DatabaseManager#setzeUrlFuerTest(String)} auf eine nicht vorhandene
 * Datenbank gesetzt (<code>IFEXISTS=TRUE</code> verhindert, dass H2 sie anlegt). Der Verbindungsaufbau scheitert
 * dadurch zuverlässig, ohne dass ein Server oder eine Netzwerkverbindung nötig ist.
 */
public class VerbindungsfehlerTest extends UnitTestBasis {

    private static final String NICHT_VORHANDENE_DB = "jdbc:h2:file:./target/nicht-vorhandene-db;IFEXISTS=TRUE";

    /**
     * Setzt vor jedem Test die nicht erreichbare Datenbank als Verbindungsziel.
     */
    @BeforeEach
    void verbindungUnterbrechen() {
        DatabaseManager.setzeUrlFuerTest(NICHT_VORHANDENE_DB);
    }

    /**
     * Stellt nach jedem Test die normale Verbindungslogik wieder her,
     * damit andere Tests nicht beeinflusst werden.
     */
    @AfterEach
    void verbindungWiederherstellen() {
        DatabaseManager.setzeUrlZurueck();
    }

    /**
     * Fehlerfall Verbindungsfehler beim Lesen.
     * <p>
     * <b>Ausgangslage:</b> Die Datenbank ist nicht erreichbar (Verbindungsaufbau scheitert).<br>
     * <b>Aktion:</b> Die Tänzerliste laden.<br>
     * <b>Erwartetes Ergebnis:</b> {@link DatenbankException} (technischer Fehler, keine fachliche Ablehnung)
     * mit verständlicher Meldung; die ursprüngliche SQLException bleibt als Ursache erhalten.
     */
    @Test
    @DisplayName("Verbindungsfehler beim Laden wird als DatenbankException mit verständlicher Meldung gemeldet")
    void verbindungsfehlerBeimLadenWirdGemeldet() {
        TaenzerService service = new TaenzerService(new TaenzerDAO());

        DatenbankException fehler = assertThrows(DatenbankException.class, service::taenzerListePruefen);

        assertTrue(fehler.getMessage().contains("Tänzerliste"), "Meldung muss sagen, was fehlgeschlagen ist");
        assertInstanceOf(SQLException.class, fehler.getCause(), "Ursache muss die SQLException bleiben");
    }

    /**
     * Fehlerfall Verbindungsfehler bei einem Schreibvorgang (Transaktion).
     * <p>
     * <b>Ausgangslage:</b> Die Datenbank ist nicht erreichbar.<br>
     * <b>Aktion:</b> Eine Buchung erstellen.<br>
     * <b>Erwartetes Ergebnis:</b> {@link DatenbankException} mit verständlicher Meldung;
     * es wird kein Programmabbruch ausgelöst.
     */
    @Test
    @DisplayName("Verbindungsfehler beim Erstellen einer Buchung wird als DatenbankException gemeldet")
    void verbindungsfehlerBeimBuchenWirdGemeldet() {
        KleidungDAO kleidungDAO = new KleidungDAO();
        BuchungsService service = new BuchungsService(new BuchungDAO(), new TaenzerDAO(), kleidungDAO,
                new VeranstaltungDAO(), new Kleidungsservice(kleidungDAO));

        DatenbankException fehler = assertThrows(DatenbankException.class,
                () -> service.erstelleBuchung(new Buchung(5, 5, 6)));

        assertTrue(fehler.getMessage().contains("Buchung"));
    }
}