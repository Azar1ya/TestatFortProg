package Fachlogik;

import Exception.KleidNichtVerfuegbarException;
import Exception.BuchungBereitsVorhandenException;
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

    public void leiheKleidungAus(Connection conn, int vatId, int taenzerId, int kleidId, boolean teilDesTeams)
            throws KleidNichtVerfuegbarException, BuchungBereitsVorhandenException, SQLException {

            conn.setAutoCommit(false);
            try {
                Kleidung kleidung = kleidungDAO.findeKleidungNachId(conn, kleidId);

                if (kleidung == null) {
                    throw new IllegalArgumentException("Das Kleidungsstück mit ID " + kleidId + " wurde nicht gefunden!");
                }

                if (!kleidung.isVerfuegbarkeit()) {
                    throw new KleidNichtVerfuegbarException("Das Kleidungsstück mit ID " + kleidId + " ist bereits ausgeliehen!");
                }

                double gebuehr = teilDesTeams ? 0.0 : 50.0;

                // 4. ШАГ ЗАПИСИ 1: Создаем объект Buchung и заполняем данные
                Buchung buchung = new Buchung();
                buchung.setVatID((int) vatId);
                buchung.setTaenzerID((int) taenzerId);
                buchung.setKleidID((int) kleidId);
                buchung.setTeilDesTeams(teilDesTeams);
                buchung.setGebuehr(BigDecimal.valueOf(gebuehr));

                buchungDAO.insertBuchung(conn, buchung);
                kleidungDAO.updateVerfuegbarkeit(conn, kleidId, false);
                conn.commit();


            } catch (SQLException e) {
                    // 23505 - это стандартный код ошибки H2 для нарушения уникальности (Unique/Primary Key Violation)
                    conn.rollback();
                    if ("23505".equals(e.getSQLState())) {
                        throw new BuchungBereitsVorhandenException("Этот танцор уже имеет бронирование на данное мероприятие!"
                        );
                    }
                throw e;
                } catch (Exception e) {
                    // В случае ЛЮБОЙ ошибки или исключения делаем откат (Rollback)
                    conn.rollback();
                    throw e;
                }
            }
        }
