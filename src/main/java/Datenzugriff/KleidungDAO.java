package Datenzugriff;

import Modell.Kleidung;
import org.jetbrains.annotations.NotNull;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KleidungDAO {
    public KleidungDAO() {
    }

    /**
     *
     * @param connection
     * @param k
     * @throws SQLException
     */
    public void insertKleidung(@NotNull Connection connection, @NotNull Kleidung k) throws SQLException {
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

    /**
     *
     * @param connection
     * @param kleidung
     * @throws SQLException
     */
    public void updateVerfuegbarkeit(@NotNull Connection connection, Kleidung kleidung) throws SQLException {
        String sql = "UPDATE Kleidung SET Verfuegbarkeit = ? WHERE Kleid_ID = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setBoolean(1, kleidung.isVerfuegbarkeit());
            pstmt.setInt(2, kleidung.getKleidID());
            pstmt.executeUpdate();
        }
    }

    /**
     *
     * @param conn
     * @param kleidId
     * @return
     * @throws SQLException
     */
    public Kleidung findeKleidungNachId(Connection conn, int kleidId) throws SQLException {
        String sql = "SELECT * FROM Kleidung WHERE Kleid_ID = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, kleidId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Kleidung kleidung = new Kleidung();
                    kleidung.setKleidID(rs.getInt("Kleid_ID"));
                    kleidung.setVerfuegbarkeit(rs.getBoolean("Verfuegbarkeit"));
                    return kleidung;
                }
            }
        }
        return null; // Wenn das Kleid nicht gefunden wird
    }

    /**
     *
     * @param connection
     * @return
     * @throws SQLException
     */
    public List<Kleidung> ladeAlleKleidung(Connection connection) throws SQLException {
        String sql = "SELECT * FROM KLEIDUNG";

        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet resultSet = pstmt.executeQuery()){

            return kleidungBefuellen(resultSet);
        }
    }

    /**
     *
     * @param connection
     * @param k
     * @return
     * @throws SQLException
     */
    public List<Kleidung> ladeParametrisierteKleidung (Connection connection, Kleidung k) throws SQLException {
        String sql =  "SELECT * FROM KLEIDUNG WHERE Verfuegbarkeit = ? and Groesse = ? and" +
                " Geschlecht = ? and Kleidungsart = ? and Gruppenkostuem = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)){
            pstmt.setBoolean(1, k.isVerfuegbarkeit());
            pstmt.setString(2, k.getGroesse());
            pstmt.setString(3, k.getGeschlecht());
            pstmt.setString(4, k.getKleidungsart());
            pstmt.setBoolean(5, k.isGruppenKostuem());

            try (ResultSet rs = pstmt.executeQuery()){
                return kleidungBefuellen(rs);
            }
        }
    }

    /**
     *
     * @param resultSet
     * @return
     * @throws SQLException
     */
    private List<Kleidung> kleidungBefuellen (ResultSet resultSet) throws SQLException {
        List<Kleidung> kleidung = new ArrayList<>();

        while (resultSet.next()) {
            int id = resultSet.getInt("kleid_ID");
            String beschreibung = resultSet.getString("beschreibung");
            boolean verfuegbar = resultSet.getBoolean("Verfuegbarkeit");
            String groesse = resultSet.getString("Groesse");
            String geschlecht = resultSet.getString("Geschlecht");
            String kleidungsart = resultSet.getString("Kleidungsart");
            boolean gruppe = resultSet.getBoolean("Gruppenkostuem");

            Kleidung kleid = new Kleidung(id, beschreibung, verfuegbar, groesse,
                    geschlecht, kleidungsart, gruppe);

            kleidung.add(kleid);
        }
        return kleidung;
    }

}
