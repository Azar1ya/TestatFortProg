package hws.testat.Datenzugriff;

import Modell.Kleidung;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class KleidungDAO {
    public KleidungDAO() {
    }

    public void insertKleidung(Connection connection, Kleidung k) throws SQLException {
        String sql = "INSERT INTO Kleidung (Beschreibung, Groesse, Geschlecht, Kleidungsart, Gruppenkostuem) " +
                "VALUES (?, ?, ?, ?, ?)";

        // Verwendung von try-with-resources
        try (PreparedStatement pstmt = connection.prepareStatement(sql)){
            pstmt.setString(1, k.getBeschreibung());
            pstmt.setString(2, k.getGroesse());
            pstmt.setString(3, k.getGeschlecht());
            pstmt.setString(4, k.getKleidungsart());
            pstmt.setBoolean(5, k.isGruppenKostuem());

            pstmt.executeUpdate();
        }
    }

    public void updateVerfuegbarkeit(Connection connection, Kleidung k) throws SQLException {
        String sql = "UPDATE Kleidung SET Verfuegbarkeit = ? WHERE Kleid_ID = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setBoolean(1, k.isVerfuegbarkeit());
            pstmt.setLong(2, k.getKleidID());

            pstmt.executeUpdate();
        }
    }

    // --- ДОБАВЛЕННЫЙ МЕТОД ---
    public Kleidung findeKleidungNachId(Connection connection, int kleidId) throws SQLException {
        String sql = "SELECT * FROM Kleidung WHERE Kleid_ID = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, kleidId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Kleidung(
                            rs.getInt("Kleid_ID"),
                            rs.getString("Beschreibung"),
                            rs.getBoolean("Verfuegbarkeit"),
                            rs.getString("Groesse"),
                            rs.getString("Geschlecht"),
                            rs.getString("Kleidungsart"),
                            rs.getBoolean("Gruppenkostuem")
                    );
                }
            }
        }
        return null; // Если платье не найдено
    }
}
