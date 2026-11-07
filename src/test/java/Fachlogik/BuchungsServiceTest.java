package Fachlogik;

import Modell.Buchung;
import Modell.Kleidung;
import Datenzugriff.BuchungDAO;
import Datenzugriff.DatabaseManager;
import Datenzugriff.KleidungDAO;
import Datenzugriff.VeranstaltungDAO;
import Datenzugriff.TaenzerDAO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import module java.sql;

import static org.junit.jupiter.api.Assertions.*;

public class BuchungsServiceTest {

    private KleidungDAO kleidungDAO;
    private BuchungDAO buchungDAO;
    private VeranstaltungDAO veranstaltungDAO;
    private TaenzerDAO taenzerDAO;
    private Kleidungsservice kleidungsservice;

    private BuchungsService buchungsService;

    @BeforeEach

    void setUp() {
        // Hier werden die Objekte vor JEDEM Test neu erzeugt!
        kleidungDAO = new KleidungDAO();
        buchungDAO = new BuchungDAO();
        veranstaltungDAO = new VeranstaltungDAO();
        taenzerDAO = new TaenzerDAO();
        kleidungsservice = new Kleidungsservice(kleidungDAO);
        buchungsService = new BuchungsService(kleidungDAO, buchungDAO,
                taenzerDAO, veranstaltungDAO, kleidungsservice);
    }

    @Test
    @DisplayName("Шаг 1: Инициализация схемы и проверка UPDATE")
    void testDirectUpdateOnly() throws Exception {
        try (Connection conn = DatabaseManager.getTestConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Сначала СОЗДАЕМ таблицы и ЗАПОЛНЯЕМ данными
            executeScript(stmt, "schema.sql");
            executeScript(stmt, "data.sql");

            // 2. Выполняем UPDATE костюма №1
            try (PreparedStatement updateStmt = conn.prepareStatement(
                    "UPDATE Kleidung SET Verfuegbarkeit = false WHERE Kleid_ID = 1")) {
                int rowsUpdated = updateStmt.executeUpdate();
                assertEquals(1, rowsUpdated, "В базе должна обновиться ровно 1 строка для Kleid_ID = 1!");
            }

            // 3. Сразу проверяем результат SELECT-запросом в том же соединении
            try (ResultSet rs = stmt.executeQuery("SELECT Verfuegbarkeit FROM Kleidung WHERE Kleid_ID = 1")) {
                assertTrue(rs.next(), "Платье с ID = 1 должно быть в базе!");
                boolean verfuegbar = rs.getBoolean("Verfuegbarkeit");
                assertFalse(verfuegbar, "Verfuegbarkeit в базе должна стать false!");
            }
        }
    }

    @Test
    @DisplayName("Шаг 2: Успешная выдача костюма через Сервис")
    void testErfolgreicheAusleiheService() throws Exception {
        // ВОТ ЗДЕСЬ создаётся переменная conn!
        try (Connection conn = DatabaseManager.getTestConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Создаем структуру и вставляем данные в это соединение
            executeScript(stmt, "schema.sql");
            executeScript(stmt, "data.sql");

            // 2. Передаем conn в ваш сервис!
            int vatId = 1;
            int taenzerId = 3;
            int kleidId = 3; // Берем свободное платье из data.sql

            Buchung buchung = new Buchung(vatId, taenzerId, kleidId);

            buchungsService.erstelleBuchung(buchung);

            // 3. Проверяем результат В ТОМ ЖЕ СОЕДИНЕНИИ conn
            Kleidung kleidung = kleidungDAO.findeKleidungNachId(conn, kleidId);

            assertNotNull(kleidung, "Костюм должен быть найден!");
            assertFalse(kleidung.isVerfuegbarkeit(), "Verfuegbarkeit должна измениться на false!");
        }
    }

    private void executeScript(Statement stmt, String scriptName) throws Exception {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(scriptName)) {
            if (is != null) {
                String fullSql = new String(is.readAllBytes(), StandardCharsets.UTF_8);

                //Alle Arten von Kommentaren aus der SQL-Datei entfernen
                String sqlWithoutComments = fullSql.replaceAll("--.*", "")
                        .replaceAll("/\\*.*?\\*/", "");

                //Wir unterteilen das Skript anhand von ';' in einzelne SQL-Befehle.
                String[] sqlStatements = sqlWithoutComments.split(";");

                for (String sql : sqlStatements) {
                    String trimmedSql = sql.trim();
                    if (!trimmedSql.isEmpty()) {
                        stmt.execute(trimmedSql);
                    }
                }
            } else {
                System.err.println("Fehler: Datei " + scriptName + " ist nicht gefunden in resources!");
            }
        }
    }
}