package bedienung;

import fachlogik.BuchungsService;

import modell.Buchung;
import modell.Kleidung;

import exception.GueltigkeitException;
import exception.DatenbankException;

import java.util.OptionalInt;

/**
 * Steuert die komplexe Konsoleneingabe und Menüführung für die Erstellung und Anzeige von Buchungen.
 */
@SuppressWarnings("ClassCanBeRecord")
public class BuchungsMenu {
    private static final String[] GROESSEN = {"XS", "S", "M", "L", "XL"};
    private static final String[] KLEIDUNGSARTEN = {"Std (Standard)", "Lat (Latina)"};

    private final HelferMenu helferMenu;
    private final TaenzerMenu taenzerMenu;
    private final KleidungsMenu kleidungsMenu;
    private final VeranstaltungsMenu veranstaltungsMenu;
    private final BuchungsService buchungsService;

    public BuchungsMenu(HelferMenu helferMenu, TaenzerMenu taenzerMenu, KleidungsMenu kleidungsMenu,
                        VeranstaltungsMenu veranstaltungsMenu, BuchungsService buchungsService) {
        this.helferMenu = helferMenu;
        this.taenzerMenu = taenzerMenu;
        this.kleidungsMenu = kleidungsMenu;
        this.veranstaltungsMenu = veranstaltungsMenu;
        this.buchungsService = buchungsService;
    }

    /**
     * Startet die Endlosschleife des Buchungsmenüs und verarbeitet die Benutzerauswahl.
     */
    public void startBuchung(){
        boolean backToHauptMenu = true;

        while (backToHauptMenu) {
            System.out.println("\n=== Buchungsverwaltung ===");
            System.out.println("1. Alle Buchungen anzeigen");
            System.out.println("2. Buchung hinzufügen");
            System.out.println("0. Zum Hauptmenü");
            System.out.println("Ihre Wahl:");

            switch (helferMenu.intEingeben()) {
                case 1:
                    buchungenListeAusgeben();
                    helferMenu.pausiere();
                    break;
                case 2:
                    manuellBuchungMachen();
                    helferMenu.pausiere();
                    break;
                case 0:
                    backToHauptMenu = false;
                    break;
                default:
                    System.out.println("Ungültige Eingabe. Bitte versuchen Sie es noch einmal.");
                    helferMenu.pausiere();
            }
        }
    }

    /**
     * Führt den Benutzer interaktiv durch den Prozess einer neuen Buchung (Veranstaltung, Tänzer, Kleidung).
     */
    public void manuellBuchungMachen (){
        System.out.println("Hiermit können Sie einen Tänzer zu einer Veranstaltung anmelden" +
                " und ein Kleidungsstück an ihn verleihen.");

        Buchung buchung = new Buchung();

        // Veranstaltungs-ID speichern
        if (!veranstaltungsMenu.buchbareVeranstaltungenAusgeben()) {
            return;
        }
        OptionalInt vatId = helferMenu.frageIdBisGueltig(
                "Bitte geben Sie das Veranstaltung-ID, zu welchem der Tänzer angemeldet werden soll, ein:",
                buchungsService::pruefeBuchbareVeranstaltung);
        if (vatId.isEmpty()) {
            return;
        }
        buchung.setVatID(vatId.getAsInt());

        // Tänzer-ID speichern
        if (!taenzerMenu.taenzerListeAusgeben()) {
            return;
        }
        OptionalInt taenzerId = helferMenu.frageIdBisGueltig(
                "Bitte geben Sie das Tänzer-ID ein:",
                buchungsService::pruefeTaenzerExistiert);
        if (taenzerId.isEmpty()) {
            return;
        }
        buchung.setTaenzerID(taenzerId.getAsInt());

        // Ob Tänzer im Team bei der Veranstaltung ist oder nicht
        buchung.setTeilDesTeams(helferMenu.frageJaNein("Ist der Tänzer teil eines Teams?"));

        // Das Kleidungsobjekt für die parametrisierte Suche vorbereiten
        // Suchfilter: Geschlecht und Gruppenkostüm bestimmt die Fachlogik
        Kleidung filter;
        try {
            filter = buchungsService.erstelleKleidungsfilter(buchung);
        } catch (GueltigkeitException e) {
            System.out.println("Fehler: " + e.getMessage());
            return;
        } catch (DatenbankException e) {
            System.out.println("Systemfehler: " + e.getMessage());
            return;
        }

        // Größe und Kleidungsart wählen; bei leerer Liste erneut wählen lassen
        filter.setGroesse(helferMenu.waehleAusListe("Bitte wählen Sie eine Größe aus:", GROESSEN));
        filter.setKleidungsart(helferMenu.waehleAusListe("Bitte wählen Sie die Kleidungsart aus:", KLEIDUNGSARTEN));
        while (!kleidungsMenu.parametrisierteKleidungListeAusgeben(filter)) {
            if (!helferMenu.frageJaNein("Es wurde keine passende Kleidung gefunden. Andere Größe/Kleidungsart wählen?")) {
                return;
            }
            filter.setGroesse(helferMenu.waehleAusListe("Bitte wählen Sie eine Größe aus:", GROESSEN));
            filter.setKleidungsart(helferMenu.waehleAusListe("Bitte wählen Sie die Kleidungsart aus:", KLEIDUNGSARTEN));
        }

        // Kleidungs-ID, muss aus der Liste stammen
        OptionalInt kleidId = helferMenu.frageIdBisGueltig(
                "Bitte geben Sie das ID des Kleides, welches zu vermieten vergeben werden soll, ein:",
                id -> buchungsService.pruefeKleidungInAuswahl(filter, id));
        if (kleidId.isEmpty()) {
            return;
        }
        buchung.setKleidID(kleidId.getAsInt());

        System.out.println("Sie erfassen folgende Buchung:" + buchung);

        helferMenu.datenSpeichern(helferMenu.frageJaNein("Wollen Sie die Eingaben wirklich speichern?"),
                () -> buchungsService.erstelleBuchungAusAuswahl(buchung, filter));
    }

    /**
     * Ruft alle bestehenden Buchungen ab und stellt sie formatiert als Tabelle in der Konsole dar.
     */
    public void buchungenListeAusgeben () {
        helferMenu.ladeUndDruckeTabelle("Folgende Buchungen sind in der Datenbank registriert:",
                "%-10s | %-6s | %-9s | %-11s | %-14s | %-6s%n", new Object[]{"Buchung_ID", "Vat_ID", "Tänzer_ID", "Kleid_ID",
                        "Teil des Teams", "Gebühr"}, buchungsService::buchungenListePruefen);
    }
}