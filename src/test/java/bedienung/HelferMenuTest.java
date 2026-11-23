package bedienung;

import modell.TabellenFormatierbar;
import exception.GueltigkeitException;
import exception.DatenbankException;
import org.junit.jupiter.api.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit-Tests für {@link HelferMenu#ladeUndDruckeTabelle}. Sie sichern das Refactoring ab:
 * Das fachliche Verhalten der zentralen Tabellenausgabe (Tabelle, Hinweis bei fachlicher
 * Ablehnung, Systemfehler bei technischem Fehler) muss gleich geblieben sein.
 * <p>
 * Die Datenbeschaffung wird durch Lambdas ersetzt, es wird keine Datenbank verwendet.
 * Die Konsolenausgabe wird in einen Puffer umgeleitet und von dort geprüft.
 */
public class HelferMenuTest {

    // Spaltenformat und Spaltenköpfe, wie sie die Menüs an die Methode übergeben
    private static final String FORMAT = "%-5s | %-10s%n";
    private static final Object[] KOPF = {"ID", "Name"};
    private static final String KOPFZEILE = String.format(FORMAT, KOPF);

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream ausgabe;
    private HelferMenu helferMenu;

    /** Leitet die Konsole in einen Puffer um und erstellt ein frisches HelferMenu. */
    @BeforeEach
    void setUp() {
        ausgabe = new ByteArrayOutputStream();
        System.setOut(new PrintStream(ausgabe, true, StandardCharsets.UTF_8));
        helferMenu = new HelferMenu();
    }

    /** Stellt die echte Konsole wieder her, damit andere Tests nicht beeinflusst werden. */
    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    /**
     * Normalfall.
     * <p>
     * <b>Ausgangslage:</b> Die Datenbeschaffung liefert eine Zeile (ID 1, Name Anna).<br>
     * <b>Aktion:</b> Die Tabelle wird geladen und gedruckt.<br>
     * <b>Erwartetes Ergebnis:</b> Rückgabe true; Kopfzeile und Datenzeile stehen in der Ausgabe;
     * es erscheint weder "Hinweis:" noch "Systemfehler:".
     */
    @Test
    @DisplayName("Normalfall: Tabelle mit Kopfzeile und Datenzeile wird ausgegeben")
    void tabelleWirdAusgegebenWennDatenVorhanden() {
        TabellenFormatierbar zeile = () -> new Object[]{1, "Anna"};

        boolean ergebnis = helferMenu.ladeUndDruckeTabelle(
                "Titel", FORMAT, KOPF, () -> List.of(zeile));

        String text = ausgabe.toString(StandardCharsets.UTF_8);
        assertTrue(ergebnis);
        assertTrue(text.contains(KOPFZEILE));
        assertTrue(text.contains(String.format(FORMAT, 1, "Anna")));
        assertFalse(text.contains("Hinweis:"));
        assertFalse(text.contains("Systemfehler:"));
    }

    /**
     * Fachliche Ablehnung.
     * <p>
     * <b>Ausgangslage:</b> Die Datenbeschaffung meldet eine GueltigkeitException
     * (z.B. weil kein Tänzer vorhanden ist).<br>
     * <b>Aktion:</b> Die Tabelle wird geladen und gedruckt.<br>
     * <b>Erwartetes Ergebnis:</b> Rückgabe false; die Meldung erscheint als "Hinweis:",
     * nicht als Systemfehler; es wird keine Tabelle ausgegeben.
     */
    @Test
    @DisplayName("Fachliche Ablehnung: GueltigkeitException wird als Hinweis ausgegeben")
    void fachlicheAblehnungWirdAlsHinweisAusgegeben() {
        boolean ergebnis = helferMenu.ladeUndDruckeTabelle("Titel", FORMAT, KOPF,
                () -> { throw new GueltigkeitException("Keinen Tänzer gefunden."); });

        String text = ausgabe.toString(StandardCharsets.UTF_8);
        assertFalse(ergebnis);
        assertTrue(text.contains("Hinweis: Keinen Tänzer gefunden."));
        assertFalse(text.contains("Systemfehler:"));
        assertFalse(text.contains(KOPFZEILE));
    }

    /**
     * Technischer Fehler.
     * <p>
     * <b>Ausgangslage:</b> Die Datenbeschaffung scheitert mit einer DatenbankException
     * (z.B. Ausfall der Verbindung).<br>
     * <b>Aktion:</b> Die Tabelle wird geladen und gedruckt.<br>
     * <b>Erwartetes Ergebnis:</b> Rückgabe false; die Meldung erscheint als "Systemfehler:",
     * nicht als Hinweis; es wird keine Tabelle ausgegeben.
     */
    @Test
    @DisplayName("Technischer Fehler: DatenbankException wird als Systemfehler ausgegeben")
    void technischerFehlerWirdAlsSystemfehlerAusgegeben() {
        boolean ergebnis = helferMenu.ladeUndDruckeTabelle("Titel", FORMAT, KOPF,
                () -> { throw new DatenbankException("Fehler beim Laden", new SQLException()); });

        String text = ausgabe.toString(StandardCharsets.UTF_8);
        assertFalse(ergebnis);
        assertTrue(text.contains("Systemfehler: Fehler beim Laden"));
        assertFalse(text.contains("Hinweis:"));
        assertFalse(text.contains(KOPFZEILE));
    }
}