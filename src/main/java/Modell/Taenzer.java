package Modell;
// TODO siehe Kleidung
public class Taenzer implements TabellenFormatierbar{
    @Override
    public Object[] getSpaltenWerte() {
        return new Object[] {getTaenzerID(), getVorname(), getNachname(), getGeschlecht(), getIban()};
    }

    private int taenzerID;
    private String vorname;
    private String nachname;
    private String geschlecht;
    private String iban;

    public int getTaenzerID() {
        return taenzerID;
    }

    public void setTaenzerID(int taenzerID) {
        this.taenzerID = taenzerID;
    }

    public String getVorname() {
        return vorname;
    }

    public void setVorname(String vorname) {
        this.vorname = vorname;
    }

    public String getNachname() {
        return nachname;
    }

    public void setNachname(String nachname) {
        this.nachname = nachname;
    }

    public String getGeschlecht() {
        return geschlecht;
    }

    public void setGeschlecht(String geschlecht) {
        this.geschlecht = geschlecht;
    }

    public String getIban() {
        return iban;
    }

    public void setIban(String iban) {
        this.iban = iban;
    }

    // Konstruktor mit allen Variablen
    public Taenzer(int taenzerID, String vorname, String nachname, String geschlecht, String iban) {
        this.taenzerID = taenzerID;
        this.vorname = vorname;
        this.nachname = nachname;
        this.geschlecht = geschlecht;
        this.iban = iban;
    }

    // Ohne ID
    public Taenzer(String vorname, String nachname, String geschlecht, String iban) {
        this.vorname = vorname;
        this.nachname = nachname;
        this.geschlecht = geschlecht;
        this.iban = iban;
    }

    public Taenzer() {
    }
}
