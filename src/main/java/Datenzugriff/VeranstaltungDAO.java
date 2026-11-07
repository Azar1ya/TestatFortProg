package Datenzugriff;

import Modell.Buchung;
import org.jetbrains.annotations.NotNull;
import Modell.Veranstaltung;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VeranstaltungDAO {

    public List<Veranstaltung> ladeAlleVeranstaltungen(Connection connection) throws SQLException {
        List<Veranstaltung> veranstaltungen = new ArrayList<>();

        String sql = "SELECT * FROM VERANSTALTUNGEN";

        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet resultSet = pstmt.executeQuery()){

            while (resultSet.next()) {
                int vatID = resultSet.getInt("vat_ID");
                String vatName = resultSet.getString("vat_Name");
                LocalDate datum = resultSet.getDate("Datum").toLocalDate();

                Veranstaltung veranstaltung = new Veranstaltung(vatID, vatName, datum);

                veranstaltungen.add(veranstaltung);
            }
        }
        return veranstaltungen;
    }

    /**
     *
     * @param connection
     * @param v
     * @throws SQLException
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

    public Veranstaltung findeVeranstaltungNachId(Connection conn, int veranstaltungID) throws SQLException {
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
