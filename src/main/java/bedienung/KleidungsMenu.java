package bedienung;

import modell.Kleidung;

import fachlogik.Kleidungsservice;

import exception.GueltigkeitException;
import exception.DatenbankException;

import org.jetbrains.annotations.NotNull;

/**
 * Steuert die interaktive Konsoleneingabe und Menüführung für die Verwaltung des Kleidungsbestands.
 */
@SuppressWarnings("ClassCanBeRecord")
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

    /**
     * Startet die Endlosschleife des Kleidungsmenüs und verarbeitet die Benutzerauswahl.
     */
    public void startKleidung(){
        boolean backToHauptMenu = true;

        while (backToHauptMenu) {
            System.out.println("\n=== Kleidungsverwaltung ===");
            System.out.println("1. Alle Kleidungsstücke anzeigen");
            System.out.println("2. Kleidungsstück hinzufügen");
            System.out.println("3. Verfügbarkeit des Kleidungsstücks ändern");
            System.out.println("0. Zum Hauptmenü");
            System.out.println("Ihre Wahl:");

            switch (helferMenu.intEingeben()) {
                case 1:
                    kleidungListeAusgeben();
                    helferMenu.pausiere();
                    break;
                case 2:
                    manuellKleidungRegistrieren();
                    helferMenu.pausiere();
                    break;
                case 3:
                    verfuegbarkeitAendern();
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
     * Führt den Benutzer interaktiv durch den Prozess, um ein neues Kleidungsstück in den Bestand aufzunehmen.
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
     * Ruft den kompletten Kleidungsbestand ab und stellt ihn formatiert als Tabelle in der Konsole dar.
     */
    public void kleidungListeAusgeben () {
        helferMenu.ladeUndDruckeTabelle("Folgende Kleidungsstücke sind in der Datenbank registriert:",
                "%-5s | %-20s | %-9s | %-5s | %-10s | %-12s | %-13s%n", new Object[]{"ID", "Beschreibung",
                        "Verfügbar", "Größe", "Geschlecht", "Kleidungsart", "Gruppenkostüm"},
                kleidungsservice::kleidungListePruefen);
    }

    /**
     * Sucht nach spezifischen Kleidungsstücken basierend auf den übergebenen Filtern und gibt diese als Tabelle aus.
     *
     * @param kleidung Ein Kleidung-Objekt, dessen Attribute als Filterkriterien für die Datenbankabfrage dienen.
     */
    public boolean parametrisierteKleidungListeAusgeben (@NotNull Kleidung kleidung) {
        return helferMenu.ladeUndDruckeTabelle("Folgende Kleidungsstücke, entsprechend Ihren Eingaben, sind in der Datenbank registriert:",
                "%-5s | %-20s | %-9s | %-5s | %-10s | %-12s | %-13s%n", new Object[]{"ID", "Beschreibung",
                        "Verfügbar", "Größe", "Geschlecht", "Kleidungsart", "Gruppenkostüm"},
                () -> kleidungsservice.sucheKleidungFuerBuchung(kleidung));
    }

    /**
     * Ermöglicht dem Benutzer, den Verfügbarkeitsstatus (vermietet/verfügbar) eines bestimmten Kleidungsstücks zu ändern.
     */
    public void verfuegbarkeitAendern () {
        System.out.println("Hiermit können Sie die Verfügbarkeit eines Kleidungsstücks ändern.");

        kleidungListeAusgeben();

        System.out.println("Bitte geben Sie die ID des Kleidungsstücks ein:");
        int kleidID = helferMenu.intEingeben();
        boolean verfuegbarkeit = helferMenu.frageJaNein("Wählen Sie, ob die Verfügbarkeit auf " +
                "'true' (Ja) oder 'false' (Nein) gesetzt werden soll.");

        Kleidung kleidung = new Kleidung(kleidID, verfuegbarkeit);

        try {
            kleidungsservice.kleidungUpdateVerfuegbarkeit(kleidung);
            System.out.println("Die Verfügbarkeit wurde erfolgreich geändert.");
        } catch (GueltigkeitException e) {
            System.out.println("Fehler: " + e.getMessage());
        } catch (DatenbankException e) {
            System.out.println("Systemfehler: " + e.getMessage());
        }
    }
}
