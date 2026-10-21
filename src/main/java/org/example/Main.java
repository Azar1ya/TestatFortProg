package org.example;

import Bedienung.MenueHelfer;
import Bedienung.KonsolenMenu;
import Fachlogik.Kleidungsservice;
import hws.testat.Datenzugriff.KleidungDAO;

public class Main {
    private MenueHelfer menueHelfer;
    private KleidungDAO kleidungDAO;
    private Kleidungsservice kleidungsservice;
    private KonsolenMenu konsolenMenu;

    public Main() {
        this.menueHelfer = new MenueHelfer();
        this.kleidungDAO = new KleidungDAO();
        this.kleidungsservice = new Kleidungsservice(kleidungDAO);
        this.konsolenMenu = new KonsolenMenu(menueHelfer, kleidungsservice);
    }

    void main(String[] args) {
        konsolenMenu.manuellKleidungRegistrieren();
    }
}
