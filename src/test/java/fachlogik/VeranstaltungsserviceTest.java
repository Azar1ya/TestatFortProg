package fachlogik;

import datenzugriff.VeranstaltungDAO;

import exception.GueltigkeitException;

import modell.Veranstaltung;

import testhilfe.UnitTestBasis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit-Tests für die Validierungsregeln in {@link Veranstaltungsservice}.
 * Die Datumsangaben sind relativ zu heute, damit die Tests dauerhaft gültig bleiben.
 * Anwendungsfall: Veranstaltung verwalten.
 */
public class VeranstaltungsserviceTest extends UnitTestBasis {

    private Veranstaltungsservice service;

    /**
     * Erzeugt vor jedem Test einen Veranstaltungsservice mit der echten DAO.
     * Die DAO wird bei diesen Tests nicht erreicht, weil die Validierung vorher abbricht.
     */
    @BeforeEach
    void serviceAufbauen() {
        service = new Veranstaltungsservice(new VeranstaltungDAO());
    }

    /**
     * Grenzfall: Das Datum liegt knapp unter der Mindestfrist von einer Woche.
     * <p>
     * <b>Ausgangslage:</b> Eine Veranstaltung mit gültigem Titel, deren Datum 6 Tage in der Zukunft liegt.<br>
     * <b>Aktion:</b> Veranstaltung registrieren.<br>
     * <b>Erwartetes Ergebnis:</b> {@link GueltigkeitException}, deren Meldung die Frist von 1 Woche nennt.
     */
    @Test
    @DisplayName("Grenzfall: Datum nur 6 Tage in der Zukunft wird abgelehnt (mindestens 1 Woche)")
    void datumUnterEinerWocheWirdAbgelehnt() {
        Veranstaltung veranstaltung = new Veranstaltung("Sommerfest", LocalDate.now().plusDays(6));

        GueltigkeitException fehler = assertThrows(GueltigkeitException.class,
                () -> service.registriereVeranstaltung(veranstaltung));

        assertTrue(fehler.getMessage().contains("1 Woche"));
    }

    /**
     * Grenzfall: Das Datum liegt knapp hinter der Höchstfrist von zwei Jahren.
     * <p>
     * <b>Ausgangslage:</b> Eine Veranstaltung mit gültigem Titel, deren Datum 2 Jahre und 1 Tag in der Zukunft liegt.<br>
     * <b>Aktion:</b> Veranstaltung registrieren.<br>
     * <b>Erwartetes Ergebnis:</b> {@link GueltigkeitException}, deren Meldung die Frist von 2 Jahren nennt.
     */
    @Test
    @DisplayName("Grenzfall: Datum 2 Jahre und 1 Tag in der Zukunft wird abgelehnt")
    void datumJenseitsZweiJahrenWirdAbgelehnt() {
        Veranstaltung veranstaltung = new Veranstaltung("Sommerfest",
                LocalDate.now().plusYears(2).plusDays(1));

        GueltigkeitException fehler = assertThrows(GueltigkeitException.class,
                () -> service.registriereVeranstaltung(veranstaltung));

        assertTrue(fehler.getMessage().contains("2 Jahren"));
    }

    /**
     * Fehlerfall: Der Titel ist länger als die erlaubten 50 Zeichen.
     * <p>
     * <b>Ausgangslage:</b> Eine Veranstaltung mit einem Titel aus 51 Zeichen und einem gültigen Datum (in 2 Monaten).<br>
     * <b>Aktion:</b> Veranstaltung registrieren.<br>
     * <b>Erwartetes Ergebnis:</b> {@link GueltigkeitException}, deren Meldung die Grenze von 50 Zeichen nennt.
     */
    @Test
    @DisplayName("Titel mit mehr als 50 Zeichen wird abgelehnt")
    void zuLangerTitelWirdAbgelehnt() {
        Veranstaltung veranstaltung = new Veranstaltung("A".repeat(51), LocalDate.now().plusMonths(2));

        GueltigkeitException fehler = assertThrows(GueltigkeitException.class,
                () -> service.registriereVeranstaltung(veranstaltung));

        assertTrue(fehler.getMessage().contains("50 Zeichen"));
    }
}