package org.example;

import Bedienung.HelferMenu;
import Bedienung.KonsolenMenu;
import Datenzugriff.TaenzerDAO;
import Fachlogik.Kleidungsservice;
import Datenzugriff.KleidungDAO;
import Fachlogik.TaenzerService;

public class Main {
    private HelferMenu menuHelfer;
    private KleidungDAO kleidungDAO;
    private Kleidungsservice kleidungsservice;
    private KonsolenMenu konsolenMenu;
    private TaenzerDAO taenzerDAO;
    private TaenzerService taenzerService;

    public Main() {
        this.menuHelfer = new HelferMenu();
        this.kleidungDAO = new KleidungDAO();
        this.taenzerDAO = new TaenzerDAO();
        this.kleidungsservice = new Kleidungsservice(kleidungDAO);
        this.taenzerService = new TaenzerService(taenzerDAO);
        this.konsolenMenu = new KonsolenMenu(menuHelfer, kleidungsservice, taenzerService);
    }

    void main(String[] args) {
        // konsolenMenu.manuellKleidungRegistrieren();
        // konsolenMenu.kleidungListeAusgeben();
        konsolenMenu.taenzerListeAusgeben();
    }
}
