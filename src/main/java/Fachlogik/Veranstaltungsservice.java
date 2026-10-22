package Fachlogik;

import Datenzugriff.DatabaseManager;
import Datenzugriff.VeranstaltungDAO;
import Exception.GueltigkeitException;
import Modell.Veranstaltung;

import java.sql.Connection;
import java.sql.SQLException;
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
}
