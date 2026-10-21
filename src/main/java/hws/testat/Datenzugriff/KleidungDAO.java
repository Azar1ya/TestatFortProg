package hws.testat.Datenzugriff;

import Modell.Kleidung;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

// TODO automatische Erstellung von DB und Verbindung zu dieser
public class KleidungDAO {
    public KleidungDAO() {
    }

    public void insertKleidung(Connection connection, Kleidung k) throws SQLException {
        String sql = "INSERT INTO Kleidung (Beschreibung, Groesse, Geschlecht, Kleidungsart, Gruppenkostuem) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)){
            pstmt.setString(1, k.getBeschreibung());
            pstmt.setString(2, k.getGroesse());
            pstmt.setString(3, k.getGeschlecht());
            pstmt.setString(4, k.getKleidungsart());
            pstmt.setBoolean(5, k.isGruppenKostuem());

            pstmt.executeUpdate();
        }
    }
}
