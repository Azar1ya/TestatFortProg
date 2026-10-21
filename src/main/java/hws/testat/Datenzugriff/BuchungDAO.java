package hws.testat.Datenzugriff;

import Modell.Buchung;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class BuchungDAO {

    public BuchungDAO(){
    }

    public void insertBuchung(@NotNull Connection connection, Long vatId, Long taenzerId, Long kleidId, boolean teilDesTeams, BigDecimal gebuehr) throws SQLException {
        String sql = "INSERT INTO Buchungen (VAT_ID, TAENZER_ID, KLEID_ID, TEILDESTEAMS, GEBUEHR) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, vatId);
            pstmt.setLong(2, taenzerId);
            pstmt.setLong(3, kleidId);
            pstmt.setBoolean(4, teilDesTeams);
            pstmt.setBigDecimal(5, gebuehr);

            pstmt.executeUpdate();
        }
    }
}
