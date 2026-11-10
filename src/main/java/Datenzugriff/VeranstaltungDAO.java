package Datenzugriff;

import org.jetbrains.annotations.NotNull;
import Modell.Veranstaltung;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Stellt Datenbankoperationen (CRUD) für die Entität 'Veranstaltung' bereit.
 */
public class VeranstaltungDAO {

    /**
     * Lädt alle Veranstaltungen aus der Datenbank, die mindestens eine Woche in der Zukunft liegen.
     *
     * @param connection Die aktive Datenbankverbindung.
     * @return Eine Liste der kommenden Veranstaltungen.
     * @throws SQLException Für den Fall, wenn ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public List<Veranstaltung> ladeAlleVeranstaltungen(@NotNull Connection connection) throws SQLException {
        List<Veranstaltung> veranstaltungen = new ArrayList<>();

        String sql = "SELECT * FROM VERANSTALTUNGEN WHERE Datum >= ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)){

            LocalDate inEinerWoche = LocalDate.now().plusWeeks(1);
            pstmt.setDate(1, Date.valueOf(inEinerWoche));

            try (ResultSet resultSet = pstmt.executeQuery()){
                while (resultSet.next()) {
                    int vatID = resultSet.getInt("vat_ID");
                    String vatName = resultSet.getString("vat_Name");
                    LocalDate datum = resultSet.getDate("Datum").toLocalDate();

                    Veranstaltung veranstaltung = new Veranstaltung(vatID, vatName, datum);

                    veranstaltungen.add(veranstaltung);
                }
            }
        }
        return veranstaltungen;
    }

    /**
     * Speichert eine neue Veranstaltung in der Datenbank.
     *
     * @param connection Die aktive Datenbankverbindung.
     * @param v Das zu speichernde Veranstaltungsobjekt.
     * @throws SQLException Für den Fall, wenn ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public void insertVeranstaltung(@NotNull Connection connection,
                                    @NotNull Veranstaltung v) throws SQLException {
        String sql = "INSERT INTO VERANSTALTUNGEN (VAT_Name, Datum)" + "VALUES (?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)){
            pstmt.setString(1, v.getVatName());
            pstmt.setObject(2, v.getDatum());

            pstmt.executeUpdate();
        }
    }

    /**
     * Sucht eine Veranstaltung anhand ihrer ID.
     *
     * @param conn Die aktive Datenbankverbindung.
     * @param veranstaltungID Die ID der gesuchten Veranstaltung.
     * @return Die gefundene Veranstaltung oder null, falls keine Veranstaltung mit dieser ID existiert.
     * @throws SQLException Für den Fall, wenn ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public Veranstaltung findeVeranstaltungNachId(@NotNull Connection conn, int veranstaltungID) throws SQLException {
        String sql = "SELECT * FROM VERANSTALTUNGEN WHERE VAT_ID = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, veranstaltungID);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Veranstaltung veranstaltung = new Veranstaltung();
                    veranstaltung.setVatID(rs.getInt("vat_ID"));
                    return veranstaltung;
                }
            }
        }
        return null;
    }
}
