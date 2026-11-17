package fachlogik;

import datenzugriff.TaenzerDAO;

import exception.DatenbankException;
import exception.GueltigkeitException;

import modell.Taenzer;

import testhilfe.UnitTestBasis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit-Tests für die Validierungsregeln in {@link TaenzerService}.
 * Die Regeln greifen vor dem Datenbankzugriff, es werden keine Daten benötigt.
 * Anwendungsfall: Tänzer verwalten.
 */
public class TaenzerServiceTest extends UnitTestBasis {

    // Gültige Beispiel-IBAN (Prüfsumme korrekt) und eine Variante mit falscher Prüfsumme
    private static final String GUELTIGE_IBAN = "DE89370400440532013000";
    private static final String FALSCHE_PRUEFSUMME = "DE89370400440532013001";

    private TaenzerService service;

    /**
     * Erzeugt vor jedem Test einen TaenzerService mit der echten DAO.
     * Die DAO wird bei diesen Tests nicht erreicht, weil die Validierung vorher abbricht.
     */
    @BeforeEach
    void serviceAufbauen() {
        service = new TaenzerService(new TaenzerDAO());
    }

    /**
     * Fehlerfall: Pflichtfeld Vorname ist leer.
     * <p>
     * <b>Ausgangslage:</b> Ein Tänzer-Objekt, dessen Vorname nur aus Leerzeichen besteht.<br>
     * <b>Aktion:</b> Tänzer registrieren.<br>
     * <b>Erwartetes Ergebnis:</b> {@link GueltigkeitException}, deren Meldung das Feld "Vorname" nennt;
     * es erfolgt kein Datenbankzugriff.
     */
    @Test
    @DisplayName("Leerer Vorname wird fachlich abgelehnt")
    void leererVornameWirdAbgelehnt() {
        Taenzer taenzer = new Taenzer("   ", "Beispiel", "w", GUELTIGE_IBAN);

        GueltigkeitException fehler = assertThrows(GueltigkeitException.class,
                () -> service.registriereTaenzer(taenzer));

        assertTrue(fehler.getMessage().contains("Vorname"), "Meldung muss das Feld nennen");
    }

    /**
     * Fehlerfall: Geschlecht hat keinen erlaubten Wert (erlaubt: w oder m).
     * <p>
     * <b>Ausgangslage:</b> Ein Tänzer-Objekt mit Geschlecht "x".<br>
     * <b>Aktion:</b> Tänzer registrieren.<br>
     * <b>Erwartetes Ergebnis:</b> {@link GueltigkeitException}, deren Meldung das Feld "Geschlecht" nennt.
     */
    @Test
    @DisplayName("Ungültiges Geschlecht wird fachlich abgelehnt")
    void ungueltigesGeschlechtWirdAbgelehnt() {
        Taenzer taenzer = new Taenzer("Anna", "Beispiel", "x", GUELTIGE_IBAN);

        GueltigkeitException fehler = assertThrows(GueltigkeitException.class,
                () -> service.registriereTaenzer(taenzer));

        assertTrue(fehler.getMessage().contains("Geschlecht"));
    }

    /**
     * Fehlerfall: Es werden nur deutsche Kontoverbindungen akzeptiert.
     * <p>
     * <b>Ausgangslage:</b> Ein Tänzer-Objekt mit einer österreichischen IBAN (beginnt mit AT).<br>
     * <b>Aktion:</b> Tänzer registrieren.<br>
     * <b>Erwartetes Ergebnis:</b> {@link GueltigkeitException}, deren Meldung auf die erforderliche Länderkennung DE hinweist.
     */
    @Test
    @DisplayName("Nicht-deutsche IBAN wird abgelehnt")
    void auslaendischeIbanWirdAbgelehnt() {
        Taenzer taenzer = new Taenzer("Anna", "Beispiel", "w", "AT611904300234573201");

        GueltigkeitException fehler = assertThrows(GueltigkeitException.class,
                () -> service.registriereTaenzer(taenzer));

        assertTrue(fehler.getMessage().contains("DE"));
    }

    /**
     * Grenzfall: IBAN beginnt mit DE, hat aber eine falsche Prüfsumme.
     * <p>
     * <b>Ausgangslage:</b> Ein Tänzer-Objekt mit einer deutschen IBAN, deren letzte Ziffer verändert wurde.<br>
     * <b>Aktion:</b> Tänzer registrieren.<br>
     * <b>Erwartetes Ergebnis:</b> {@link GueltigkeitException}, deren Meldung die IBAN als ungültig bezeichnet.
     */
    @Test
    @DisplayName("Deutsche IBAN mit falscher Prüfsumme wird abgelehnt")
    void ibanMitFalscherPruefsummeWirdAbgelehnt() {
        Taenzer taenzer = new Taenzer("Anna", "Beispiel", "w", FALSCHE_PRUEFSUMME);

        GueltigkeitException fehler = assertThrows(GueltigkeitException.class,
                () -> service.registriereTaenzer(taenzer));

        assertTrue(fehler.getMessage().contains("IBAN"));
    }

    /**
     * Unterscheidung von fachlicher Ablehnung und technischem Fehler.
     * <p>
     * <b>Ausgangslage:</b> Alle Eingaben sind gültig, aber die eingesetzte TaenzerDAO wirft beim Einfügen
     * eine SQLException (simulierter Datenbankfehler).<br>
     * <b>Aktion:</b> Tänzer registrieren.<br>
     * <b>Erwartetes Ergebnis:</b> {@link DatenbankException} (technischer Fehler, keine fachliche Ablehnung);
     * die ursprüngliche SQLException bleibt als Ursache erhalten.
     */
    @Test
    @DisplayName("Technischer Fehler im DAO wird als DatenbankException gemeldet, nicht als fachliche Ablehnung")
    void technischerFehlerWirdAlsDatenbankExceptionGemeldet() {
        // Alle Eingaben sind gültig, erst das Speichern scheitert technisch
        TaenzerDAO fehlerhafteDAO = new TaenzerDAO() {
            @Override
            public void insertTaenzer(Connection connection, Taenzer t) throws SQLException {
                throw new SQLException("Simulierter Datenbankfehler");
            }
        };
        TaenzerService serviceMitFehler = new TaenzerService(fehlerhafteDAO);
        Taenzer taenzer = new Taenzer("Anna", "Beispiel", "w", GUELTIGE_IBAN);

        DatenbankException fehler = assertThrows(DatenbankException.class,
                () -> serviceMitFehler.registriereTaenzer(taenzer));

        assertInstanceOf(SQLException.class, fehler.getCause(), "Ursache muss die SQLException bleiben");
    }
}