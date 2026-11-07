package Fachlogik;

import Datenzugriff.DatabaseManager;
import Exception.GueltigkeitException;
import Exception.KleidNichtVerfuegbarException;
import Exception.BuchungBereitsVorhandenException;
import Modell.Buchung;
import Modell.Kleidung;
import Modell.Taenzer;
import Modell.Veranstaltung;

import Datenzugriff.KleidungDAO;
import Datenzugriff.BuchungDAO;
import Datenzugriff.TaenzerDAO;
import Datenzugriff.VeranstaltungDAO;

import Fachlogik.Kleidungsservice;

import module java.sql;

import java.math.BigDecimal;
import java.util.List;

public class BuchungsService {
    private final BuchungDAO buchungDAO;
    private final KleidungDAO kleidungDAO;
    private final TaenzerDAO taenzerDAO;
    private final VeranstaltungDAO veranstaltungDAO;
    private final Kleidungsservice kleidungsservice;

    public BuchungsService(KleidungDAO kleidungDAO, BuchungDAO buchungDAO,
                           TaenzerDAO taenzerDAO, VeranstaltungDAO veranstaltungDAO,
                           Kleidungsservice kleidungsservice) {
        this.kleidungDAO = kleidungDAO;
        this.buchungDAO = buchungDAO;
        this.taenzerDAO = taenzerDAO;
        this.veranstaltungDAO = veranstaltungDAO;
        this.kleidungsservice = kleidungsservice;
    }

    /**
     *
     * @param buchung
     */
    public void erstelleBuchung(Buchung buchung) {
        try (Connection conn = DatabaseManager.getConnection()){
            conn.setAutoCommit(false);

            try {

                //Schritt 1: Prüfen, ob alle IDs vorhanden
                Taenzer taenzer = taenzerDAO.findeTaenzerNachId(conn, buchung.getTaenzerID());
                if (taenzer == null) {
                    throw new GueltigkeitException("Tänzer mit angegebenen ID wurde nicht gefunden.");
                }

                Veranstaltung veranstaltung = veranstaltungDAO.findeVeranstaltungNachId(conn, buchung.getVatID());
                if (veranstaltung == null) {
                    throw new GueltigkeitException("Veranstaltung mit angegebenen ID wurde nicht gefunden.");
                }

                Buchung buchung1 = buchungDAO.findeBuchungNachTaenzerUndVAT(conn, buchung);
                if (buchung1 != null) {
                    throw new GueltigkeitException("Eine Tänzerin/ein Tänzer darf nicht zwei Mal" +
                            " für eine Veranstaltung angemeldet werden.");
                }

                Kleidung kleidung = new Kleidung(buchung.getKleidID(), false);
                kleidungsservice.kleidungUpdateVerfuegbarkeit(conn, kleidung);
                buchungDAO.insertBuchung(conn, buchung);
                conn.commit();
            }
            catch (SQLException fehler) {
                conn.rollback();
                throw new RuntimeException("Fehler beim Speichern der Buchung.", fehler);
            }
            catch (Exception e) {
                conn.rollback();
                throw e;
            }
            finally {
                conn.setAutoCommit(true);
            }
        }
        catch (SQLException fehler) {
            throw new RuntimeException("Fehler beim Speichern der Buchung.", fehler);
        }
    }

    /**
     *
     * @return
     */
    public List<Buchung> buchungenListePruefen() {

        try (Connection conn = DatabaseManager.getConnection()) {
            List<Buchung> buchungen = buchungDAO.ladeAlleBuchungen(conn);

            if (buchungen.isEmpty()) {
                throw new GueltigkeitException("Keine Buchungen gefunden.");
            }

            return buchungen;
        }
        catch (SQLException fehler) {
            throw new RuntimeException("Fehler beim Laden der Buchungsliste.", fehler);
        }
    }
}
