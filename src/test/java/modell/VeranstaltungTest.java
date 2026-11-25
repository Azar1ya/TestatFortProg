package modell;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit-Tests für die Buchbarkeitsregel {@link Veranstaltung#istBuchbar(LocalDate)}
 * (Mindestvorlauf von einer Woche). Das Datum "heute" wird als fester Wert übergeben,
 * die Tests sind dadurch unabhängig von der aktuellen Uhrzeit und brauchen keine Datenbank.
 */
public class VeranstaltungTest {

    private static final LocalDate HEUTE = LocalDate.of(2027, 1, 1);

    /**
     * Grenzfall: frühester erlaubter Zeitpunkt.
     * <p>
     * <b>Ausgangslage:</b> Die Veranstaltung liegt genau eine Woche nach heute.<br>
     * <b>Aktion:</b> Buchbarkeit prüfen.<br>
     * <b>Erwartetes Ergebnis:</b> true.
     */
    @Test
    @DisplayName("Grenzfall: Veranstaltung in genau einer Woche ist buchbar")
    void genauEineWocheEntferntIstBuchbar() {
        Veranstaltung veranstaltung = new Veranstaltung("Test", HEUTE.plusWeeks(1));

        assertTrue(veranstaltung.istBuchbar(HEUTE));
    }

    /**
     * Grenzfall: knapp unter der Mindestfrist.
     * <p>
     * <b>Ausgangslage:</b> Die Veranstaltung liegt einen Tag vor Ablauf der einen Woche.<br>
     * <b>Aktion:</b> Buchbarkeit prüfen.<br>
     * <b>Erwartetes Ergebnis:</b> false.
     */
    @Test
    @DisplayName("Grenzfall: Veranstaltung einen Tag zu kurzfristig ist nicht buchbar")
    void einenTagZuKurzfristigIstNichtBuchbar() {
        Veranstaltung veranstaltung = new Veranstaltung("Test", HEUTE.plusWeeks(1).minusDays(1));

        assertFalse(veranstaltung.istBuchbar(HEUTE));
    }

    /**
     * Normalfall: genug Vorlauf.
     * <p>
     * <b>Ausgangslage:</b> Die Veranstaltung liegt ein Jahr nach heute.<br>
     * <b>Aktion:</b> Buchbarkeit prüfen.<br>
     * <b>Erwartetes Ergebnis:</b> true.
     */
    @Test
    @DisplayName("Normalfall: Veranstaltung weit in der Zukunft ist buchbar")
    void weitInDerZukunftIstBuchbar() {
        Veranstaltung veranstaltung = new Veranstaltung("Test", HEUTE.plusYears(1));

        assertTrue(veranstaltung.istBuchbar(HEUTE));
    }

    /**
     * Fehlerfall: Die Veranstaltung ist schon vorbei.
     * <p>
     * <b>Ausgangslage:</b> Die Veranstaltung lag gestern.<br>
     * <b>Aktion:</b> Buchbarkeit prüfen.<br>
     * <b>Erwartetes Ergebnis:</b> false.
     */
    @Test
    @DisplayName("Fehlerfall: Vergangene Veranstaltung ist nicht buchbar")
    void vergangeneVeranstaltungIstNichtBuchbar() {
        Veranstaltung veranstaltung = new Veranstaltung("Test", HEUTE.minusDays(1));

        assertFalse(veranstaltung.istBuchbar(HEUTE));
    }
}