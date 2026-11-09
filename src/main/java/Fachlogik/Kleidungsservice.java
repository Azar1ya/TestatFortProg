package Fachlogik;

import Modell.Kleidung;
import Datenzugriff.DatabaseManager;
import Datenzugriff.KleidungDAO;
import Exception.GueltigkeitException;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class Kleidungsservice {
    private final KleidungDAO kleidungDAO;
    public Kleidungsservice(KleidungDAO kleidungDAO) {
        this.kleidungDAO = kleidungDAO;
    }

    /**
     * Überprüft die Fachregeln für ein neues Kleidungsstück, standardisiert die
     * Formatierung der Eingaben und speichert es in der Datenbank.
     *
     * @param kleidung Das zu registrierende Kleidungsstück mit den Benutzereingaben.
     * @throws GueltigkeitException Wenn die Eingaben ungültig sind.
     * @throws RuntimeException Wenn ein technischer Fehler beim Speichern in der Datenbank auftritt.
     */
    public void registriereKleidung(@org.jetbrains.annotations.NotNull Kleidung kleidung) {

        if (kleidung.getBeschreibung() == null || kleidung.getBeschreibung().isBlank()) {
            throw new GueltigkeitException("Die Beschreibung darf nicht leer sein!");
        }

        kleidungWertePruefen(kleidung);

        // Es wird die Methode der DAO-Klasse aufgerufen und das Kleidungsstück in der DB gespeichert
        try (Connection conn = DatabaseManager.getConnection()) {
            kleidungDAO.insertKleidung(conn, kleidung);
        }
        catch (SQLException fehler) {
            throw new RuntimeException("Fehler beim Speichern der Kleidung.", fehler);
        }
    }

    /**
     * Sucht nach verfügbaren Kleidungsstücken basierend auf den übergebenen Parametern.
     * Setzt den Suchfilter standardmäßig auf verfügbare Kleidung.
     *
     * @param kleidung Ein Kleidungsstück-Objekt, das als Filterkriterium (Größe, Geschlecht, Art) dient.
     * @throws GueltigkeitException Wenn die Eingaben ungültig sind
     * @throws RuntimeException Wenn ein Datenbankfehler auftritt.
     */
    public List<Kleidung> sucheKleidungFuerBuchung( Kleidung kleidung) {
        kleidung.setVerfuegbarkeit(true);

        kleidungWertePruefen(kleidung);

        try (Connection conn = DatabaseManager.getConnection()) {
            List<Kleidung> kleidungen = kleidungDAO.ladeParametrisierteKleidung(conn, kleidung);

            if (kleidungen.isEmpty()) {
                throw new GueltigkeitException("Keine Kleidung gefunden.");
            }

            return kleidungen;
        }
        catch (SQLException fehler) {
            throw new RuntimeException("Fehler beim Suchen der Kleidung.", fehler);
        }
    }

    /**
     * Hilfsmethode zur Validierung und Standardisierung der fachlichen Eigenschaften
     * eines Kleidungsstücks (Größe, Geschlecht, Kleidungsart).
     *
     * @param kleidung Das zu prüfende Kleidungsstück.
     * @throws GueltigkeitException Wenn ein Parameter fehlt oder nicht den definierten Fachregeln entspricht.
     */
    private void kleidungWertePruefen (Kleidung kleidung) {
        // Die Überprüfung der in dem Objekt gespeicherten Werte vor der übergabe an die DAO-Klasse
        // boolean isGruppenKostüm wird nicht geprüft, da dieser nicht null sein darf und hat Default false
        if (kleidung.getGroesse() == null ||
                !List.of("xs", "s", "m", "l", "xl").contains(kleidung.getGroesse().trim().toLowerCase())) {
            throw new GueltigkeitException("Ungültige Größe!");
        }

        if (kleidung.getGeschlecht() == null ||
                !List.of("w", "m").contains(kleidung.getGeschlecht().trim().substring(0, 1).toLowerCase())) {
            throw new GueltigkeitException("Ungültiges Geschlecht!");
        }

        if (kleidung.getKleidungsart() == null ||
                !List.of("std", "lat").contains(kleidung.getKleidungsart().trim().substring(0, 3).toLowerCase())) {
            throw new GueltigkeitException("Ungültige Kleidungsart!");
        }

        // Die Eingaben der Größe, Geschlechts und Kleidungsartbezeichnung
        // werden vor der Übergabe an DAO standardisiert
        kleidung.setGroesse(kleidung.getGroesse().trim().toUpperCase());
        kleidung.setGeschlecht(kleidung.getGeschlecht().trim().substring(0, 1).toLowerCase());
        kleidung.setKleidungsart(kleidung.getKleidungsart().trim().substring(0, 1).toUpperCase()
                + kleidung.getKleidungsart().trim().substring(1, 3).toLowerCase());

    }

    /**
     *
     * @return
     */
    public List<Kleidung> kleidungListePruefen() {

        try (Connection conn = DatabaseManager.getConnection()) {
            List<Kleidung> kleidung = kleidungDAO.ladeAlleKleidung(conn);

            if (kleidung.isEmpty()) {
                throw new GueltigkeitException("Keine Kleidung gefunden.");
            }

            return kleidung;
        }
        catch (SQLException fehler) {
            throw new RuntimeException("Fehler beim Laden der Kleidungsliste.", fehler);
        }
    }

    /**
     *
     * @param connection
     * @param kleidung
     */
    public void kleidungUpdateVerfuegbarkeit(@org.jetbrains.annotations.NotNull Connection connection,
                                             @org.jetbrains.annotations.NotNull Kleidung kleidung) {
        // Prüfung der Werte
        try {
            Kleidung k1 = kleidungDAO.findeKleidungNachId(connection, kleidung.getKleidID());

            if (k1 == null) {
                throw new GueltigkeitException("Unter der angegebenen ID konnte kein Kleidungsstück gefunden werden.");
            }

            if (k1.isVerfuegbarkeit() == kleidung.isVerfuegbarkeit()) {
                throw new GueltigkeitException("Das Kleidungsstück hat bereits die erwünschte Verfügbarkeit.");
            }
        }
        catch (SQLException fehler) {
            throw new RuntimeException("Fehler beim Laden der Kleidung.", fehler);
        }


        // Update
        try {
            kleidungDAO.updateVerfuegbarkeit(connection, kleidung);
        }
        catch (SQLException fehler) {
            throw new RuntimeException("Fehler bei dem Update der Verfügbarkeit.", fehler);
        }
    }

    /**
     *
     * @param kleidung
     */
    public void kleidungUpdateVerfuegbarkeit(@org.jetbrains.annotations.NotNull Kleidung kleidung) {
        try (Connection connection = DatabaseManager.getConnection()){
            kleidungUpdateVerfuegbarkeit(connection, kleidung);
        }
        catch (SQLException fehler) {
            throw new RuntimeException("Fehler beim Update der Verfügbarkeit.", fehler);
        }
    }
}