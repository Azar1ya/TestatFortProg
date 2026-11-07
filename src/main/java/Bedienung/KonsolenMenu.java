package Bedienung;

import Fachlogik.*;

import Modell.Kleidung;
import Modell.Taenzer;
import Modell.Veranstaltung;
import Modell.Buchung;

import java.time.LocalDate;

// TODO automatische Erstellung von DB und Verbindung zu dieser

public class KonsolenMenu {

    private final HelferMenu helferMenu;
    private final Kleidungsservice kleidungsservice;
    private final TaenzerService taenzerService;
    private final Veranstaltungsservice veranstaltungsservice;
    private final BuchungsService buchungsService;

    private static final String[] GROESSEN = {"XS", "S", "M", "L", "XL"};
    private static final String[] GESCHLECHTE = {"Weiblich", "Männlich"};
    private static final String[] KLEIDUNGSARTEN = {"Std (Standard)", "Lat (Latina)"};

    public KonsolenMenu(HelferMenu helferMenu, Kleidungsservice kleidungsservice,
                        TaenzerService taenzerService, Veranstaltungsservice veranstaltungsservice,
                        BuchungsService buchungsService) {
        this.helferMenu = helferMenu;
        this.kleidungsservice = kleidungsservice;
        this.taenzerService = taenzerService;
        this.veranstaltungsservice = veranstaltungsservice;
        this.buchungsService = buchungsService;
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
     *
     */
    public void manuellBuchungMachen (){
        System.out.println("Hiermit können Sie eine Tänzerin/einen Tänzer zu einer Veranstaltung anmelden" +
                " und ein Kleidungsstück an sie/ihn verleihen.");

        Buchung buchung = new Buchung();

        taenzerListeAusgeben();
        System.out.println("Bitte geben sie das Tänzer-ID ein:");
        buchung.setTaenzerID(helferMenu.intEingeben());

        veranstaltungenListeAusgeben();
        System.out.println("Bitte geben Sie das Veranstaltung-ID, zu welchem die Tänzerin/der Tänzer angemeldet werden soll, ein:");
        buchung.setVatID(helferMenu.intEingeben());

        kleidungListeAusgeben();
        System.out.println("Bitte geben Sie das ID des Kleides, welches zu vermieten vergeben werden soll, ein:");
        buchung.setKleidID(helferMenu.intEingeben());

        buchung.setTeilDesTeams(helferMenu.frageJaNein("Ist die Tänzerin/der Tänzer teil eines Teams?"));

        helferMenu.datenSpeichern(helferMenu.frageJaNein("Wollen Sie die Eingaben wirklich speichern?"),
                () -> buchungsService.erstelleBuchung(buchung));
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

    /**
     *
     */
    public void taenzerListeAusgeben () {
        helferMenu.ladeUndDruckeTabelle("Folgende Tänzer sind in der Datenbank registriert:",
                "%-5s | %-15s | %-15s | %-10s | %-27s%n", new Object[]{"ID", "Vorname",
                        "Nachname", "Geschlecht", "IBAN"},
                taenzerService::taenzerListePruefen);
    }

    /**
     *
     */
    public void veranstaltungenListeAusgeben () {
        helferMenu.ladeUndDruckeTabelle("Folgende Veranstaltungen sind in der Datenbank registriert:",
                "%-5s | %-40s | %-10s%n", new Object[]{"ID", "Titel", "Datum"},
                veranstaltungsservice::veranstaltungListePruefen);
    }

    /**
     *
     */
    public void buchungenListeAusgeben () {
        helferMenu.ladeUndDruckeTabelle("Folgende Buchungen sind in der Datenbank registriert:",
                "%-6s | %-9s | %-11s | %-14s | %-6s%n", new Object[]{"Vat_ID", "Tänzer_ID", "Kleid_ID",
                        "Teil der Teams", "Gebühr"}, buchungsService::buchungenListePruefen);
    }


}