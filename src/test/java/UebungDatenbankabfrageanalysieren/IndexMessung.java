package UebungDatenbankabfrageanalysieren;

import datenzugriff.KleidungDAO;
import modell.Kleidung;

import org.h2.tools.RunScript;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

/**
 * Misst, wie sich ein Index auf die parametrisierte Kleidungssuche auswirkt
 * (Übung "Datenbankabfrage analysieren", Variante A: Index-Tuning).
 * <p>
 * Ablauf: Messdatenbank aufbauen, Testdaten erzeugen, Suche ohne Index messen,
 * Index anlegen, Suche mit Index messen und prüfen, dass beide Läufe dieselben Treffer liefern.
 * <p>
 * Die Messung läuft auf einer eigenen In-Memory-Datenbank und berührt weder
 * die Anwendungsdaten noch die Testdaten aus data.sql.
 */
public class IndexMessung {
    private static final String[] GROESSEN = {"XS", "S", "M", "L", "XL"};
    private static final String[] GESCHLECHTER = {"w", "m"};
    private static final String[] ARTEN = {"Std", "Lat"};

    // Eigene In-Memory-Datenbank; sie existiert, solange die Verbindung offen ist
    private static final String JDBC_URL = "jdbc:h2:mem:messung";
    private static final int ANZAHL_KLEIDUNG = 10_000;

    // Fester Seed, damit bei jedem Lauf dieselben Testdaten entstehen
    private static final long SEED = 42;
    private static final int AUFWAERM_LAEUFE = 50;
    private static final int MESS_LAEUFE = 500;

    // Dieselbe WHERE-Bedingung wie in KleidungDAO.ladeParametrisierteKleidung
    private static final String SUCH_SQL = "SELECT * FROM KLEIDUNG WHERE Verfuegbarkeit = ? "
            + "AND Groesse = ? AND Geschlecht = ? AND Kleidungsart = ? AND Gruppenkostuem = ?";

    /**
     * Führt die komplette Messung aus und gibt alle Ergebnisse auf der Konsole aus.
     *
     * @throws SQLException bei einem Datenbankfehler
     * @throws IOException wenn schema.sql nicht gelesen werden kann
     */
    void main() throws SQLException, IOException {
        try (Connection conn = DriverManager.getConnection(JDBC_URL)) {
            System.out.println("Verbunden!");

            ladeSchema(conn);
            erzeugeKleidung(conn, ANZAHL_KLEIDUNG);
            System.out.println("Zeilen in Kleidung: " + zaehleKleidung(conn));

            Kleidung filter = erzeugeFilter();
            KleidungDAO dao = new KleidungDAO();

            // 1. Vorher-Messung
            System.out.println("\n=== Vorher (ohne Index) ===");
            messe(conn, dao, filter);
            List<Kleidung> vorher = dao.ladeParametrisierteKleidung(conn, filter);
            System.out.println("Treffer vorher: " + vorher.size());

            // 2. Index anlegen und Nachher-Messung
            legeIndexAn(conn);
            System.out.println("\n=== Nachher (mit Index) ===");
            messe(conn, dao, filter);
            List<Kleidung> nachher = dao.ladeParametrisierteKleidung(conn, filter);
            System.out.println("Treffer nachher: " + nachher.size());

            // 3. Korrektheit vergleichen
            vergleiche(vorher, nachher);
        }
    }

    /**
     * Baut das Schema der Anwendung in der Messdatenbank auf.
     * schema.sql wird aus dem Classpath geladen, damit die Messung auf jedem Rechner
     * und in der CI läuft (kein fester Dateipfad).
     *
     * @param conn Verbindung zur Messdatenbank
     * @throws SQLException bei einem Fehler im SQL-Skript
     * @throws IOException wenn schema.sql nicht gefunden oder gelesen werden kann
     */
    private static void ladeSchema(Connection conn) throws SQLException, IOException {
        try (InputStream in = IndexMessung.class.getResourceAsStream("/schema.sql")) {
            if (in == null) {
                throw new FileNotFoundException("schema.sql nicht im Classpath gefunden.");
            }
            RunScript.execute(conn, new InputStreamReader(in, StandardCharsets.UTF_8));
        }
    }

    /**
     * Fügt reproduzierbare Testkleidung ein. Die Werte entsprechen dem Format, in dem
     * der Kleidungsservice sie speichert (z. B. Größe "M", Geschlecht "w", Art "Std").
     * Das Einfügen erfolgt als Batch in einer Transaktion.
     *
     * @param conn Verbindung zur Messdatenbank
     * @param anzahl Anzahl der zu erzeugenden Kleidungsstücke
     * @throws SQLException bei einem Datenbankfehler (die Transaktion wird dann zurückgerollt)
     */
    static void erzeugeKleidung(Connection conn, int anzahl) throws SQLException {
        Random random = new Random(SEED);
        String sql = "INSERT INTO Kleidung (Beschreibung, Verfuegbarkeit, Groesse, "
                + "Geschlecht, Kleidungsart, Gruppenkostuem) VALUES (?, ?, ?, ?, ?, ?)";

        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= anzahl; i++) {
                ps.setString(1, "Testkleid " + i);
                ps.setBoolean(2, random.nextInt(10) < 8); // ca. 80 % verfügbar
                ps.setString(3, GROESSEN[random.nextInt(GROESSEN.length)]);
                ps.setString(4, GESCHLECHTER[random.nextInt(GESCHLECHTER.length)]);
                ps.setString(5, ARTEN[random.nextInt(ARTEN.length)]);
                ps.setBoolean(6, random.nextBoolean());
                ps.addBatch();
            }
            ps.executeBatch();
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    /**
     * Zählt die Kleidungsstücke in der Messdatenbank (Kontrolle der Testdaten).
     *
     * @param conn Verbindung zur Messdatenbank
     * @return Anzahl der Zeilen in der Tabelle Kleidung
     * @throws SQLException bei einem Datenbankfehler
     */
    private static int zaehleKleidung(Connection conn) throws SQLException {
        try (PreparedStatement st = conn.prepareStatement("SELECT COUNT(*) FROM KLEIDUNG");
             ResultSet rs = st.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /**
     * Erstellt den Suchfilter, der in der Messung verwendet wird.
     * Er liefert bei den erzeugten Daten einige hundert Treffer.
     *
     * @return Filter: verfügbar, Größe M, weiblich, Standard, kein Gruppenkostüm
     */
    private static Kleidung erzeugeFilter() {
        Kleidung filter = new Kleidung();
        filter.setVerfuegbarkeit(true);
        filter.setGroesse("M");
        filter.setGeschlecht("w");
        filter.setKleidungsart("Std");
        filter.setGruppenKostuem(false);
        return filter;
    }

    /**
     * Legt den Index über die Suchspalten an.
     *
     * @param conn Verbindung zur Messdatenbank
     * @throws SQLException bei einem Datenbankfehler
     */
    private static void legeIndexAn(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE INDEX idx_kleidung_suche ON Kleidung "
                    + "(Groesse, Geschlecht, Kleidungsart, Gruppenkostuem, Verfuegbarkeit)");
        }
    }

    /**
     * Gibt den Ausführungsplan (EXPLAIN ANALYZE) aus und misst die Laufzeit der Suche.
     * Die Aufwärmläufe werden nicht gemessen, weil die ersten Aufrufe wegen der JVM langsamer sind.
     *
     * @param conn Verbindung zur Messdatenbank
     * @param dao DAO, dessen Suche gemessen wird
     * @param filter Suchfilter
     * @throws SQLException bei einem Datenbankfehler
     */
    static void messe(Connection conn, KleidungDAO dao, Kleidung filter) throws SQLException {
        // 1. Plan ausgeben (mit denselben Parametern wie die gemessene Suche)
        try (PreparedStatement st = conn.prepareStatement("EXPLAIN ANALYZE " + SUCH_SQL)) {
            st.setBoolean(1, filter.isVerfuegbarkeit());
            st.setString(2, filter.getGroesse());
            st.setString(3, filter.getGeschlecht());
            st.setString(4, filter.getKleidungsart());
            st.setBoolean(5, filter.isGruppenKostuem());

            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    System.out.println("Plan: " + rs.getString(1));
                }
            }
        }

        // 2. Aufwärmen (nicht gemessen)
        for (int i = 1; i <= AUFWAERM_LAEUFE; i++) {
            dao.ladeParametrisierteKleidung(conn, filter);
        }

        // 3. Messen
        long start = System.nanoTime();
        for (int i = 1; i <= MESS_LAEUFE; i++) {
            dao.ladeParametrisierteKleidung(conn, filter);
        }
        long dauer = System.nanoTime() - start;

        System.out.println("Gesamtzeit: " + dauer / 1_000_000 + " ms für " + MESS_LAEUFE + " Suchen");
        System.out.println("Pro Suche: " + dauer / MESS_LAEUFE / 1000 + " µs");
    }

    /**
     * Prüft, dass die Suche vor und nach dem Index dieselben Kleidungsstücke liefert.
     * Verglichen wird als Menge, weil die Reihenfolge ohne ORDER BY nicht garantiert ist.
     *
     * @param vorher Treffer ohne Index
     * @param nachher Treffer mit Index
     */
    private static void vergleiche(List<Kleidung> vorher, List<Kleidung> nachher) {
        boolean gleicheAnzahl = vorher.size() == nachher.size();
        boolean gleicheMenge = new HashSet<>(vorher).equals(new HashSet<>(nachher));

        System.out.println("\n=== Korrektheit ===");
        System.out.println("Gleiche Trefferzahl: " + gleicheAnzahl);
        System.out.println("Gleiche Treffer (unabhängig von der Reihenfolge): " + gleicheMenge);
    }
}