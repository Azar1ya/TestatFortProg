package datenzugriff;

import modell.Buchung;

import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Stellt Datenbankoperationen (CRUD) für die Entität 'Buchung' bereit.
 */
public class BuchungDAO {

    public BuchungDAO(){
    }

    /**
     * Speichert eine neue Buchung in der Datenbank.
     *
     * @param connection Die aktive Datenbankverbindung.
     * @param b Das zu speichernde Buchung-Objekt.
     * @throws SQLException Für den Fall, wenn ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public void insertBuchung(@NotNull Connection connection, @NotNull Buchung b) throws SQLException {
        String sql = "INSERT INTO Buchungen (VAT_ID, TAENZER_ID, KLEID_ID, TEILDESTEAMS, GEBUEHR) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, b.getVatID());
            pstmt.setInt(2, b.getTaenzerID());
            pstmt.setInt(3, b.getKleidID());
            pstmt.setBoolean(4, b.isTeilDesTeams());
            pstmt.setBigDecimal(5, b.getGebuehr());

            pstmt.executeUpdate();
        }
    }

    /**
     * Lädt alle vorhandenen Buchungen aus der Datenbank.
     *
     * @param connection Die aktive Datenbankverbindung.
     * @return Eine Liste aller Buchungen. Ist die Tabelle leer, wird eine leere Liste zurückgegeben.
     * @throws SQLException Für den Fall, wenn ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public List<Buchung> ladeAlleBuchungen(@NotNull Connection connection) throws SQLException {
        List<Buchung> buchungen = new ArrayList<>();

        String sql = "SELECT * FROM BUCHUNGEN";

        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet resultSet = pstmt.executeQuery()){

            while (resultSet.next()) {
                int buchungID = resultSet.getInt("BUCHUNG_ID");
                int vatID = resultSet.getInt("VAT_ID");
                int taenzerID = resultSet.getInt("TAENZER_ID");
                int kleidID = resultSet.getInt("KLEID_ID");
                boolean teilDesTeams = resultSet.getBoolean("TEILDESTEAMS");
                BigDecimal gebuehr = resultSet.getBigDecimal("GEBUEHR");

                Buchung buchung = new Buchung(buchungID, vatID, taenzerID, kleidID, teilDesTeams, gebuehr);

                buchungen.add(buchung);
            }
        }
        return buchungen;
    }

    /**
     * Prüft, ob für die angegebene Kombination aus Tänzer und Veranstaltung bereits eine Buchung existiert.
     *
     * @param conn Die aktive Datenbankverbindung.
     * @param buchung Ein Buchung-Objekt, das die zu prüfende Taenzer-ID und Veranstaltung-ID enthält.
     * @return Die gefundene Buchung, falls der Tänzer bereits angemeldet ist, ansonsten null.
     * @throws SQLException Für den Fall, wenn ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public Buchung findeBuchungNachTaenzerUndVAT(@NotNull Connection conn, @NotNull Buchung buchung) throws SQLException {
        String sql = "SELECT * FROM BUCHUNGEN WHERE Taenzer_ID = ? and VAT_ID = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, buchung.getTaenzerID());
            pstmt.setInt(2, buchung.getVatID());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Buchung buchung1 = new Buchung();
                    buchung1.setBuchungID(rs.getInt("Buchung_ID"));
                    return buchung1;
                }
            }
        }
        return null;
    }
}