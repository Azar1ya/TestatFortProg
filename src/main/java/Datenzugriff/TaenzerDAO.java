package Datenzugriff;

import Modell.Taenzer;
import org.jetbrains.annotations.NotNull;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TaenzerDAO {

    public List<Taenzer> ladeAlleTaenzer(Connection connection) throws SQLException {
        List<Taenzer> taenzers = new ArrayList<>();

        String sql = "SELECT * FROM Taenzer";

        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet resultSet = pstmt.executeQuery()){

            while (resultSet.next()) {
                int taenzerID = resultSet.getInt("taenzer_ID");
                String vorname = resultSet.getString("vorname");
                String nachname = resultSet.getString("nachname");
                String geschlecht = resultSet.getString("geschlecht");
                String iban = resultSet.getString("iban");

                Taenzer taenzer = new Taenzer(taenzerID, vorname, nachname, geschlecht, iban);

                taenzers.add(taenzer);
            }
        }
        return taenzers;
    }

    public void insertTaenzer(@NotNull Connection connection, @NotNull Taenzer t) throws SQLException {
        String sql = "INSERT INTO TAENZER (vorname, nachname, geschlecht, iban) " +
                "VALUES (?, ?, ?, ?)";

        // Verwendung von try-with-resources
        try (PreparedStatement pstmt = connection.prepareStatement(sql)){
            pstmt.setString(1, t.getVorname());
            pstmt.setString(2, t.getNachname());
            pstmt.setString(3, t.getGeschlecht());
            pstmt.setString(4, t.getIban());

            pstmt.executeUpdate();
        }
    }

    public Taenzer findeTaenzerNachId(Connection conn, int taenzerID) throws SQLException {
        String sql = "SELECT * FROM TAENZER WHERE TAENZER_ID = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, taenzerID);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Taenzer taenzer = new Taenzer();
                    taenzer.setTaenzerID(rs.getInt("Taenzer_ID"));
                    taenzer.setVorname(rs.getString("vorname"));
                    taenzer.setNachname(rs.getString("nachname"));
                    taenzer.setGeschlecht(rs.getString("geschlecht"));
                    taenzer.setIban(rs.getString("iban"));
                    return taenzer;
                }
            }
        }
        return null;
    }
}