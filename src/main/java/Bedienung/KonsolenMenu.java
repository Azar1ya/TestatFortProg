package Bedienung;

import Exception.GueltigkeitException;
import Fachlogik.Kleidungsservice;
import Fachlogik.TaenzerService;
import Modell.Kleidung;
import Modell.Taenzer;

import java.util.List;

// TODO automatische Erstellung von DB und Verbindung zu dieser

public class KonsolenMenu {

    private final HelferMenu helferMenu;
    private final Kleidungsservice kleidungsservice;
    private final TaenzerService taenzerService;

    private static final String[] GROESSEN = {"XS", "S", "M", "L", "XL"};
    private static final String[] GESCHLECHTE = {"Weiblich", "Männlich"};
    private static final String[] KLEIDUNGSARTEN = {"Std (Standard)", "Lat (Latina)"};

    public KonsolenMenu(HelferMenu helferMenu, Kleidungsservice kleidungsservice,  TaenzerService taenzerService) {
        this.helferMenu = helferMenu;
        this.kleidungsservice = kleidungsservice;
        this.taenzerService = taenzerService;
    }

    public void manuellKleidungRegistrieren (){
        System.out.println("Hiermit können Sie neues Kleidungsstück registrieren.");

        String beschreibung = helferMenu.textEingeben("Bitte fügen Sie eine Beschreibung dem Kleidungsstück hinzu:");

        String groesse = helferMenu.waehleAusListe("Bitte wählen Sie eine Größe aus:", GROESSEN);

        String geschlecht = helferMenu.waehleAusListe("Bitte wählen Sie das Geschlecht aus:", GESCHLECHTE);

        String kleidungsart = helferMenu.waehleAusListe("Bitte wählen Sie die Kleidungsart aus:", KLEIDUNGSARTEN);

        boolean obGruppenkostuem = helferMenu.frageJaNein("Ist das Kleidungsstück ein Gruppenkostüm?");

        Kleidung kleid = new Kleidung(beschreibung, groesse, geschlecht, kleidungsart, obGruppenkostuem);

        System.out.println("Sie erfassen folgendes Kleidungsstück:" + kleid);

        boolean speichern = helferMenu.frageJaNein("Wollen Sie das Kleidungsstück wirklich speichern?");
        if (speichern) {
            try{
                kleidungsservice.registriereKleidung(kleid);
                System.out.println("Das Kleidungsstück wurde erfolgreich gespeichert.");
            } catch (GueltigkeitException fehler){
                System.out.println("Eingabefehler: " + fehler.getMessage());
            } catch (RuntimeException fehler) {
                System.out.println("Systemfehler: " + fehler.getMessage());
            }
        }
        else {
            System.out.println("Das Kleidungsstück wurde nicht gespeichert.");
        }
    }

    public void kleidungListeAusgeben () {
        System.out.println("Folgende Kleidungsstücke sind in der Datenbank registriert:");

        try {
            List<Kleidung> kleidung = kleidungsservice.kleidungListePruefen();

            // Tabellenkopf drucken
            System.out.printf("%-5s | %-20s | %-13s | %-5s | %-10s | %-12s | %-5s%n",
                    "ID", "Beschreibung", "Verfügbarkeit", "Größe", "Geschlecht", "Kleidungsart", "Gruppenkostüm");
            System.out.println("------------------------------------------------------------------------------------------------");

            // Tabelleninhalt drucken
            for (Kleidung k : kleidung) {
                System.out.printf("%-5s | %-20s | %-13s | %-5s | %-10s | %-12s | %-5s%n",
                        k.getKleidID(),
                        k.getBeschreibung(),
                        k.isVerfuegbarkeit(),
                        k.getGroesse(),
                        k.getGeschlecht(),
                        k.getKleidungsart(),
                        k.isGruppenKostuem());
            }
        } catch (GueltigkeitException fehler){
            System.out.println("Hinweis: " + fehler.getMessage());
        } catch (RuntimeException fehler) {
            System.out.println("Systemfehler: " + fehler.getMessage());
        }
    }

    public void taenzerListeAusgeben () {
        System.out.println("Folgende Tänzer sind in der Datenbank registriert:");

        try {
            List<Taenzer> taenzer = taenzerService.taenzerListePruefen();

            // Tabellenkopf drucken
            System.out.printf("%-5s | %-15s | %-15s | %-10s | %-27s%n",
                    "ID", "Vorname", "Nachname", "Geschlecht", "IBAN");
            System.out.println("------------------------------------------------------------------------------------");

            // Tabelleninhalt drucken
            for (Taenzer t : taenzer) {
                System.out.printf("%-5s | %-15s | %-15s | %-10s | %-27s%n",
                        t.getTaenzerID(),
                        t.getVorname(),
                        t.getNachname(),
                        t.getGeschlecht(),
                        t.getIban());
            }
        } catch (GueltigkeitException fehler){
            System.out.println("Hinweis: " + fehler.getMessage());
        } catch (RuntimeException fehler) {
            System.out.println("Systemfehler: " + fehler.getMessage());
        }
    }
}