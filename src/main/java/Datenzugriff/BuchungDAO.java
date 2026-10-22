package Datenzugriff;

import Modell.Buchung;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BuchungDAO {

    public BuchungDAO(){
    }

    public void insertBuchung(@NotNull Connection connection, Buchung b) throws SQLException {
        String sql = "INSERT INTO Buchungen (VAT_ID, TAENZER_ID, KLEID_ID, TEILDESTEAMS, GEBUEHR) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, b.getVatID());
            pstmt.setLong(2, b.getTaenzerID());
            pstmt.setLong(3, b.getKleidID());
            pstmt.setBoolean(4, b.isTeilDesTeams());
            pstmt.setBigDecimal(5, b.getGebuehr());

            pstmt.executeUpdate();
        }
    }

    public List<Buchung> ladeAlleBuchungen(Connection connection) throws SQLException {
        List<Buchung> buchungen = new ArrayList<>();

        String sql = "SELECT * FROM BUCHUNGEN";

        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet resultSet = pstmt.executeQuery()){

            while (resultSet.next()) {
                int vatID = resultSet.getInt("VAT_ID");
                int taenzerID = resultSet.getInt("TAENZER_ID");
                int kleidID = resultSet.getInt("KLEID_ID");
                boolean teilDesTeams = resultSet.getBoolean("TEILDESTEAMS");
                BigDecimal gebuehr = resultSet.getBigDecimal("GEBUEHR");

                Buchung buchung = new Buchung(vatID, taenzerID, kleidID, teilDesTeams, gebuehr);

                buchungen.add(buchung);
            }
        }
        return buchungen;
    }
}