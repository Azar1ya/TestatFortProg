package bedienung;

import modell.Veranstaltung;

import fachlogik.Veranstaltungsservice;

import java.time.LocalDate;

/**
 * Steuert die Konsoleneingaben und Menüführung für die Verwaltung von Veranstaltungen.
 */
@SuppressWarnings("ClassCanBeRecord")
public class VeranstaltungsMenu {
    private static final String TABELLEN_FORMAT = "%-5s | %-40s | %-10s%n";
    private static final Object[] TABELLEN_KOPF = {"ID", "Titel", "Datum"};

    private final HelferMenu helferMenu;
    private final Veranstaltungsservice veranstaltungsservice;

    public VeranstaltungsMenu(HelferMenu helferMenu, Veranstaltungsservice veranstaltungsservice) {
        this.helferMenu = helferMenu;
        this.veranstaltungsservice = veranstaltungsservice;
    }

    /**
     * Startet die Endlosschleife des Veranstaltungsmenüs und verarbeitet die Benutzerauswahl.
     */
    public void startVeranstaltungen(){
        boolean backToHauptMenu = true;

        while (backToHauptMenu) {
            System.out.println("\n=== Veranstaltungsverwaltung ===");
            System.out.println("1. Alle Veranstaltungen anzeigen");
            System.out.println("2. Veranstaltung hinzufügen");
            System.out.println("0. Zum Hauptmenü");
            System.out.println("Ihre Wahl:");

            switch (helferMenu.intEingeben()) {
                case 1:
                    veranstaltungenListeAusgeben();
                    helferMenu.pausiere();
                    break;
                case 2:
                    manuellVeranstaltungRegistrieren();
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
     * Führt den Benutzer interaktiv durch den Prozess, um eine neue Veranstaltung anzulegen.
     */
    public void manuellVeranstaltungRegistrieren (){
        System.out.println("Hiermit können Sie eine neue Veranstaltung im System Registrieren.");

        String vat_Name = helferMenu.textEingeben("Bitte tragen Sie den Titel der Veranstaltung ein:");
        LocalDate datum = helferMenu.datumEingeben("Bitte geben Sie den Datum der Veranstaltung (Format TT.MM.JJJJ) ein:");

        Veranstaltung veranstaltung = new Veranstaltung(vat_Name, datum);

        System.out.println("Sie registrieren folgende Veranstaltung:" + veranstaltung);

        helferMenu.datenSpeichern(helferMenu.frageJaNein("Wollen Sie die Eingaben wirklich speichern?"),
                () -> veranstaltungsservice.registriereVeranstaltung(veranstaltung));
    }

    /**
     * Ruft alle Veranstaltungen ab und stellt sie formatiert als Tabelle in der Konsole dar.
     */
    public void veranstaltungenListeAusgeben () {
        helferMenu.ladeUndDruckeTabelle("Folgende Veranstaltungen sind in der Datenbank registriert:",
                TABELLEN_FORMAT, TABELLEN_KOPF,
                veranstaltungsservice::veranstaltungListePruefen);
    }

    /**
     * Ruft alle Veranstaltungen, welche noch buchbar sind, ab und stellt sie formatiert als Tabelle in der Konsole dar.
     */
    public boolean buchbareVeranstaltungenAusgeben() {
        return helferMenu.ladeUndDruckeTabelle("Folgende Veranstaltungen können noch gebucht werden (mindestens eine Woche entfernt):",
                TABELLEN_FORMAT, TABELLEN_KOPF,
                veranstaltungsservice::buchbareVeranstaltungenPruefen);
    }
}
