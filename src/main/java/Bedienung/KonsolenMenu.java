package Bedienung;

import Exception.GueltigkeitException;

import Fachlogik.Kleidungsservice;
import Fachlogik.TaenzerService;
import Fachlogik.Veranstaltungsservice;
import Fachlogik.AusleiheService;

import Modell.Kleidung;
import Modell.Taenzer;
import Modell.Veranstaltung;
import Modell.Buchung;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

// TODO automatische Erstellung von DB und Verbindung zu dieser

public class KonsolenMenu {

    private final HelferMenu helferMenu;
    private final Kleidungsservice kleidungsservice;
    private final TaenzerService taenzerService;
    private final Veranstaltungsservice veranstaltungsservice;
    private final AusleiheService ausleiheService;

    private final Veranstaltung veranstaltung;
    private final Buchung buchung;
    private final Taenzer taenzer;
    private final Kleidung kleidung;

    private static final String[] GROESSEN = {"XS", "S", "M", "L", "XL"};
    private static final String[] GESCHLECHTE = {"Weiblich", "Männlich"};
    private static final String[] KLEIDUNGSARTEN = {"Std (Standard)", "Lat (Latina)"};

    public KonsolenMenu(HelferMenu helferMenu, Kleidungsservice kleidungsservice,
                        TaenzerService taenzerService, Veranstaltungsservice veranstaltungsservice,
                        AusleiheService ausleiheService, Veranstaltung veranstaltung, Buchung buchung, Taenzer taenzer, Kleidung kleidung) {
        this.helferMenu = helferMenu;
        this.kleidungsservice = kleidungsservice;
        this.taenzerService = taenzerService;
        this.veranstaltungsservice = veranstaltungsservice;
        this.ausleiheService = ausleiheService;
        this.veranstaltung = veranstaltung;
        this.buchung = buchung;
        this.taenzer = taenzer;
        this.kleidung = kleidung;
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
        helferMenu.ladeUndDruckeTabelle("Folgende Kleidungsstücke sind in der Datenbank registriert:",
                "%-5s | %-20s | %-9s | %-5s | %-10s | %-12s | %-13s%n", new Object[]{"ID", "Beschreibung",
                        "Verfügbar", "Größe", "Geschlecht", "Kleidungsart", "Gruppenkostüm"},
                kleidungsservice::kleidungListePruefen);
    }

    public void taenzerListeAusgeben () {
        helferMenu.ladeUndDruckeTabelle("Folgende Tänzer sind in der Datenbank registriert:",
                "%-5s | %-15s | %-15s | %-10s | %-27s%n", new Object[]{"ID", "Vorname",
                        "Nachname", "Geschlecht", "IBAN"},
                taenzerService::taenzerListePruefen);
    }

    public void veranstaltungenListeAusgeben () {
        helferMenu.ladeUndDruckeTabelle("Folgende Veranstaltungen sind in der Datenbank registriert:",
                "%-5s | %-40s | %-10s%n", new Object[]{"ID", "Titel", "Datum"},
                veranstaltungsservice::veranstaltungListePruefen);
    }

    public void buchungenListeAusgeben () {
        helferMenu.ladeUndDruckeTabelle("Folgende Buchungen sind in der Datenbank registriert:",
                "%-6s | %-9s | %-11s | %-14s | %-6s%n", new Object[]{"Vat_ID", "Tänzer_ID", "Kleid_ID",
                        "Teil der Teams", "Gebühr"}, ausleiheService::buchungenListePruefen);
    }
}