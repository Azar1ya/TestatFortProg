package fachlogik;

import datenzugriff.DatabaseManager;
import datenzugriff.TaenzerDAO;

import exception.GueltigkeitException;
import exception.DatenbankException;

import modell.Taenzer;

import org.jetbrains.annotations.NotNull;
import org.iban4j.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Enthält die Fachlogik und Validierungsregeln für Tänzer,
 * bevor diese an die Datenbank (DAO) weitergegeben oder von dort geladen werden.
 */
@SuppressWarnings("ClassCanBeRecord")
public class TaenzerService {
    private final TaenzerDAO taenzerDAO;

    public TaenzerService(TaenzerDAO taenzerDAO) {
        this.taenzerDAO = taenzerDAO;
    }

    /**
     * Lädt alle Tänzer aus der Datenbank und prüft, ob die Liste leer ist.
     *
     * @return Eine Liste aller Tänzer.
     * @throws GueltigkeitException Falls sich aktuell keine Tänzer in der Datenbank befinden.
     * @throws DatenbankException Falls ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public List<Taenzer> taenzerListePruefen() {

        try (Connection conn = DatabaseManager.getConnection()) {
            List<Taenzer> taenzer = taenzerDAO.ladeAlleTaenzer(conn);

            if (taenzer.isEmpty()) {
                throw new GueltigkeitException("Keine Tänzer gefunden.");
            }

            return taenzer;
        }
        catch (SQLException fehler) {
            throw new DatenbankException("Fehler beim Laden der Tänzerliste.", fehler);
        }
    }

    /**
     * Validiert die Eingabedaten eines neuen Tänzers und speichert diese bei Gültigkeit.
     * Es gelten folgende Geschäftsregeln:
     * - Der Vorname/Nachname oder die IBAN dürfen nicht leer sein.
     * - Geschlecht soll einen gültigen Wert ('w' oder 'm') sein.
     * - Die IBAN muss mit 'DE' beginnen und das gültige Format haben.
     *
     * @param taenzer Das zu prüfende und speichernde Taenzer-Objekt. Darf nicht null sein.
     * @throws GueltigkeitException Falls eine der Validierungsregeln verletzt wird.
     * @throws DatenbankException Falls ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public void registriereTaenzer(@NotNull Taenzer taenzer) {

        // 1. Vorname prüfen
        if (taenzer.getVorname() == null || taenzer.getVorname().isBlank()) {
            throw new GueltigkeitException("Vorname darf nicht leer sein.");
        }

        if (taenzer.getVorname().trim().length() > 30) {
            throw new GueltigkeitException("Der Vorname darf höchstens 30 Zeichen lang sein.");
        }

        // 2. Nachname prüfen
        if (taenzer.getNachname() == null || taenzer.getNachname().isBlank()) {
            throw new GueltigkeitException("Nachname darf nicht leer sein.");
        }

        if (taenzer.getNachname().trim().length() > 30) {
            throw new GueltigkeitException("Der Nachname darf höchstens 30 Zeichen lang sein.");
        }

        // 3. Geschlecht prüfen
        if (taenzer.getGeschlecht() == null || taenzer.getGeschlecht().isBlank()) {
            throw new GueltigkeitException("Geschlecht darf nicht leer sein.");
        }

        if (!List.of("w", "m").contains(taenzer.getGeschlecht().trim().substring(0, 1).toLowerCase())) {
            throw new GueltigkeitException("Ungültiges Geschlecht!");
        }

        // 4. IBAN prüfen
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

        // 5. Eingaben vereinheitlichen
        taenzer.setVorname(taenzer.getVorname().trim());
        taenzer.setNachname(taenzer.getNachname().trim());
        taenzer.setGeschlecht(taenzer.getGeschlecht().trim().substring(0, 1).toLowerCase());
        taenzer.setIban(taenzer.getIban().replaceAll("\\s+", "").toUpperCase());

        // 6. Tänzer speichern
        try (Connection conn = DatabaseManager.getConnection()) {
            taenzerDAO.insertTaenzer(conn, taenzer);
        }
        catch (SQLException fehler) {
            throw new DatenbankException("Fehler beim erfassen neuer Tänzer.", fehler);
        }
    }

    /**
     * Sucht einen bestimmten Tänzer anhand der ID in der Datenbank und prüft, ob er existiert.
     *
     * @param taenzer Ein Taenzer-Objekt, das die gesuchte ID enthält. Darf nicht null sein.
     * @return Das vollständige, aus der Datenbank geladene Taenzer-Objekt.
     * @throws GueltigkeitException Falls kein Tänzer mit der übergebenen ID existiert.
     * @throws DatenbankException Falls ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public Taenzer getTaenzer(@NotNull Taenzer taenzer) {
        try (Connection conn = DatabaseManager.getConnection()){
            Taenzer gefundenerTaenzer = taenzerDAO.findeTaenzerNachId(conn, taenzer.getTaenzerID());

            if (gefundenerTaenzer == null) {
                throw new GueltigkeitException("Ein Tänzer mit dieser ID existiert nicht.");
            }

            return gefundenerTaenzer;
        }
        catch (SQLException fehler) {
            throw new DatenbankException("Datenbankfehler beim Laden der Tänzer.", fehler);
        }
    }

    /**
     * Löscht einen Tänzer aus der Datenbank, sofern dieser keine aktiven Buchungen hat.
     *
     * @param taenzer Ein Taenzer-Objekt, das die zu löschende ID enthält. Darf nicht null sein.
     * @throws GueltigkeitException Wenn der Tänzer nicht existiert oder aufgrund
     * aktiver Buchungen (Fremdschlüssel) nicht gelöscht werden darf.
     * @throws DatenbankException Falls ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public void taenzerLoeschen(@NotNull Taenzer taenzer) {
        try (Connection conn = DatabaseManager.getConnection()) {
            // 1. Prüfen, ob der Tänzer überhaupt existiert
            Taenzer taenzer1 = taenzerDAO.findeTaenzerNachId(conn, taenzer.getTaenzerID());
            if (taenzer1 == null) {
                throw new GueltigkeitException("Ein Tänzer mit dieser ID existiert nicht.");
            }

            // 2. Löschen versuchen
            taenzerDAO.deleteTaenzer(conn, taenzer.getTaenzerID());

        } catch (SQLException fehler) {
            // Jeder SQL-Fehler hat einen normierten "SQLState" Code
            // Codes, die mit "23" beginnen (wie 23503), stehen für Constraint-Verletzungen (Fremdschlüssel)
            if (fehler.getSQLState() != null && fehler.getSQLState().startsWith("23")) {
                throw new GueltigkeitException("Löschen abgelehnt: Der Tänzer hat noch eine aktive Buchung und darf nicht gelöscht werden.");
            } else {
                // Für alle anderen echten Systemfehler (Datenbank offline, Syntax-Fehler etc.)
                throw new DatenbankException("Datenbankfehler beim Löschen des Tänzers: " + fehler.getMessage(), fehler);
            }
        }
    }
}
