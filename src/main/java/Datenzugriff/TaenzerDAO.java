package Datenzugriff;

import Modell.Taenzer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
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
}