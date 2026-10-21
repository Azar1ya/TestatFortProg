package hws.testat.Datenzugriff;

import Modell.Buchung;
import org.jetbrains.annotations.NotNull;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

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
}
