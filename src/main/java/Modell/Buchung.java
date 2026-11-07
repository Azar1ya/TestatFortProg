package Modell;

import lombok.*;

import java.math.BigDecimal;

// TODO siehe Kleidung
@Setter
@Getter
public class Buchung implements TabellenFormatierbar{

    @Override
    public Object[] getSpaltenWerte() {
        return new Object[] {getVatID(), getTaenzerID(), getKleidID(), isTeilDesTeams(), getGebuehr()};
    }

    // Primary Key
    private int buchungID;

    private int vatID;
    private int taenzerID;
    private int kleidID;
    private boolean teilDesTeams;
    private BigDecimal gebuehr;

    public int getBuchungID() {
        return buchungID;
    }

    public void setBuchungID(int buchungID) {
        this.buchungID = buchungID;
    }

    public int getVatID() {
        return vatID;
    }

    public void setVatID(int vatID) {
        this.vatID = vatID;
    }

    public int getTaenzerID() {
        return taenzerID;
    }

    public void setTaenzerID(int taenzerID) {
        this.taenzerID = taenzerID;
    }

    public int getKleidID() {
        return kleidID;
    }

    public void setKleidID(int kleidID) {
        this.kleidID = kleidID;
    }

    public boolean isTeilDesTeams() {
        return teilDesTeams;
    }

    public void setTeilDesTeams(boolean teilDesTeams) {
        this.teilDesTeams = teilDesTeams;
    }

    public BigDecimal getGebuehr() {
        return gebuehr;
    }

    public void setGebuehr(BigDecimal gebuehr) {
        this.gebuehr = gebuehr;
    }

    // Konstruktor
    public Buchung(int vatID, int taenzerID, int kleidID, boolean teilDesTeams, BigDecimal gebuehr) {
        this.vatID = vatID;
        this.taenzerID = taenzerID;
        this.kleidID = kleidID;
        this.teilDesTeams = teilDesTeams;
        this.gebuehr = gebuehr;
    }

    // Leer Konstruktor
    public Buchung() {
    }

    public Buchung(int vatID, int taenzerID, int kleidID) {
        this.vatID = vatID;
        this.taenzerID = taenzerID;
        this.kleidID = kleidID;
    }
}