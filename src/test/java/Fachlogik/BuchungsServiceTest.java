package Fachlogik;

import Modell.Buchung;
import Modell.Kleidung;
import Datenzugriff.BuchungDAO;
import Datenzugriff.DatabaseManager;
import Datenzugriff.KleidungDAO;
import Datenzugriff.VeranstaltungDAO;
import Datenzugriff.TaenzerDAO;

import org.junit.jupiter.api.*;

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
        // Der Testmodus wird gesetzt, was sicherstellt, dass die Testverbindung
        // und nicht 'normale' Verbindung verwendet wird
        DatabaseManager.aktiviereTestModus();

        // Hier werden die Objekte vor JEDEM Test neu erzeugt!
        kleidungDAO = new KleidungDAO();
        buchungDAO = new BuchungDAO();
        veranstaltungDAO = new VeranstaltungDAO();
        taenzerDAO = new TaenzerDAO();
        kleidungsservice = new Kleidungsservice(kleidungDAO);
        buchungsService = new BuchungsService(buchungDAO,
                taenzerDAO, kleidungDAO, veranstaltungDAO, kleidungsservice);
    }

    /**
     * Wird genau EINMAL ausgeführt, nachdem alle Tests dieser Klasse durchgelaufen sind.
     * (Im Gegensatz zu @AfterEach, das nach JEDEM einzelnen Test läuft.)
     * Hier wird der Testmodus wieder ausgeschaltet, damit er nicht in andere
     * Testklassen oder spätere Programmteile derselben JVM "durchsickert".
     */
    @AfterAll
    static void tearDownAll() {
        // Zurück zum Normalbetrieb: getConnection() nutzt wieder die Datei-DB
        DatabaseManager.deaktiviereTestModus();
    }

    @Test
    @DisplayName("Шаг 1: Инициализация схемы и проверка UPDATE")
    void testDirectUpdateOnly() throws Exception {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Сначала СОЗДАЕМ таблицы и ЗАПОЛНЯЕМ данными
            executeScript(stmt, "schema.sql");
            executeScript(stmt, "data.sql");

            // 2. Выполняем UPDATE костюма №2
            try (PreparedStatement updateStmt = conn.prepareStatement(
                    "UPDATE Kleidung SET Verfuegbarkeit = false WHERE Kleid_ID = 2")) {
                int rowsUpdated = updateStmt.executeUpdate();
                assertEquals(1, rowsUpdated, "В базе должна обновиться ровно 1 строка для Kleid_ID = 2!");
            }

            // 3. Сразу проверяем результат SELECT-запросом в том же соединении
            try (ResultSet rs = stmt.executeQuery("SELECT Verfuegbarkeit FROM Kleidung WHERE Kleid_ID = 2")) {
                assertTrue(rs.next(), "Платье с ID = 2 должно быть в базе!");
                boolean verfuegbar = rs.getBoolean("Verfuegbarkeit");
                assertFalse(verfuegbar, "Verfuegbarkeit в базе должна стать false!");
            }
        }
    }

    @Test
    @DisplayName("Шаг 2: Успешная выдача костюма через Сервис")
    void testErfolgreicheAusleiheService() throws Exception {
        // Почему я заменила getTestConnection на getConnection, объясняю ниже (со строки 129)
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Создаем структуру и вставляем данные в это соединение
            executeScript(stmt, "schema.sql");
            executeScript(stmt, "data.sql");

            // 2. Передаем переменные
            int vatId = 5;
            int taenzerId = 5;
            int kleidId = 6; // Берем свободное платье из data.sql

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

// САМОЕ ВАЖНОЕ СНАЧАЛА: Я немного меняла тест, чтобы он подходил под актуальный код, но я не доводила его до ума!

// Пояснение по поводу моих изменений в `BuchungServiceTest` (getConnection вместо getTestConnection)
//
// Я убрал(а) отдельный метод getTestConnection(). Проблема была в том, что наши
// Service-классы внутри своего кода всё равно жёстко вызывают DatabaseManager.getConnection().
// Из-за этого при тестировании они обращались к нашей реальной базе данных (файлу)
// и могли случайно испортить или удалить настоящие данные.
//
// Чтобы это исправить, я добавил(а) специальный переключатель в DatabaseManager.
// Теперь в методе setUp() перед каждым тестом вызывается DatabaseManager.aktiviereTestModus().
//
// Благодаря этому обычный вызов getConnection() автоматически понимает, что идут тесты,
// и возвращает безопасное подключение к тестовой базе (In-Memory).
// Поэтому getTestConnection больше не нужен, архитектура стала чище, а наши данные в безопасности!
//
// Как это выглядит и работает, можешь посмотреть в DatabaseManager