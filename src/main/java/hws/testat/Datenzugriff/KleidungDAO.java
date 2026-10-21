package hws.testat.Datenzugriff;

import Modell.Kleidung;
import org.jetbrains.annotations.NotNull;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KleidungDAO {
    public KleidungDAO() {
    }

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

    public void updateVerfuegbarkeit(@NotNull Connection connection, Long kleidId, boolean verfuegbar) throws SQLException {
        String sql = "UPDATE Kleidung SET Verfuegbarkeit = ? WHERE Kleid_ID = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setBoolean(1, verfuegbar);
            pstmt.setLong(2, kleidId);

            pstmt.executeUpdate();
        }
    }

    public List<Kleidung> ladeAlleKleidung(Connection connection) throws SQLException {
        List<Kleidung> kleidung = new ArrayList<>();

        String sql = "SELECT Kleid_ID, Beschreibung, " +
                "Verfuegbarkeit, Groesse, Geschlecht, " +
                "Kleidungsart, Gruppenkostuem FROM KLEIDUNG";

        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet resultSet = pstmt.executeQuery(sql)){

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
        }
        return kleidung;
    }

}
