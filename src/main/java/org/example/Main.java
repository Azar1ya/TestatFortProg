package org.example;

import bedienung.*;
import datenzugriff.*;
import exception.DatenbankException;
import fachlogik.*;

/**
 * Die Hauptklasse der Anwendung.
 * Beinhaltet den Einstiegspunkt (Composition Root) des Programms.
 */
public class Main {

    /**
     * Initialisiert die gesamte Anwendungsarchitektur (DAOs, Services, Menüs)
     * mittels Dependency Injection und startet das Hauptmenü.
     *
     * @param args Kommandozeilenargumente (werden in dieser Anwendung nicht verwendet).
     */
    void main(String[] args) {
        // 1. Allererster Schritt: Datenbank initialisieren
        // (UPD: Wir können nicht System.exit in @initialisiereDatenbank testen)
        try {
            DatabaseManager.initialisiereDatenbank();
        } catch (DatenbankException e) {
            System.err.println(e.getMessage() + e.getCause());
            System.exit(1);
        }

        // 2. DAO-Klassen
        KleidungDAO kleidungDAO = new KleidungDAO();
        TaenzerDAO taenzerDAO = new TaenzerDAO();
        VeranstaltungDAO veranstaltungDAO = new VeranstaltungDAO();
        BuchungDAO buchungDAO = new BuchungDAO();

        // 3. Service-Klassen
        Kleidungsservice kleidungsservice = new Kleidungsservice(kleidungDAO);
        TaenzerService taenzerService = new TaenzerService(taenzerDAO);
        Veranstaltungsservice veranstaltungsservice = new Veranstaltungsservice(veranstaltungDAO);
        BuchungsService buchungsService = new BuchungsService(buchungDAO, taenzerDAO, kleidungDAO,
                veranstaltungDAO, kleidungsservice);

        // 4. Bedienung-Klassen
        HelferMenu helferMenu = new HelferMenu();
        VeranstaltungsMenu veranstaltungsMenu = new VeranstaltungsMenu(helferMenu, veranstaltungsservice);
        TaenzerMenu taenzerMenu = new TaenzerMenu(helferMenu, taenzerService);
        KleidungsMenu kleidungsMenu = new KleidungsMenu(helferMenu, kleidungsservice);
        BuchungsMenu buchungsMenu = new BuchungsMenu(helferMenu, taenzerMenu, kleidungsMenu,
                veranstaltungsMenu, buchungsService);
        HauptMenu hauptMenu = new HauptMenu(helferMenu, buchungsMenu,
                taenzerMenu, kleidungsMenu, veranstaltungsMenu);

        // 5. Menü
        hauptMenu.startHaupt();
    }
}
