package Fachlogik;

import Datenzugriff.DatabaseManager;
import Datenzugriff.VeranstaltungDAO;
import Exception.GueltigkeitException;
import Modell.Kleidung;
import Modell.Veranstaltung;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class Veranstaltungsservice {
    private final VeranstaltungDAO veranstaltungDAO;

    public Veranstaltungsservice(VeranstaltungDAO veranstaltungDAO) {
        this.veranstaltungDAO = veranstaltungDAO;
    }

    public List<Veranstaltung> veranstaltungListePruefen() {

        try (Connection conn = DatabaseManager.getConnection()) {
            List<Veranstaltung> veranstaltungen = veranstaltungDAO.ladeAlleVeranstaltungen(conn);

            if (veranstaltungen.isEmpty()) {
                throw new GueltigkeitException("Keine Veranstaltungen gefunden.");
            }

            return veranstaltungen;
        }
        catch (SQLException fehler) {
            throw new RuntimeException("Fehler beim Laden der Veranstaltungsliste.", fehler);
        }
    }

    public void registriereVeranstaltung(@org.jetbrains.annotations.NotNull Veranstaltung v) {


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
            throw new RuntimeException("Fehler beim Speichern der Veranstaltung.", fehler);
        }
    }
}
