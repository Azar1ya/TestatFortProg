package org.example;

import Bedienung.Helfer;
import Bedienung.KonsolenMenu;
import Fachlogik.Kleidungsservice;
import hws.testat.Datenzugriff.KleidungDAO;

public class Main {
    private Helfer helfer;
    private KleidungDAO kleidungDAO;
    private Kleidungsservice kleidungsservice;
    private KonsolenMenu konsolenMenu;

    public Main() {
        this.helfer = new Helfer();
        this.kleidungDAO = new KleidungDAO();
        this.kleidungsservice = new Kleidungsservice(kleidungDAO);
        this.konsolenMenu = new KonsolenMenu(helfer, kleidungsservice);
    }

    void main(String[] args) {
        konsolenMenu.manuellKleidungRegistrieren();
    }
}
