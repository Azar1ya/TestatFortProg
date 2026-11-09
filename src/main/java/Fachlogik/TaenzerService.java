package Fachlogik;

import Datenzugriff.DatabaseManager;
import Modell.Taenzer;
import Datenzugriff.TaenzerDAO;
import Exception.GueltigkeitException;
import org.jetbrains.annotations.NotNull;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import org.iban4j.*;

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

    public void registriereTaenzer(@org.jetbrains.annotations.NotNull Taenzer taenzer) {

        if (taenzer.getVorname() == null || taenzer.getVorname().isBlank()) {
            throw new GueltigkeitException("Vorname darf nicht leer sein.");
        }

        if (taenzer.getNachname() == null || taenzer.getNachname().isBlank()) {
            throw new GueltigkeitException("Nachname darf nicht leer sein.");
        }

        if (taenzer.getGeschlecht() == null ||
                !List.of("w", "m").contains(taenzer.getGeschlecht().trim().substring(0, 1).toLowerCase())) {
            throw new GueltigkeitException("Ungültiges Geschlecht!");
        }

        if (taenzer.getIban() == null || taenzer.getIban().isBlank()) {
            throw new GueltigkeitException("Iban darf nicht leer sein.");
        }

        if (!taenzer.getIban().replaceAll("\\s+", "").toUpperCase().startsWith("DE")) {
            throw new GueltigkeitException("Es werden nur deutsche Kontoverbindungen " +
                    "(IBAN muss mit DE beginnen) akzeptiert.");
        }

        try {
            IbanUtil.validate(taenzer.getIban().replaceAll("\\s+", ""));
        }
        catch (Iban4jException fehler) {
            throw new GueltigkeitException("Die eingegebene IBAN ist ungültig.");
        }

        taenzer.setGeschlecht(taenzer.getGeschlecht().trim().substring(0, 1).toLowerCase());
        taenzer.setIban(taenzer.getIban().replaceAll("\\s+", "").toUpperCase());

        try (Connection conn = DatabaseManager.getConnection()) {
            taenzerDAO.insertTaenzer(conn, taenzer);
        }
        catch (SQLException fehler) {
            throw new RuntimeException("Fehler beim erfassen neuer Tänzer.", fehler);
        }
    }

    public Taenzer getTaenzer(Taenzer taenzer) {
        try (Connection conn = DatabaseManager.getConnection()){
            Taenzer gefundenerTaenzer = taenzerDAO.findeTaenzerNachId(conn, taenzer.getTaenzerID());

            if (gefundenerTaenzer == null) {
                throw new GueltigkeitException("Ein Tänzer mit dieser ID existiert nicht.");
            }

            return gefundenerTaenzer;
        }
        catch (SQLException fehler) {
            throw new RuntimeException("Fehler beim Laden der Tänzer.", fehler);
        }
    }
}
