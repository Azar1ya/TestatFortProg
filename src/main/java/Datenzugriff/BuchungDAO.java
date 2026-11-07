package Datenzugriff;

import Modell.Buchung;
import Modell.Taenzer;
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

    public Buchung findeBuchungNachId(Connection conn, int buchung_ID) throws SQLException {
        String sql = "SELECT * FROM BUCHUNGEN WHERE BUCHUNG_ID = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, buchung_ID);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Buchung buchung = new Buchung();
                    buchung.setBuchungID(rs.getInt("Buchung_ID"));
                    return buchung;
                }
            }
        }
        return null;
    }

    public Buchung findeBuchungNachTaenzerUndVAT(Connection conn, Buchung buchung) throws SQLException {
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