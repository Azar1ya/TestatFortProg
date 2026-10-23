package org.example;

import Bedienung.HelferMenu;
import Bedienung.KonsolenMenu;

import Modell.Buchung;
import Modell.Kleidung;
import Modell.Taenzer;
import Modell.Veranstaltung;

import Datenzugriff.BuchungDAO;
import Datenzugriff.TaenzerDAO;
import Datenzugriff.VeranstaltungDAO;
import Datenzugriff.KleidungDAO;

import Fachlogik.AusleiheService;
import Fachlogik.Kleidungsservice;
import Fachlogik.TaenzerService;
import Fachlogik.Veranstaltungsservice;

public class Main {
    private HelferMenu menuHelfer;
    private KonsolenMenu konsolenMenu;

    private Veranstaltung veranstaltung;
    private Taenzer taenzer;
    private Buchung buchung;
    private Kleidung kleidung;

    private KleidungDAO kleidungDAO;
    private VeranstaltungDAO veranstaltungDAO;
    private TaenzerDAO taenzerDAO;
    private BuchungDAO buchungDAO;

    private Kleidungsservice kleidungsservice;
    private TaenzerService taenzerService;
    private Veranstaltungsservice veranstaltungsservice;
    private AusleiheService ausleiheService;

    public Main() {
        this.veranstaltung = new Veranstaltung();
        this.taenzer = new Taenzer();
        this.buchung = new Buchung();
        this.kleidung = new Kleidung();

        this.kleidungDAO = new KleidungDAO();
        this.taenzerDAO = new TaenzerDAO();
        this.veranstaltungDAO = new VeranstaltungDAO();
        this.buchungDAO = new BuchungDAO();

        this.kleidungsservice = new Kleidungsservice(kleidungDAO);
        this.taenzerService = new TaenzerService(taenzerDAO);
        this.veranstaltungsservice = new Veranstaltungsservice(veranstaltungDAO);
        this.ausleiheService = new AusleiheService(kleidungDAO, buchungDAO);

        this.menuHelfer = new HelferMenu();
        this.konsolenMenu = new KonsolenMenu(menuHelfer, kleidungsservice, taenzerService,
                veranstaltungsservice, ausleiheService, veranstaltung,
                buchung, taenzer, kleidung);
    }

    void main(String[] args) {
        // konsolenMenu.manuellKleidungRegistrieren();
        konsolenMenu.kleidungListeAusgeben();
        konsolenMenu.taenzerListeAusgeben();
        konsolenMenu.veranstaltungenListeAusgeben();
        konsolenMenu.buchungenListeAusgeben();
    }
}
