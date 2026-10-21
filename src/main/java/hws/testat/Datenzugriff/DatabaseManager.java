package hws.testat.Datenzugriff;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

    public class DatabaseManager {

        // Локальное подключение: БД сохранится в файл ./data/testatdb.mv.db
        // DB_CLOSE_DELAY=-1 нужен, чтобы база не закрывалась мгновенно при чистке соединений
        private static final String FILE_URL = "jdbc:h2:./data/testatdb;AUTO_SERVER=TRUE";

        // In-memory URL для быстрого использования в тестах
        private static final String MEMORY_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE";

        private static final String USER = "sa";
        private static final String PASSWORD = "1234";

        /**
         * Получение подключения к локальной дисковой БД
         */

        // TODO хотим ли мы делать 1 подключение на запуск
        //  или же каждый запрос будет создавать микро-соединение
        public static Connection getConnection() throws SQLException {
            return DriverManager.getConnection(FILE_URL, USER, PASSWORD);
        }

        /**
         * Получение подключения к In-Memory БД (для интеграционных тестов)
         */
        public static Connection getTestConnection() throws SQLException {
            return DriverManager.getConnection(MEMORY_URL, USER, PASSWORD);
        }
    }

