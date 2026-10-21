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

    public void registriereKleidung(@org.jetbrains.annotations.NotNull Kleidung kleidung) {

        // Die Überprüfung der in dem Objekt gespeicherten Werte vor der übergabe an die DAO-Klasse
        // boolean isGruppenKostüm wird nicht geprüft, da dieser nicht null sein darf und hat Default false
        if (kleidung.getBeschreibung() == null || kleidung.getBeschreibung().isBlank()) {
            throw new IllegalArgumentException("Die Beschreibung darf nicht leer sein!");
        }

        if (kleidung.getGroesse() == null ||
                !List.of("xs", "s", "m", "l", "xl").contains(kleidung.getGroesse().trim().toLowerCase())) {
            throw new IllegalArgumentException("Ungültige Größe!");
        }

        if (kleidung.getGeschlecht() == null ||
                !List.of("w", "m").contains(kleidung.getGeschlecht().trim().substring(0, 1).toLowerCase())) {
            throw new IllegalArgumentException("Ungültiges Geschlecht!");
        }

        if (kleidung.getKleidungsart() == null ||
                !List.of("std", "lat").contains(kleidung.getKleidungsart().trim().substring(0, 3).toLowerCase())) {
            throw new IllegalArgumentException("Ungültige Kleidungsart!");
        }

        // Die Eingaben der Größe, Geschlechts und Kleidungsartbezeichnung
        // werden vor der Übergabe an DAO standardisiert
        kleidung.setGroesse(kleidung.getGroesse().trim().toUpperCase());
        kleidung.setGeschlecht(kleidung.getGeschlecht().trim().substring(0, 1).toLowerCase());
        kleidung.setKleidungsart(kleidung.getKleidungsart().trim().substring(0, 1).toUpperCase()
                + kleidung.getKleidungsart().trim().substring(1, 3).toLowerCase());

        // Es wird die Methode der DAO-Klasse aufgerufen und das Kleidungsstück in der DB gespeichert
        try (Connection conn = DatabaseManager.getConnection()) {
            kleidungDAO.insertKleidung(conn, kleidung);
        }
        catch (SQLException fehler) {
            throw  new RuntimeException("Fehler beim Speichern der Kleidung.", fehler);
        }
    }
}
