package bedienung;

import modell.Taenzer;

import fachlogik.TaenzerService;

import exception.GueltigkeitException;
import exception.DatenbankException;

/**
 * Steuert die interaktive Konsoleneingabe und Menüführung für die Verwaltung der Tänzer.
 */
@SuppressWarnings("ClassCanBeRecord")
public class TaenzerMenu {
    private final HelferMenu helferMenu;
    private final TaenzerService taenzerService;

    private static final String[] GESCHLECHTE = {"Weiblich", "Männlich"};

    public TaenzerMenu(HelferMenu helferMenu, TaenzerService taenzerService) {
        this.helferMenu = helferMenu;
        this.taenzerService = taenzerService;
    }

    /**
     * Startet die Endlosschleife des Tänzermenüs und verarbeitet die Benutzerauswahl.
     */
    public void startTaenzer(){
        boolean backToHauptMenu = true;

        while (backToHauptMenu) {
            System.out.println("\n=== Tänzerverwaltung ===");
            System.out.println("1. Alle Tänzer anzeigen");
            System.out.println("2. Tänzer hinzufügen");
            System.out.println("3. Tänzer löschen");
            System.out.println("0. Zum Hauptmenü");
            System.out.println("Ihre Wahl:");

            switch (helferMenu.intEingeben()) {
                case 1:
                    taenzerListeAusgeben();
                    helferMenu.pausiere();
                    break;
                case 2:
                    manuellTaenzerRegistrieren();
                    helferMenu.pausiere();
                    break;
                case 3:
                    loescheTaenzer();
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
     * Führt den Benutzer interaktiv durch den Prozess, um einen neuen Tänzer im System zu registrieren.
     */
    public void manuellTaenzerRegistrieren (){
        System.out.println("Hiermit können Sie einen neuen Tänzer im System Registrieren.");

        String vorname = helferMenu.textEingeben("Bitte tragen Sie den Vornamen des Tänzers ein:");
        String nachname = helferMenu.textEingeben("Bitte tragen Sie den Nachnamen des Tänzers ein:");
        String geschlecht = helferMenu.waehleAusListe("Bitte wählen Sie das Geschlecht aus:", GESCHLECHTE);
        String iban = helferMenu.textEingeben("Bitte tragen Sie die IBAN des Tänzers ein:");

        Taenzer taenzer = new Taenzer(vorname, nachname, geschlecht, iban);

        System.out.println("Sie registrieren folgenden Tänzer:" + taenzer);

        helferMenu.datenSpeichern(helferMenu.frageJaNein("Wollen Sie die Eingaben wirklich speichern?"),
                () -> taenzerService.registriereTaenzer(taenzer));
    }

    /**
     * Ruft alle registrierten Tänzer ab und stellt sie formatiert als Tabelle in der Konsole dar.
     */
    public boolean taenzerListeAusgeben () {
        return helferMenu.ladeUndDruckeTabelle("Folgende Tänzer sind in der Datenbank registriert:",
                "%-5s | %-15s | %-15s | %-10s | %-27s%n", new Object[]{"ID", "Vorname",
                        "Nachname", "Geschlecht", "IBAN"},
                taenzerService::taenzerListePruefen);
    }

    /**
     * Ermöglicht dem Benutzer, einen bestehenden Tänzer anhand seiner ID aus dem System zu löschen.
     */
    public void loescheTaenzer() {
        System.out.println("Hiermit können Sie ein Tänzer löschen.");
        taenzerListeAusgeben();

        System.out.println("Bitte geben Sie die ID des Tänzers ein, der gelöscht werden soll:");
        Taenzer taenzer = new Taenzer();
        taenzer.setTaenzerID(helferMenu.intEingeben());

        try {
            taenzerService.taenzerLoeschen(taenzer);
            System.out.println("Der Tänzer wurde erfolgreich gelöscht.");
        } catch (GueltigkeitException e) {
            System.out.println("Fehler: " + e.getMessage());
        } catch (DatenbankException e) {
            System.out.println("Systemfehler: " + e.getMessage());
        }
    }
}
