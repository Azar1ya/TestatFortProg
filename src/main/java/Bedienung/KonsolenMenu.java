package Bedienung;

import Exception.GueltigkeitException;
import Fachlogik.Kleidungsservice;
import Modell.Kleidung;

// TODO automatische Erstellung von DB und Verbindung zu dieser

public class KonsolenMenu {

    private final HelferMenu helferMenu;
    private final Kleidungsservice kleidungsservice;

    private static final String[] GROESSEN = {"XS", "S", "M", "L", "XL"};
    private static final String[] GESCHLECHTE = {"Weiblich", "Männlich"};
    private static final String[] KLEIDUNGSARTEN = {"Std (Standard)", "Lat (Latina)"};

    public KonsolenMenu(HelferMenu helferMenu, Kleidungsservice kleidungsservice) {
        this.helferMenu = helferMenu;
        this.kleidungsservice = kleidungsservice;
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
}