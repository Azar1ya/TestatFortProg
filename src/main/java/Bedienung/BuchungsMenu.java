package Bedienung;

import Fachlogik.BuchungsService;
import Fachlogik.TaenzerService;
import Modell.Buchung;
import Modell.Kleidung;
import Modell.Taenzer;

public class BuchungsMenu {
    private static final String[] GROESSEN = {"XS", "S", "M", "L", "XL"};
    private static final String[] KLEIDUNGSARTEN = {"Std (Standard)", "Lat (Latina)"};

    private final HelferMenu helferMenu;
    private final TaenzerMenu taenzerMenu;
    private final KleidungsMenu kleidungsMenu;
    private final VeranstaltungsMenu veranstaltungsMenu;
    private final BuchungsService buchungsService;
    private final TaenzerService taenzerService;

    public BuchungsMenu(HelferMenu helferMenu, TaenzerMenu taenzerMenu, KleidungsMenu kleidungsMenu,
                        VeranstaltungsMenu veranstaltungsMenu, BuchungsService buchungsService,
                        TaenzerService taenzerService) {
        this.helferMenu = helferMenu;
        this.taenzerMenu = taenzerMenu;
        this.kleidungsMenu = kleidungsMenu;
        this.veranstaltungsMenu = veranstaltungsMenu;
        this.buchungsService = buchungsService;
        this.taenzerService = taenzerService;
    }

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
                    break;
                case 2:
                    manuellBuchungMachen();
                    break;
                case 0:
                    backToHauptMenu = false;
                    break;
                default:
                    System.out.println("Ungültige Eingabe. Bitte versuchen Sie es noch einmal.");
            }
        }
    }

    /**
     *
     */
    public void manuellBuchungMachen (){
        System.out.println("Hiermit können Sie eine Tänzerin/einen Tänzer zu einer Veranstaltung anmelden" +
                " und ein Kleidungsstück an sie/ihn verleihen.");

        Buchung buchung = new Buchung();
        Kleidung kleidung = new Kleidung();
        Taenzer taenzer = new Taenzer();

        // Veranstaltungs-ID speichern
        veranstaltungsMenu.veranstaltungenListeAusgeben();
        System.out.println("Bitte geben Sie das Veranstaltung-ID, zu welchem die Tänzerin/der Tänzer angemeldet werden soll, ein:");
        buchung.setVatID(helferMenu.intEingeben());

        // Tänzer-ID speichern
        taenzerMenu.taenzerListeAusgeben();
        System.out.println("Bitte geben sie das Tänzer-ID ein:");
        buchung.setTaenzerID(helferMenu.intEingeben());

        // Ob Tänzer im Team bei der Veranstaltung ist oder nicht
        buchung.setTeilDesTeams(helferMenu.frageJaNein("Ist die Tänzerin/der Tänzer teil eines Teams?"));

        // Das Kleidungsobjekt für die parametrisierte Suche vorbereiten
        // 1. Geschlecht herausfinden
        taenzer.setTaenzerID(buchung.getTaenzerID());
        taenzer = taenzerService.getTaenzer(taenzer);
        kleidung.setGeschlecht(taenzer.getGeschlecht());

        // 2. Größe abfragen; 3. Kleidungsart abfragen;
        // 4. Von der Angabe der Zugehörigkeit zu dem Team auch herausfinden, ob es Gruppenkostüm ist
        kleidung.setGroesse(helferMenu.waehleAusListe("Bitte wählen Sie eine Größe aus:", GROESSEN));
        kleidung.setKleidungsart(helferMenu.waehleAusListe("Bitte wählen Sie die Kleidungsart aus:", KLEIDUNGSARTEN));
        kleidung.setGruppenKostuem(buchung.isTeilDesTeams());

        // Kleidungs-ID abfragen
        kleidungsMenu.parametrisierteKleidungListeAusgeben(kleidung);
        System.out.println("Bitte geben Sie das ID des Kleides, welches zu vermieten vergeben werden soll, ein:");
        buchung.setKleidID(helferMenu.intEingeben());

        helferMenu.datenSpeichern(helferMenu.frageJaNein("Wollen Sie die Eingaben wirklich speichern?"),
                () -> buchungsService.erstelleBuchung(buchung));
    }

    /**
     *
     */
    public void buchungenListeAusgeben () {
        helferMenu.ladeUndDruckeTabelle("Folgende Buchungen sind in der Datenbank registriert:",
                "%-6s | %-9s | %-11s | %-14s | %-6s%n", new Object[]{"Vat_ID", "Tänzer_ID", "Kleid_ID",
                        "Teil des Teams", "Gebühr"}, buchungsService::buchungenListePruefen);
    }
}
