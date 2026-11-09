package Bedienung;

import Modell.Taenzer;
import Fachlogik.TaenzerService;

public class TaenzerMenu {
    private final HelferMenu helferMenu;
    private final TaenzerService taenzerService;

    private static final String[] GESCHLECHTE = {"Weiblich", "Männlich"};

    public TaenzerMenu(HelferMenu helferMenu, TaenzerService taenzerService) {
        this.helferMenu = helferMenu;
        this.taenzerService = taenzerService;
    }

    public void startTaenzer(){
        boolean backToHauptMenu = true;

        while (backToHauptMenu) {
            System.out.println("\n=== Tänzerverwaltung ===");
            System.out.println("1. Alle Tänzer anzeigen");
            System.out.println("2. Tänzer hinzufügen");
            System.out.println("0. Zum Hauptmenü");
            System.out.println("Ihre Wahl:");

            switch (helferMenu.intEingeben()) {
                case 1:
                    taenzerListeAusgeben();
                    break;
                case 2:
                    manuellTaenzerRegistrieren();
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
    public void manuellTaenzerRegistrieren (){
        System.out.println("Hiermit können Sie einen neuen Tänzer im System Registrieren.");

        String vorname = helferMenu.textEingeben("Bitte tragen Sie den Vornamen der Tänzerin/des Tänzers ein:");
        String nachname = helferMenu.textEingeben("Bitte tragen Sie den Nachnamen der Tänzerin/des Tänzers ein:");
        String geschlecht = helferMenu.waehleAusListe("Bitte wählen Sie das Geschlecht aus:", GESCHLECHTE);
        String iban = helferMenu.textEingeben("Bitte tragen Sie die IBAN der Tänzerin/des Tänzers ein:");

        Taenzer taenzer = new Taenzer(vorname, nachname, geschlecht, iban);

        System.out.println("Sie registrieren folgende Tänzerin/folgenden Tänzer:" + taenzer);

        helferMenu.datenSpeichern(helferMenu.frageJaNein("Wollen Sie die Eingaben wirklich speichern?"),
                () -> taenzerService.registriereTaenzer(taenzer));
    }

    /**
     *
     */
    public void taenzerListeAusgeben () {
        helferMenu.ladeUndDruckeTabelle("Folgende Tänzer sind in der Datenbank registriert:",
                "%-5s | %-15s | %-15s | %-10s | %-27s%n", new Object[]{"ID", "Vorname",
                        "Nachname", "Geschlecht", "IBAN"},
                taenzerService::taenzerListePruefen);
    }
}
