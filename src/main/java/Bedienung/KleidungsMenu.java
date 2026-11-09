package Bedienung;

import Modell.Kleidung;
import Fachlogik.Kleidungsservice;

public class KleidungsMenu {
    private final HelferMenu helferMenu;
    private final Kleidungsservice kleidungsservice;

    private static final String[] GROESSEN = {"XS", "S", "M", "L", "XL"};
    private static final String[] KLEIDUNGSARTEN = {"Std (Standard)", "Lat (Latina)"};
    private static final String[] GESCHLECHTE = {"Weiblich", "Männlich"};

    public KleidungsMenu(HelferMenu helferMenu,  Kleidungsservice kleidungsservice) {
        this.helferMenu = helferMenu;
        this.kleidungsservice = kleidungsservice;
    }

    public void startKleidung(){
        boolean backToHauptMenu = true;

        while (backToHauptMenu) {
            System.out.println("\n=== Kleidungsverwaltung ===");
            System.out.println("1. Alle Kleidungsstücke anzeigen");
            System.out.println("2. Kleidungsstück hinzufügen");
            System.out.println("0. Zum Hauptmenü");
            System.out.println("Ihre Wahl:");

            switch (helferMenu.intEingeben()) {
                case 1:
                    kleidungListeAusgeben();
                    break;
                case 2:
                    manuellKleidungRegistrieren();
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
    public void manuellKleidungRegistrieren (){
        System.out.println("Hiermit können Sie neues Kleidungsstück registrieren.");

        String beschreibung = helferMenu.textEingeben("Bitte fügen Sie eine Beschreibung dem Kleidungsstück hinzu:");
        String groesse = helferMenu.waehleAusListe("Bitte wählen Sie eine Größe aus:", GROESSEN);
        String geschlecht = helferMenu.waehleAusListe("Bitte wählen Sie das Geschlecht aus:", GESCHLECHTE);
        String kleidungsart = helferMenu.waehleAusListe("Bitte wählen Sie die Kleidungsart aus:", KLEIDUNGSARTEN);
        boolean obGruppenkostuem = helferMenu.frageJaNein("Ist das Kleidungsstück ein Gruppenkostüm?");

        Kleidung kleid = new Kleidung(beschreibung, groesse, geschlecht, kleidungsart, obGruppenkostuem);

        System.out.println("Sie erfassen folgendes Kleidungsstück:" + kleid);

        helferMenu.datenSpeichern(helferMenu.frageJaNein("Wollen Sie die Eingaben wirklich speichern?"),
                () -> kleidungsservice.registriereKleidung(kleid));
    }

    /**
     *
     */
    public void kleidungListeAusgeben () {
        helferMenu.ladeUndDruckeTabelle("Folgende Kleidungsstücke sind in der Datenbank registriert:",
                "%-5s | %-20s | %-9s | %-5s | %-10s | %-12s | %-13s%n", new Object[]{"ID", "Beschreibung",
                        "Verfügbar", "Größe", "Geschlecht", "Kleidungsart", "Gruppenkostüm"},
                kleidungsservice::kleidungListePruefen);
    }

    public void parametrisierteKleidungListeAusgeben (Kleidung kleidung) {
        helferMenu.ladeUndDruckeTabelle("Folgende Kleidungsstücke sind in der Datenbank registriert:",
                "%-5s | %-20s | %-9s | %-5s | %-10s | %-12s | %-13s%n", new Object[]{"ID", "Beschreibung",
                        "Verfügbar", "Größe", "Geschlecht", "Kleidungsart", "Gruppenkostüm"},
                () -> kleidungsservice.sucheKleidungFuerBuchung(kleidung));
    }
}
