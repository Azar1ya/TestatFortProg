package Fachlogik;

import Datenzugriff.DatabaseManager;
import Modell.Taenzer;
import Datenzugriff.TaenzerDAO;
import Exception.GueltigkeitException;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class TaenzerService {
    private final TaenzerDAO taenzerDAO;

    public TaenzerService(TaenzerDAO taenzerDAO) {
        this.taenzerDAO = taenzerDAO;
    }

    public List<Taenzer> taenzerListePruefen() {

        try (Connection conn = DatabaseManager.getConnection()) {
            List<Taenzer> taenzer = taenzerDAO.ladeAlleTaenzer(conn);

            if (taenzer.isEmpty()) {
                throw new GueltigkeitException("Keine Tänzer gefunden.");
            }

            return taenzer;
        }
        catch (SQLException fehler) {
            throw new RuntimeException("Fehler beim Laden der Tänzerliste.", fehler);
        }
    }
}
