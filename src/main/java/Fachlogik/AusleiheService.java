package Fachlogik;

import Exception.KleidNichtVerfuegbarException;
import Modell.Buchung;
import Modell.Kleidung;
import hws.testat.Datenzugriff.DatabaseManager;
import hws.testat.Datenzugriff.KleidungDAO;
import hws.testat.Datenzugriff.BuchungDAO;

import module java.sql;

import java.math.BigDecimal;

public class AusleiheService {

    private final KleidungDAO kleidungDAO;
    private final BuchungDAO buchungDAO;

    public AusleiheService(KleidungDAO kleidungDAO, BuchungDAO buchungDAO) {
        this.kleidungDAO = kleidungDAO;
        this.buchungDAO = buchungDAO;
    }
    /**
     * Transaktionsprozess: Miete / Buchung eines Kostüms
     * @param vatId        ID Veranstaltung (Veranstaltungen / VAT_ID)
     * @param taenzerId    ID Tänzer (TAENZER_ID)
     * @param kleidId      ID Kleidung (KLEID_ID)
     * @param teilDesTeams Buchungskennzeichen für das Team (true = 0€, false = 50€)
     */

    public void leiheKleidungAus(int vatId, int taenzerId, int kleidId, boolean teilDesTeams)
            throws KleidNichtVerfuegbarException, SQLException {

        // Verbindung zu H2 öffnen
        try (Connection conn = DatabaseManager.getConnection()) {
            // 1. BEGINN DER TRANSAKTION: Automatisches Speichern deaktivieren
            conn.setAutoCommit(false);
            try {
                // 2. Шаг проверки: получаем платье и проверяем флаг verfuegbarkeit
                // (Используем метод поиска из вашего KleidungDAO)
                Kleidung kleidung = kleidungDAO.findeKleidungNachId(conn, kleidId);

                if (kleidung == null) {
                    throw new IllegalArgumentException("Das Kleidungsstück mit ID " + kleidId + " wurde nicht gefunden!");
                }

                if (!kleidung.isVerfuegbarkeit()) {
                    throw new KleidNichtVerfuegbarException("Das Kleidungsstück mit ID " + kleidId + " ist bereits ausgeliehen!");
                }

                // 3. Расчет сбора (50 € для личного заказа, 0 € для команд)
                double gebuehr = teilDesTeams ? 0.0 : 50.0;

                // 4. ШАГ ЗАПИСИ 1: Создаем объект Buchung и заполняем данные
                Buchung buchung = new Buchung();
                buchung.setVatID((int) vatId);
                buchung.setTaenzerID((int) taenzerId);
                buchung.setKleidID((int) kleidId);
                buchung.setTeilDesTeams(teilDesTeams);
                buchung.setGebuehr(BigDecimal.valueOf(gebuehr));

// Вызываем DAO, передавая созданный объект Buchung
                buchungDAO.insertBuchung(conn, buchung);

                // 5. ШАГ ЗАПИСИ 2: Обновляем статус платья (Verfuegbarkeit = false)
                kleidungDAO.updateVerfuegbarkeit(conn, kleidId, false);

                // 6. Успешное завершение — фиксируем оба шага в БД
                conn.commit();

            } catch (Exception e) {
                // В случае ЛЮБОЙ ошибки или исключения делаем откат (Rollback)
                conn.rollback();

                // Передаем исключение наверх (в консоль или тест)
                throw e;
            } finally {
                // Возвращаем дефолтный авто-коммит перед закрытием соединения
                conn.setAutoCommit(true);
            }
        }


    }
}
