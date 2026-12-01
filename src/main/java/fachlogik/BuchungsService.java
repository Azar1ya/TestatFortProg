package fachlogik;

import datenzugriff.*;

import exception.GueltigkeitException;
import exception.BuchungBereitsVorhandenException;
import exception.DatenbankException;

import modell.Buchung;
import modell.Kleidung;
import modell.Taenzer;
import modell.Veranstaltung;

import org.jetbrains.annotations.NotNull;

import java.sql.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Enthält die Fachlogik und Validierungsregeln für Buchungen,
 * bevor diese an die Datenbank (DAO) weitergegeben oder von dort geladen werden.
 */
@SuppressWarnings("ClassCanBeRecord")
public class BuchungsService {
    private final BuchungDAO buchungDAO;
    private final TaenzerDAO taenzerDAO;
    private final KleidungDAO kleidungDAO;
    private final VeranstaltungDAO veranstaltungDAO;
    private final Kleidungsservice kleidungsservice;

    public BuchungsService(BuchungDAO buchungDAO,
                           TaenzerDAO taenzerDAO, KleidungDAO kleidungDAO, VeranstaltungDAO veranstaltungDAO,
                           Kleidungsservice kleidungsservice) {
        this.buchungDAO = buchungDAO;
        this.taenzerDAO = taenzerDAO;
        this.kleidungDAO = kleidungDAO;
        this.veranstaltungDAO = veranstaltungDAO;
        this.kleidungsservice = kleidungsservice;
    }

    /**
     * Führt eine vollständige Buchungstransaktion durch (Validierung, Gebührenberechnung, Kleidungs-Update und Speicherung).
     * Es gelten folgende Geschäftsregeln:
     * - Der Tänzer und die Veranstaltung müssen existieren.
     * - Die Buchung muss mindestens eine Woche vor der Veranstaltung erfolgen.
     * - Ein Tänzer darf sich nicht doppelt für dieselbe Veranstaltung anmelden.
     * - Die Veranstaltung ‘Ohne Veranstaltung’ (VAT_ID 1) dient der Leihe ohne Termin;
     * pro Tänzer ist nur eine solche Leihe möglich.
     * - Teams zahlen keine Gebühr (0.00), Einzelbuchungen zahlen 50.00.
     * <p>
     * Diese Methode ist transaktionsgesichert: Schlägt ein Teilschritt fehl,
     * werden alle bisherigen Änderungen in der Datenbank rückgängig gemacht (Rollback).
     *
     * @param buchung Das zu prüfende und speichernde Buchungs-Objekt. Darf nicht null sein.
     * @throws GueltigkeitException Falls eine der fachlichen Validierungsregeln verletzt wird.
     * @throws DatenbankException Falls ein Fehler während der Datenbanktransaktion auftritt.
     */
    public void erstelleBuchung(@NotNull Buchung buchung) {
        try (Connection conn = DatabaseManager.getConnection()){
            conn.setAutoCommit(false);

            try {

                // 1. Prüfen, ob alle IDs vorhanden sind
                Taenzer taenzer = taenzerDAO.findeTaenzerNachId(conn, buchung.getTaenzerID());
                if (taenzer == null) {
                    throw new GueltigkeitException("Tänzer mit angegebenen ID wurde nicht gefunden.");
                }

                Veranstaltung veranstaltung = veranstaltungDAO.findeVeranstaltungNachId(conn, buchung.getVatID());
                if (veranstaltung == null) {
                    throw new GueltigkeitException("Veranstaltung mit angegebenen ID wurde nicht gefunden.");
                }

                // 2. Prüfen, ob die Veranstaltung mindestens eine Woche im Voraus liegt
                if (!veranstaltung.istBuchbar(LocalDate.now())){
                    throw new GueltigkeitException("Die Anmeldung zu einer Veranstaltung soll " +
                            "mindestens eine Woche vorher erfolgen.");
                }

                // 3. Prüfen, dass ein Tänzer nicht doppelt zu einer Veranstaltung angemeldet wird
                Buchung buchung1 = buchungDAO.findeBuchungNachTaenzerUndVAT(conn, buchung);
                if (buchung1 != null) {
                    throw new BuchungBereitsVorhandenException("Dieser Tänzer ist für diese Veranstaltung " +
                            "bereits angemeldet (gilt auch für 'Ohne Veranstaltung': nur eine Leihe pro Tänzer).");
                }

                // 4. Prüfen, dass das Geschlecht und Zugehörigkeit der Tanzgruppe bei Tänzer und Kleidung übereinstimmen
                Kleidung kleidung = kleidungDAO.findeKleidungNachId(conn, buchung.getKleidID());

                if (kleidung == null) {
                    throw new GueltigkeitException("Kleidung mit angegebenen ID wurde nicht gefunden.");
                }

                if (!taenzer.getGeschlecht().trim().equalsIgnoreCase(kleidung.getGeschlecht())) {
                    throw new GueltigkeitException("Das Geschlecht des Tänzers passt nicht zum gewählten Kleidungsstück.");
                }

                if (buchung.isTeilDesTeams() != kleidung.isGruppenKostuem()) {
                    if (!buchung.isTeilDesTeams()) {
                        throw new GueltigkeitException("Einzeltänzer müssen zwingend Einzelkostüme buchen.");
                    }
                    else {
                        throw new GueltigkeitException("Team-Mitglieder müssen zwingend ein Gruppenkostüm wählen.");
                    }
                }

                // 5. Gebühren setzen
                BigDecimal gebuehr = buchung.isTeilDesTeams()
                        ? BigDecimal.ZERO
                        : new BigDecimal("50.00");
                buchung.setGebuehr(gebuehr);

                // 6. Eigentliche Transaktion durchführen
                kleidung.setVerfuegbarkeit(false);
                kleidungsservice.kleidungUpdateVerfuegbarkeit(conn, kleidung);
                buchungDAO.insertBuchung(conn, buchung);
                conn.commit();
            }
            catch (SQLException fehler) {
                conn.rollback();
                throw new DatenbankException("Fehler beim Speichern der Buchung.", fehler);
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
            throw new DatenbankException("Fehler beim Speichern der Buchung.", fehler);
        }
    }

    /**
     * Lädt alle Buchungen aus der Datenbank und prüft, ob Buchungen vorhanden sind.
     *
     * @return Eine Liste aller registrierten Buchungen.
     * @throws GueltigkeitException Falls sich aktuell keine Buchungen in der Datenbank befinden.
     * @throws DatenbankException Falls ein Fehler bei der Datenbankkommunikation auftritt.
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
            throw new DatenbankException("Fehler beim Laden der Buchungsliste.", fehler);
        }
    }
    /**
     * Erstellt das Suchfilter-Objekt für passende Kleidung zu einer Buchung:
     * Das Geschlecht stammt vom Tänzer.
     * Größe und Kleidungsart werden danach vom Aufrufer ergänzt.
     *
     * @param buchung Buchung mit Tänzer-ID und Teamzugehörigkeit. Darf nicht null sein.
     * @return Ein Kleidung-Objekt mit gesetztem Geschlecht und Gruppenkostüm-Flag.
     * @throws GueltigkeitException Falls kein Tänzer mit der ID existiert.
     * @throws DatenbankException Falls ein Fehler bei der Datenbankkommunikation auftritt.
     */

    public Kleidung erstelleKleidungsfilter(@NotNull Buchung buchung) {
        try (Connection conn = DatabaseManager.getConnection()) {
            Taenzer taenzer = taenzerDAO.findeTaenzerNachId(conn, buchung.getTaenzerID());
            if (taenzer == null) {
                throw new GueltigkeitException("Ein Tänzer mit dieser ID existiert nicht.");
            }
            Kleidung filter = new Kleidung();
            filter.setGeschlecht(taenzer.getGeschlecht());
            filter.setGruppenKostuem(buchung.isTeilDesTeams());
            return filter;
        } catch (SQLException fehler) {
            throw new DatenbankException("Fehler beim Laden des Tänzers.", fehler);
        }
    }

    /**
     * Prüft, ob die Veranstaltung existiert und noch gebucht werden kann.
     *
     * @throws GueltigkeitException Falls die Veranstaltung nicht existiert oder weniger als eine Woche entfernt ist.
     * @throws DatenbankException Falls ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public void pruefeBuchbareVeranstaltung(int vatID) {
        try (Connection conn = DatabaseManager.getConnection()) {
            Veranstaltung veranstaltung = veranstaltungDAO.findeVeranstaltungNachId(conn, vatID);
            if (veranstaltung == null) {
                throw new GueltigkeitException("Veranstaltung mit angegebenen ID wurde nicht gefunden.");
            }
            if (!veranstaltung.istBuchbar(LocalDate.now())) {
                throw new GueltigkeitException("Die Anmeldung zu einer Veranstaltung soll " +
                        "mindestens eine Woche vorher erfolgen.");
            }
        } catch (SQLException fehler) {
            throw new DatenbankException("Fehler beim Laden der Veranstaltung.", fehler);
        }
    }

    /**
     * Prüft, ob ein Tänzer mit der angegebenen ID existiert.
     *
     * @throws GueltigkeitException Falls kein Tänzer mit dieser ID existiert.
     * @throws DatenbankException Falls ein Fehler bei der Datenbankkommunikation auftritt.
     */
    public void pruefeTaenzerExistiert(int taenzerID) {
        try (Connection conn = DatabaseManager.getConnection()) {
            if (taenzerDAO.findeTaenzerNachId(conn, taenzerID) == null) {
                throw new GueltigkeitException("Tänzer mit angegebenen ID wurde nicht gefunden.");
            }
        } catch (SQLException fehler) {
            throw new DatenbankException("Fehler beim Laden des Tänzers.", fehler);
        }
    }

    /**
     * Prüft, ob ein Kleidungsstück zu den Filterwerten passt und verfügbar ist,
     * also in der Auswahlliste für diesen Filter enthalten ist.
     *
     * @param filter     Filterobjekt, mit dem die Auswahlliste erzeugt wird
     * @param kleidungId die zu prüfende Kleidungs-ID
     * @throws GueltigkeitException wenn die ID nicht in der Auswahlliste enthalten ist
     */
    public void pruefeKleidungInAuswahl(@NotNull Kleidung filter, int kleidungId) {
        boolean inAuswahl = kleidungsservice.sucheKleidungFuerBuchung(filter).stream()
                .anyMatch(k -> k.getKleidID() == kleidungId);
        if (!inAuswahl) {
            throw new GueltigkeitException("Das Kleidungsstück mit der ID " + kleidungId
                    + " steht nicht in der Auswahlliste.");
        }
    }

    /**
     * Erstellt eine Buchung nur, wenn das gewählte Kleidungsstück in der Auswahlliste
     * für den Filter enthalten ist. Danach wird wie in {@link #erstelleBuchung(Buchung)} gebucht.
     *
     * @param buchung die zu erstellende Buchung, mit gesetzter Kleidungs-ID
     * @param filter  Filterobjekt, mit dem die Auswahlliste erzeugt wurde
     * @throws GueltigkeitException wenn die Kleidungs-ID nicht in der Auswahlliste enthalten ist
     */
    public void erstelleBuchungAusAuswahl(@NotNull Buchung buchung, @NotNull Kleidung filter) {
        pruefeKleidungInAuswahl(filter, buchung.getKleidID());
        erstelleBuchung(buchung);
    }
}
