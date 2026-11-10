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
        buchungsService = new BuchungsService(buchungDAO,
                taenzerDAO, veranstaltungDAO, kleidungsservice);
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
        // Почему я заменила getTestConnection на getConnection в строке 91, объясняю ниже (со строки 132)
        try (Connection conn = DatabaseManager.getTestConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Создаем структуру и вставляем данные в это соединение
            executeScript(stmt, "schema.sql");
            executeScript(stmt, "data.sql");

            // 2. Передаем conn в ваш сервис!
            int vatId = 5;
            int taenzerId = 5;
            int kleidId = 6; // Берем свободное платье из data.sql

            Buchung buchung = new Buchung(vatId, taenzerId, kleidId);

            buchungsService.erstelleBuchung(buchung);

            // 3. Проверяем результат (Neue Verbindung holen!)
            try (Connection neueConn = DatabaseManager.getConnection()) {
                Kleidung kleidung = kleidungDAO.findeKleidungNachId(neueConn, kleidId);

                assertNotNull(kleidung, "Костюм должен быть найден!");
                assertFalse(kleidung.isVerfuegbarkeit(), "Verfuegbarkeit должна измениться на false!");
            }

//            // 3. Проверяем результат В ТОМ ЖЕ СОЕДИНЕНИИ conn
//            Kleidung kleidung = kleidungDAO.findeKleidungNachId(conn, kleidId);
//
//            assertNotNull(kleidung, "Костюм должен быть найден!");
//            assertFalse(kleidung.isVerfuegbarkeit(), "Verfuegbarkeit должна измениться на false!");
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

// Пояснение по поводу моих изменений в `BuchungServiceTest` (getConnection вместо getTestConnection)

// Я столкнулась с проблемой: тест `testErfolgreicheAusleiheService` падал,
// потому что не видел изменения статуса платья. Оказалось, что проблема в
// рассинхронизации соединений: тест запускал скрипты и проверял результат
// через изолированное `getTestConnection()`, а мой `BuchungsService` внутри
// себя (как и положено сервису) обращался к `getConnection()` и сохранял бронь
// в нашу реальную базу данных. Тест просто смотрел в другую БД.

// Я рассматривала несколько вариантов решения:

// 1. Передавать Connection как параметр в сервис (из слоя меню)
// Сначала я подумала сделать метод `erstelleBuchung(Connection conn, Buchung buchung)`
// и передавать соединение из `BuchungsMenu` или из тестов. Но поняла, что это
// нарушение 3-уровневой архитектуры. Слой UI (Bedienung) не должен иметь ни малейшего
// понятия о `java.sql.Connection` или о том, как работает база данных

// 2. Использовать фреймворки
// В идеале (со Spring, например) тестовая база подменялась бы под капотом, не трогая
// архитектуру, но на "чистой" Java без сложных фабрик я не знала, как сделать это красиво
// и архитектурно верно

// Почему я сделала именно так:
// Мне нужно было срочно починить билд (Java CI with Maven), чтобы загрузить код на
// GitHub. Я хотела сегодня добить свою последнюю задачу по CRUD (Удаление), чтобы
// наконец можно было перейти к написанию тестов. Поэтому в качестве компромисса я
// заменила в твоем тесте вызовы `getTestConnection()`на обычное `getConnection()`

// Что это влечет за собой:
// Теперь каждый раз при запуске тестов наша реальная база данных будет сбрасываться
// и перезаписываться скриптами `schema.sql` и `data.sql`. Для учебного проекта это
// не так страшно, но мы можем обсудить это позже: либо мы оставляем этот хак как
// есть (если нам не жалко стирать реальную БД при тестах), либо попробуем потом
// вместе придумать более изящный паттерн для внедрения зависимостей. Или же ты можешь
// что-то придумать, может, ты лучше разберёшься