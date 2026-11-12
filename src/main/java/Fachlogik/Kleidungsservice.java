package Fachlogik;

import Modell.Kleidung;

import Datenzugriff.DatabaseManager;
import Datenzugriff.KleidungDAO;

import Exception.GueltigkeitException;
import Exception.KleidungsStatusException;
import Exception.DatenbankException;

import org.jetbrains.annotations.NotNull;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Enthält die Fachlogik und Validierungsregeln für Kleidung,
 * bevor diese an die Datenbank (DAO) weitergegeben oder von dort geladen werden.
 */
@SuppressWarnings("ClassCanBeRecord")
public class Kleidungsservice {
    private final KleidungDAO kleidungDAO;
    public Kleidungsservice(KleidungDAO kleidungDAO) {
        this.kleidungDAO = kleidungDAO;
    }

    /**
     * Überprüft die Fachregeln für ein neues Kleidungsstück
     * (zum einen, dass die Beschreibung nicht leer sein darf), standardisiert die
     * Formatierung der Eingaben und speichert es in der Datenbank.
     *
     * @param kleidung Das zu registrierende Kleidungsstück mit den Benutzereingaben.
     * @throws GueltigkeitException Für den Fall, wenn die Beschreibung leer ist.
     * @throws DatenbankException Falls ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public void registriereKleidung(@NotNull Kleidung kleidung) {

        if (kleidung.getBeschreibung() == null || kleidung.getBeschreibung().isBlank()) {
            throw new GueltigkeitException("Die Beschreibung darf nicht leer sein!");
        }

        if (kleidung.getBeschreibung().trim().length() > 50) {
            throw new GueltigkeitException("Die Beschreibung darf höchstens 50 Zeichen lang sein!");
        }

        kleidungWertePruefen(kleidung);

        kleidung.setBeschreibung(kleidung.getBeschreibung().trim());

        // Es wird die Methode der DAO-Klasse aufgerufen und das Kleidungsstück in der DB gespeichert
        try (Connection conn = DatabaseManager.getConnection()) {
            kleidungDAO.insertKleidung(conn, kleidung);
        }
        catch (SQLException fehler) {
            throw new DatenbankException("Fehler beim Speichern der Kleidung.", fehler);
        }
    }

    /**
     * Sucht nach verfügbaren Kleidungsstücken basierend auf den übergebenen Parametern.
     * Setzt den Suchfilter standardmäßig auf verfügbare Kleidung.
     *
     * @param kleidung Ein Kleidungsstück-Objekt, das als Filterkriterium (Größe, Geschlecht, Art) dient.
     * @throws GueltigkeitException Falls das Kleidungsstück nicht gefunden wird.
     * @throws DatenbankException Falls ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public List<Kleidung> sucheKleidungFuerBuchung(@NotNull Kleidung kleidung) {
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
            throw new DatenbankException("Fehler beim Suchen der Kleidungsliste.", fehler);
        }
    }

    /**
     * Hilfsmethode zur Validierung und Standardisierung der fachlichen Eigenschaften
     * eines Kleidungsstücks (Größe, Geschlecht, Kleidungsart).
     *
     * @param kleidung Das zu prüfende Kleidungsstück.
     * @throws GueltigkeitException Für den Fall, wenn ein Parameter fehlt
     * oder nicht den definierten Fachregeln entspricht.
     * @throws DatenbankException Falls ein Fehler bei der Datenbankkommunikation auftritt.
     */
    private void kleidungWertePruefen (@NotNull Kleidung kleidung) {
        // Die Überprüfung der in dem Objekt gespeicherten Werte vor der übergabe an die DAO-Klasse
        // boolean isGruppenKostüm wird nicht geprüft, da dieser nicht null sein darf und hat Default false

        // 1. Größe prüfen
        if (kleidung.getGroesse() == null || kleidung.getGroesse().isBlank()) {
            throw new GueltigkeitException("Größe darf nicht leer sein!");
        }

        if (!List.of("xs", "s", "m", "l", "xl").contains(kleidung.getGroesse().trim().toLowerCase())) {
            throw new GueltigkeitException("Ungültige Größe!");
        }

        // 2. Geschlecht prüfen
        if (kleidung.getGeschlecht() == null || kleidung.getGeschlecht().isBlank()) {
            throw new GueltigkeitException("Geschlecht darf nicht leer sein!");
        }

        if (!List.of("w", "m").contains(kleidung.getGeschlecht().trim().substring(0, 1).toLowerCase())) {
            throw new GueltigkeitException("Ungültiges Geschlecht!");
        }

        // 3. Kleidungsart prüfen und gleichzeitig auch richtig setzen
        if (kleidung.getKleidungsart() == null || kleidung.getKleidungsart().isBlank()) {
            throw new GueltigkeitException("Kleidungsart darf nicht leer sein!");
        }

        String art = kleidung.getKleidungsart().trim().toLowerCase();

        if (art.startsWith("st")) {
            kleidung.setKleidungsart("Std");
        } else if (art.startsWith("la")) {
            kleidung.setKleidungsart("Lat");
        } else {
            throw new GueltigkeitException("Unbekannte Kleidungsart: Bitte 'Standard' oder 'Latina' angeben.");
        }

        // 4. Die Eingaben der Größe und Geschlechts werden vor der Übergabe an DAO standardisiert
        kleidung.setGroesse(kleidung.getGroesse().trim().toUpperCase());
        kleidung.setGeschlecht(kleidung.getGeschlecht().trim().substring(0, 1).toLowerCase());

    }

    /**
     * Lädt alle Kleidungsstücke aus der Datenbank und prüft, ob der Bestand leer ist.
     *
     * @return Eine Liste aller registrierten Kleidungsstücke.
     * @throws GueltigkeitException Falls sich keine Kleidung in der Datenbank befindet.
     * @throws DatenbankException Falls ein Fehler bei der Datenbankkommunikation auftritt.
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
            throw new DatenbankException("Fehler beim Laden der Kleidungsliste.", fehler);
        }
    }

    /**
     * Validiert und aktualisiert die Verfügbarkeit eines Kleidungsstücks.
     * Es gelten folgende Geschäftsregeln:
     * - Das Kleidungsstück muss unter der übergebenen ID existieren.
     * - Die neue Verfügbarkeit muss sich vom aktuellen Zustand in der Datenbank unterscheiden.
     *
     * @param connection Die aktive Datenbankverbindung.
     * @param kleidung Das Kleidung-Objekt mit der ID und dem neuen Status. Darf nicht null sein.
     * @throws GueltigkeitException Falls eine der Validierungsregeln verletzt wird.
     * @throws DatenbankException Falls ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public void kleidungUpdateVerfuegbarkeit(@NotNull Connection connection,
                                             @NotNull Kleidung kleidung) {
        // Prüfung der Werte
        try {
            Kleidung k1 = kleidungDAO.findeKleidungNachId(connection, kleidung.getKleidID());

            if (k1 == null) {
                throw new GueltigkeitException("Unter der angegebenen ID konnte kein Kleidungsstück gefunden werden.");
            }

            if (k1.isVerfuegbarkeit() == kleidung.isVerfuegbarkeit()) {
                if (k1.isVerfuegbarkeit()) {
                    throw new KleidungsStatusException("Das Kleidungsstück ist bereits als 'verfügbar' markiert.");
                } else {
                    throw new KleidungsStatusException("Das Kleidungsstück ist bereits verliehen und aktuell nicht verfügbar.");
                }
            }
        }
        catch (SQLException fehler) {
            throw new DatenbankException("Fehler beim Laden der Kleidung.", fehler);
        }

        // Update
        try {
            kleidungDAO.updateVerfuegbarkeit(connection, kleidung);
        }
        catch (SQLException fehler) {
            throw new DatenbankException("Fehler bei dem Update der Verfügbarkeit.", fehler);
        }
    }

    /**
     * Baut eine Datenbankverbindung auf und delegiert das Update der Verfügbarkeit an die Hauptmethode.
     *
     * @param kleidung Das Kleidung-Objekt mit der ID und dem neuen Status. Darf nicht null sein.
     * @throws DatenbankException Falls ein Fehler beim Verbindungsaufbau oder Update auftritt.
     */
    public void kleidungUpdateVerfuegbarkeit(@NotNull Kleidung kleidung) {
        try (Connection connection = DatabaseManager.getConnection()){
            kleidungUpdateVerfuegbarkeit(connection, kleidung);
        }
        catch (SQLException fehler) {
            throw new DatenbankException("Fehler beim Update der Verfügbarkeit.", fehler);
        }
    }
}