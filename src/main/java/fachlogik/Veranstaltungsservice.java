package fachlogik;

import datenzugriff.DatabaseManager;
import datenzugriff.VeranstaltungDAO;

import exception.GueltigkeitException;
import exception.DatenbankException;

import modell.Veranstaltung;

import org.jetbrains.annotations.NotNull;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Enthält die Fachlogik und Validierungsregeln für Veranstaltungen,
 * bevor diese an die Datenbank (DAO) weitergegeben oder von dort geladen werden.
 */
@SuppressWarnings("ClassCanBeRecord")
public class Veranstaltungsservice {
    private final VeranstaltungDAO veranstaltungDAO;

    public Veranstaltungsservice(VeranstaltungDAO veranstaltungDAO) {
        this.veranstaltungDAO = veranstaltungDAO;
    }

    /**
     * Lädt alle Veranstaltungen ohne Filter.
     *
     * @return Eine Liste aller Veranstaltungen.
     * @throws GueltigkeitException Falls aktuell keine Veranstaltungen gefunden wurden.
     * @throws DatenbankException Falls ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public List<Veranstaltung> veranstaltungListePruefen() {
        try (Connection conn = DatabaseManager.getConnection()) {
            List<Veranstaltung> veranstaltungen = veranstaltungDAO.ladeAlleVeranstaltungen(conn);
            if (veranstaltungen.isEmpty()) {
                throw new GueltigkeitException("Keine Veranstaltungen gefunden.");
            }
            return veranstaltungen;
        } catch (SQLException fehler) {
            throw new DatenbankException("Fehler beim Laden der Veranstaltungsliste.", fehler);
        }
    }

    /**
     * Lädt alle Veranstaltungen, die noch gebucht werden können.
     *
     * @return Eine Liste aller buchbaren (Datum liegt mindestens eine Woche in der Zukunft) Veranstaltungen.
     * @throws GueltigkeitException Falls aktuell keine Veranstaltungen mit dem Datum in mindestens einer Woche existieren.
     * @throws DatenbankException Falls ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public List<Veranstaltung> buchbareVeranstaltungenPruefen() {
        try (Connection conn = DatabaseManager.getConnection()) {
            LocalDate fruehestens = LocalDate.now().plusWeeks(1);
            List<Veranstaltung> buchbar = veranstaltungDAO.ladeAlleVeranstaltungen(conn).stream()
                    .filter(v -> !v.getDatum().isBefore(fruehestens))
                    .toList();
            if (buchbar.isEmpty()) {
                throw new GueltigkeitException("Keine buchbaren Veranstaltungen gefunden.");
            }
            return buchbar;
        } catch (SQLException fehler) {
            throw new DatenbankException("Fehler beim Laden der Veranstaltungsliste.", fehler);
        }
    }

    /**
     * Validiert die Eingabedaten einer neuen Veranstaltung und speichert diese bei Gültigkeit.
     * Es gelten folgende Geschäftsregeln:
     * - Der Name der Veranstaltung darf nicht leer sein.
     * - Das Datum muss angegeben werden.
     * - Das Datum muss mindestens 1 Woche in der Zukunft liegen.
     * - Das Datum darf maximal 2 Jahre in der Zukunft liegen.
     *
     * @param v Das zu registrierende Veranstaltung-Objekt.
     * @throws GueltigkeitException Falls eine der Validierungsregeln für Name oder Datum verletzt wird.
     * @throws DatenbankException Falls ein Fehler beim Speichern in der Datenbank auftritt.
     */
    public void registriereVeranstaltung(@NotNull Veranstaltung v) {
        // 1. Titel der Veranstaltung prüfen
        if (v.getVatName() == null || v.getVatName().isBlank()) {
            throw new GueltigkeitException("Das Titelfeld darf nicht leer sein!");
        }

        if (v.getVatName().trim().length() > 50) {
            throw new GueltigkeitException("Der Veranstaltungstitel darf höchstens 50 Zeichen lang sein!");
        }

        // 2. Datum prüfen
        if (v.getDatum() == null) {
            throw new GueltigkeitException("Das Datum darf nicht leer sein!");
        }

        if (v.getDatum().isBefore(LocalDate.now().plusWeeks(1))) {
            throw new GueltigkeitException("Die Veranstaltung darf nicht in der Vergangenheit liegen und" +
                    " muss mindestens 1 Woche vorher erfasst werden!");
        }

        if (v.getDatum().isAfter(LocalDate.now().plusYears(2))) {
            throw new GueltigkeitException("Das Datum der Veranstaltung darf nur innerhalb der nächsten 2 Jahren liegen!");
        }

        v.setVatName(v.getVatName().trim());

        // Es wird die Methode der DAO-Klasse aufgerufen und die erfassten Daten in der DB gespeichert
        try (Connection conn = DatabaseManager.getConnection()) {
            veranstaltungDAO.insertVeranstaltung(conn, v);
        }
        catch (SQLException fehler) {
            throw new DatenbankException("Fehler beim Speichern der Veranstaltung.", fehler);
        }
    }
}
