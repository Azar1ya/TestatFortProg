package org.example;

import Bedienung.HelferMenu;
import Bedienung.KonsolenMenu;
import Fachlogik.Kleidungsservice;
import hws.testat.Datenzugriff.KleidungDAO;

public class Main {
    private HelferMenu menueHelfer;
    private KleidungDAO kleidungDAO;
    private Kleidungsservice kleidungsservice;
    private KonsolenMenu konsolenMenu;

    public Main() {
        this.menueHelfer = new HelferMenu();
        this.kleidungDAO = new KleidungDAO();
        this.kleidungsservice = new Kleidungsservice(kleidungDAO);
        this.konsolenMenu = new KonsolenMenu(menueHelfer, kleidungsservice);
    }

    void main(String[] args) {
        konsolenMenu.manuellKleidungRegistrieren();
    }
}
