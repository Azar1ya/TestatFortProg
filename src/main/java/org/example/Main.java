package org.example;

import Bedienung.HelferMenu;
import Bedienung.KonsolenMenu;
import Fachlogik.Kleidungsservice;
import hws.testat.Datenzugriff.KleidungDAO;

public class Main {
    private HelferMenu menuHelfer;
    private KleidungDAO kleidungDAO;
    private Kleidungsservice kleidungsservice;
    private KonsolenMenu konsolenMenu;

    public Main() {
        this.menuHelfer = new HelferMenu();
        this.kleidungDAO = new KleidungDAO();
        this.kleidungsservice = new Kleidungsservice(kleidungDAO);
        this.konsolenMenu = new KonsolenMenu(menuHelfer, kleidungsservice);
    }

    void main(String[] args) {
        konsolenMenu.manuellKleidungRegistrieren();
    }
}
