package Modell;
// TODO siehe Kleidung
import java.time.LocalDate;

public class Veranstaltung {
    private int vatID;
    private String vatName;
    private LocalDate datum;

    public int getVatID() {
        return vatID;
    }

    public void setVatID(int vatID) {
        this.vatID = vatID;
    }

    public String getVatName() {
        return vatName;
    }

    public void setVatName(String vatName) {
        this.vatName = vatName;
    }

    public LocalDate getDatum() {
        return datum;
    }

    public void setDatum(LocalDate datum) {
        this.datum = datum;
    }

    // Konstruktor mit ID
    public Veranstaltung(int vatID, String vatName, LocalDate datum) {
        this.vatID = vatID;
        this.vatName = vatName;
        this.datum = datum;
    }

    // Ohne ID
    public Veranstaltung(String vatName, LocalDate datum) {
        this.vatName = vatName;
        this.datum = datum;
    }
}
