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

/**
 * Stellt Datenbankoperationen (CRUD) für die Entität 'Kleidung' bereit.
 */
public class KleidungDAO {
    public KleidungDAO() {
    }

    /**
     * Fügt ein neues Kleidungsstück in die Datenbank ein.
     *
     * @param connection Die aktive Datenbankverbindung.
     * @param k Das zu speichernde Kleidung-Objekt.
     * @throws SQLException Für den Fall, wenn ein Fehler bei der Datenbankkommunikation auftritt.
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
     * Aktualisiert den Verfügbarkeitsstatus eines bestehenden Kleidungsstücks.
     *
     * @param connection Die aktive Datenbankverbindung.
     * @param kleidung Das Kleidung-Objekt mit der ID und dem neuen Verfügbarkeitsstatus.
     * @throws SQLException Für den Fall, wenn ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public void updateVerfuegbarkeit(@NotNull Connection connection, @NotNull Kleidung kleidung) throws SQLException {
        String sql = "UPDATE Kleidung SET Verfuegbarkeit = ? WHERE Kleid_ID = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setBoolean(1, kleidung.isVerfuegbarkeit());
            pstmt.setInt(2, kleidung.getKleidID());
            pstmt.executeUpdate();
        }
    }

    /**
     * Sucht ein spezifisches Kleidungsstück anhand seiner ID in der Datenbank.
     *
     * @param conn Die aktive Datenbankverbindung.
     * @param kleidId Die ID des gesuchten Kleidungsstücks.
     * @return Das gefundene Kleidung-Objekt oder null, falls keine Kleidung mit dieser ID existiert.
     * @throws SQLException Für den Fall, wenn ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public Kleidung findeKleidungNachId(@NotNull Connection conn, int kleidId) throws SQLException {
        String sql = "SELECT * FROM Kleidung WHERE Kleid_ID = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, kleidId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Kleidung kleidung = new Kleidung();
                    kleidung.setKleidID(rs.getInt("Kleid_ID"));
                    kleidung.setVerfuegbarkeit(rs.getBoolean("Verfuegbarkeit"));
                    kleidung.setGroesse(rs.getString("Groesse"));
                    return kleidung;
                }
            }
        }
        return null;
    }

    /**
     * Lädt den gesamten Kleidungsbestand aus der Datenbank.
     *
     * @param connection Die aktive Datenbankverbindung.
     * @return Eine Liste aller Kleidungsstücke. Ist die Tabelle leer, wird eine leere Liste zurückgegeben.
     * @throws SQLException Für den Fall, wenn ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public List<Kleidung> ladeAlleKleidung(@NotNull Connection connection) throws SQLException {
        String sql = "SELECT * FROM KLEIDUNG";

        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet resultSet = pstmt.executeQuery()){

            return kleidungBefuellen(resultSet);
        }
    }

    /**
     * Sucht nach Kleidungsstücken, die exakt den Eigenschaften des übergebenen Filter-Objekts entsprechen.
     *
     * @param connection Die aktive Datenbankverbindung.
     * @param k Ein Kleidung-Objekt, dessen Attribute (Größe, Geschlecht etc.) als Filterkriterien dienen.
     * @return Eine Liste aller passenden Kleidungsstücke. Gibt es keine passende Kleidungsstücke,
     * wird eine leere Liste zurückgegeben.
     * @throws SQLException Für den Fall, wenn ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public List<Kleidung> ladeParametrisierteKleidung (@NotNull Connection connection, @NotNull Kleidung k) throws SQLException {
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
     * Hilfsmethode: Konvertiert die Zeilen eines SQL-ResultSets in eine Liste von Kleidung-Objekten.
     *
     * @param resultSet Das auszuwertende Datenbankergebnis.
     * @return Eine Liste der extrahierten Kleidung-Objekte.
     * @throws SQLException Für den Fall, wenn ein Fehler bei der Datenbankkommunikation auftritt.
     */
    private List<Kleidung> kleidungBefuellen (@NotNull ResultSet resultSet) throws SQLException {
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
