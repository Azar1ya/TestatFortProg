package Fachlogik;

import Modell.Kleidung;
import hws.testat.Datenzugriff.DatabaseManager;
import hws.testat.Datenzugriff.KleidungDAO;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class Kleidungsservice {
    private KleidungDAO kleidungDAO;
    public Kleidungsservice(KleidungDAO kleidungDAO) {
        this.kleidungDAO = kleidungDAO;
    }

    public void registriereKleidung(Kleidung kleidung) {
        if (kleidung.getBeschreibung() == null || kleidung.getBeschreibung().isBlank()) {
            throw new IllegalArgumentException("Die Beschreibung darf nicht leer sein!");
        }

        if (kleidung.getGroesse() == null ||
                !List.of("xs", "s", "m", "l", "xl").contains(kleidung.getGroesse().trim().toLowerCase())) {
            throw new IllegalArgumentException("Ungültige Größe!");
        }

        if (kleidung.getGeschlecht() == null || !List.of("w", "m").contains(kleidung.getGeschlecht().trim().toLowerCase())) {
            throw new IllegalArgumentException("Ungültiges Geschlecht!");
        }

        if (kleidung.getKleidungsart() == null || !List.of("std", "lat").contains(kleidung.getKleidungsart().trim().toLowerCase())) {
            throw new IllegalArgumentException("Ungültige Kleidungsart!");
        }

        kleidung.setGroesse(kleidung.getGroesse().trim().toUpperCase());
        kleidung.setGeschlecht(kleidung.getGeschlecht().trim().toLowerCase());
        kleidung.setKleidungsart(kleidung.getKleidungsart().trim().substring(0, 1).toUpperCase()
                + kleidung.getKleidungsart().trim().substring(1).toLowerCase());

        try (Connection conn = DatabaseManager.getConnection()) {
            kleidungDAO.insertKleidung(conn, kleidung);
        }
        catch (SQLException fehler) {
            throw  new RuntimeException("Fehler beim Speichern der Kleidung.", fehler);
        }
    }
}
