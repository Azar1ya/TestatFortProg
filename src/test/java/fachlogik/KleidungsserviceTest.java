package fachlogik;

import datenzugriff.KleidungDAO;

import exception.GueltigkeitException;

import modell.Kleidung;

import testhilfe.UnitTestBasis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit-Tests für die Validierungsregeln in {@link Kleidungsservice}.
 * Die Regeln greifen vor dem Datenbankzugriff, es werden keine Daten benötigt.
 * Anwendungsfall: Kleidung verwalten.
 */
public class KleidungsserviceTest extends UnitTestBasis {

    private Kleidungsservice service;

    /**
     * Erzeugt vor jedem Test einen Kleidungsservice mit der echten DAO.
     * Die DAO wird bei diesen Tests nicht erreicht, weil die Validierung vorher abbricht.
     */
    @BeforeEach
    void serviceAufbauen() {
        service = new Kleidungsservice(new KleidungDAO());
    }

    /**
     * Fehlerfall: Pflichtfeld Beschreibung ist leer.
     * <p>
     * <b>Ausgangslage:</b> Ein Kleidung-Objekt, dessen Beschreibung nur aus Leerzeichen besteht.<br>
     * <b>Aktion:</b> Kleidungsstück registrieren.<br>
     * <b>Erwartetes Ergebnis:</b> {@link GueltigkeitException}, deren Meldung das Feld "Beschreibung" nennt.
     */
    @Test
    @DisplayName("Leere Beschreibung wird abgelehnt")
    void leereBeschreibungWirdAbgelehnt() {
        Kleidung kleidung = new Kleidung("  ", "M", "w", "Std", false);

        GueltigkeitException fehler = assertThrows(GueltigkeitException.class,
                () -> service.registriereKleidung(kleidung));

        assertTrue(fehler.getMessage().contains("Beschreibung"));
    }

    /**
     * Fehlerfall: Die Größe gehört nicht zu den erlaubten Werten (XS, S, M, L, XL).
     * <p>
     * <b>Ausgangslage:</b> Ein Kleidung-Objekt mit der Größe "XXL".<br>
     * <b>Aktion:</b> Kleidungsstück registrieren.<br>
     * <b>Erwartetes Ergebnis:</b> {@link GueltigkeitException}, deren Meldung die Größe als ungültig bezeichnet.
     */
    @Test
    @DisplayName("Ungültige Größe (XXL) wird abgelehnt")
    void ungueltigeGroesseWirdAbgelehnt() {
        Kleidung kleidung = new Kleidung("Aurora", "XXL", "w", "Std", false);

        GueltigkeitException fehler = assertThrows(GueltigkeitException.class,
                () -> service.registriereKleidung(kleidung));

        assertTrue(fehler.getMessage().contains("Größe"));
    }

    /**
     * Fehlerfall: Die Kleidungsart ist weder Standard noch Latina.
     * <p>
     * <b>Ausgangslage:</b> Ein Kleidung-Objekt mit der Kleidungsart "Unbekannt".<br>
     * <b>Aktion:</b> Kleidungsstück registrieren.<br>
     * <b>Erwartetes Ergebnis:</b> {@link GueltigkeitException}, deren Meldung die Kleidungsart nennt.
     */
    @Test
    @DisplayName("Unbekannte Kleidungsart wird abgelehnt")
    void unbekannteKleidungsartWirdAbgelehnt() {
        Kleidung kleidung = new Kleidung("Aurora", "M", "w", "Unbekannt", false);

        GueltigkeitException fehler = assertThrows(GueltigkeitException.class,
                () -> service.registriereKleidung(kleidung));

        assertTrue(fehler.getMessage().contains("Kleidungsart"));
    }
}