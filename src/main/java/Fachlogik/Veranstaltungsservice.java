package Fachlogik;

import Datenzugriff.DatabaseManager;
import Datenzugriff.VeranstaltungDAO;

import Exception.GueltigkeitException;
import Exception.DatenbankException;

import Modell.Veranstaltung;

import org.jetbrains.annotations.NotNull;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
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
     * Lädt alle Veranstaltungen, filtriert alle die früher als in einer Woche stehende aus
     * und prüft, ob der Veranstaltungskalender leer ist.
     *
     * @return Eine Liste aller gefundenen Veranstaltungen.
     * @throws GueltigkeitException Falls aktuell keine Veranstaltungen in mindestens einer Woche
     * in der Datenbank existieren.
     * @throws RuntimeException Falls ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public List<Veranstaltung> veranstaltungListePruefen() {

        try (Connection conn = DatabaseManager.getConnection()) {
            List<Veranstaltung> veranstaltungen = veranstaltungDAO.ladeAlleVeranstaltungen(conn);

            List<Veranstaltung> veranstaltungs = new ArrayList<>();
            for (Veranstaltung v : veranstaltungen) {
                if (!v.getDatum().isBefore(LocalDate.now().plusWeeks(1))) {
                    veranstaltungs.add(v);
                }
            }

            if (veranstaltungs.isEmpty()) {
                throw new GueltigkeitException("Keine Veranstaltungen gefunden.");
            }

            return veranstaltungs;
        }
        catch (SQLException fehler) {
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
     * @throws RuntimeException Falls ein Fehler beim Speichern in der Datenbank auftritt.
     */
    public void registriereVeranstaltung(@NotNull Veranstaltung v) {


        if (v.getVatName() == null || v.getVatName().isBlank()) {
            throw new GueltigkeitException("Das Titelfeld darf nicht leer sein!");
        }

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

        // Es wird die Methode der DAO-Klasse aufgerufen und die erfassten Daten in der DB gespeichert
        try (Connection conn = DatabaseManager.getConnection()) {
            veranstaltungDAO.insertVeranstaltung(conn, v);
        }
        catch (SQLException fehler) {
            throw new DatenbankException("Fehler beim Speichern der Veranstaltung.", fehler);
        }
    }
}
