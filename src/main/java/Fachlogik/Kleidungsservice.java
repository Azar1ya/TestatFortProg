package Fachlogik;
import Modell.Kleidung;
import hws.testat.Datenzugriff.DatabaseManager;
import hws.testat.Datenzugriff.KleidungDAO;

import java.sql.Connection;
import java.sql.SQLException;
public class Kleidungsservice {

    private KleidungDAO kleidungDAO;
    public Kleidungsservice(KleidungDAO kleidungDAO) {
        this.kleidungDAO = kleidungDAO;
    }

    public void registriereKleidung(Kleidung kleidung) {
        String beschreibung = kleidung.getBeschreibung();
        if (beschreibung != null && !beschreibung.isBlank()) {
            try (Connection conn = DatabaseManager.getConnection()) {
                kleidungDAO.insertKleidung(conn, kleidung);
            }
            catch (SQLException fehler) {
                throw new RuntimeException("Fehler beim Speichern der Kleidung.", fehler);
            }
        }

        else {
            throw new IllegalArgumentException("Die Beschreibung darf nicht leer sein!");
        }

    }

} 