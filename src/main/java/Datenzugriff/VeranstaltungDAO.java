package Datenzugriff;

import Modell.Kleidung;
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
}
