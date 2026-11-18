package messung;

import datenzugriff.BuchungDAO;
import datenzugriff.DatabaseManager;
import datenzugriff.KleidungDAO;
import datenzugriff.TaenzerDAO;
import datenzugriff.VeranstaltungDAO;

import fachlogik.BuchungsService;
import fachlogik.Kleidungsservice;

import modell.Buchung;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Reproduzierbare Messung der Laufzeit von {@link BuchungsService#erstelleBuchung(Buchung)}.
 * <p>
 * Fragestellung, Testdaten, Vorgehen und Ergebnis sind in docs/Messung.md dokumentiert.
 * Start: Methode <code>main</code> ausführen (zum Beispiel in IntelliJ per Run). Die Messung verwendet
 * ausschließlich die In-Memory-Datenbank und berührt die Datei-Datenbank der Anwendung nicht.
 */
public class LaufzeitMessung {

    private static final int[] ANZAHLEN = {50, 100, 200, 400};
    private static final int WIEDERHOLUNGEN = 5;
    private static final int AUFWAERM_ANZAHL = 50;
    private static final int VERANSTALTUNG_BUCHBAR = 5;
    private static final int BUCHUNGEN_IN_TESTDATEN = 5;

    /**
     * Führt den Aufwärmlauf und alle Messläufe aus und gibt eine Markdown-Tabelle auf der Konsole aus.
     *
     * @param args Kommandozeilenargumente (werden nicht verwendet).
     */
    public static void main(String[] args) throws Exception {
        DatabaseManager.aktiviereTestModus();
        try {
            // Aufwärmlauf: Klassenladen und JIT-Kompilierung sollen die Messung nicht verfälschen
            messeLaufzeitNanos(AUFWAERM_ANZAHL);

            System.out.println("| Buchungen (n) | Median gesamt (ms) | Median pro Buchung (µs) | Min (ms) | Max (ms) |");
            System.out.println("|---|---|---|---|---|");
            for (int anzahl : ANZAHLEN) {
                List<Long> laeufe = new ArrayList<>();
                for (int i = 0; i < WIEDERHOLUNGEN; i++) {
                    laeufe.add(messeLaufzeitNanos(anzahl));
                }
                Collections.sort(laeufe);

                double medianMs = laeufe.get(laeufe.size() / 2) / 1_000_000.0;
                double minMs = laeufe.getFirst() / 1_000_000.0;
                double maxMs = laeufe.getLast() / 1_000_000.0;
                double proBuchungMikros = medianMs * 1000.0 / anzahl;

                System.out.printf("| %d | %.1f | %.1f | %.1f | %.1f |%n",
                        anzahl, medianMs, proBuchungMikros, minMs, maxMs);
            }
        } finally {
            DatabaseManager.deaktiviereTestModus();
        }
    }

    /**
     * Baut die Datenbank neu auf, legt die Messdaten an und misst die Zeit für das Erstellen von
     * {@code anzahl} Buchungen. Der Aufbau der Daten gehört nicht zur gemessenen Zeit.
     *
     * @param anzahl Die Anzahl der zu erstellenden Buchungen.
     * @return Die gemessene Zeit in Nanosekunden.
     */
    private static long messeLaufzeitNanos(int anzahl) throws SQLException {
        datenbankNeuAufbauen();
        int[] taenzerIds = legeTaenzerAn(anzahl);
        int[] kleidIds = legeKleidungAn(anzahl);

        KleidungDAO kleidungDAO = new KleidungDAO();
        BuchungsService service = new BuchungsService(new BuchungDAO(), new TaenzerDAO(), kleidungDAO,
                new VeranstaltungDAO(), new Kleidungsservice(kleidungDAO));

        long start = System.nanoTime();
        for (int i = 0; i < anzahl; i++) {
            Buchung buchung = new Buchung(VERANSTALTUNG_BUCHBAR, taenzerIds[i], kleidIds[i]);
            buchung.setTeilDesTeams(false);
            service.erstelleBuchung(buchung);
        }
        long dauer = System.nanoTime() - start;

        int erwartet = BUCHUNGEN_IN_TESTDATEN + anzahl;
        int tatsaechlich = zaehleBuchungen();
        if (tatsaechlich != erwartet) {
            throw new IllegalStateException("Ungültige Messung: erwartet " + erwartet
                    + " Buchungen, vorhanden " + tatsaechlich);
        }
        return dauer;
    }

    /** Setzt die In-Memory-Datenbank zurück und lädt Schema und Testdaten. */
    private static void datenbankNeuAufbauen() throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DROP ALL OBJECTS");
            stmt.execute("RUNSCRIPT FROM 'classpath:schema.sql' CHARSET 'UTF-8'");
            stmt.execute("RUNSCRIPT FROM 'classpath:testdata.sql' CHARSET 'UTF-8'");
        }
    }

    /**
     * Legt {@code anzahl} männliche Tänzer an und liefert ihre IDs.
     * Die Zahl wird aus einem int-Wert direkt in das SQL eingesetzt (kein Benutzereingabe-Risiko).
     */
    private static int[] legeTaenzerAn(int anzahl) throws SQLException {
        String einfuegen = "INSERT INTO Taenzer (Vorname, Nachname, Geschlecht, IBAN) "
                + "SELECT 'Mess', 'Taenzer' || X, 'm', 'DE89370400440532013000' FROM SYSTEM_RANGE(1, " + anzahl + ")";
        return legeAnUndLiesIds(einfuegen,
                "SELECT Taenzer_ID FROM Taenzer WHERE Vorname = 'Mess' ORDER BY Taenzer_ID", anzahl);
    }

    /** Legt {@code anzahl} freie Einzelkostüme (männlich, S, Standard) an und liefert ihre IDs. */
    private static int[] legeKleidungAn(int anzahl) throws SQLException {
        String einfuegen = "INSERT INTO Kleidung (Beschreibung, Groesse, Geschlecht, Kleidungsart, Gruppenkostuem) "
                + "SELECT 'Messkleid' || X, 'S', 'm', 'Std', false FROM SYSTEM_RANGE(1, " + anzahl + ")";
        return legeAnUndLiesIds(einfuegen,
                "SELECT Kleid_ID FROM Kleidung WHERE Beschreibung LIKE 'Messkleid%' ORDER BY Kleid_ID", anzahl);
    }

    private static int[] legeAnUndLiesIds(String einfuegen, String idAbfrage, int anzahl) throws SQLException {
        int[] ids = new int[anzahl];
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(einfuegen);
            try (ResultSet rs = stmt.executeQuery(idAbfrage)) {
                int i = 0;
                while (rs.next()) {
                    ids[i++] = rs.getInt(1);
                }
            }
        }
        return ids;
    }

    private static int zaehleBuchungen() throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Buchungen")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}