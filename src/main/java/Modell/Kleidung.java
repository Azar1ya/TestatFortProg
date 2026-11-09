package Modell;
// TODO добавить toString(), чтобы использовать его для вывода информации
// TODO dasselbe für Taenzer, Veranstaltung, Buchung
// Проговорить, что да как (надо ли указывать статус платья
// или просто отфильтровывать уже занятые и т.д.)

public class Kleidung implements TabellenFormatierbar{
    @Override
    public Object[] getSpaltenWerte() {
        return new Object[] {getKleidID(), getBeschreibung(), isVerfuegbarkeit(),
                getGroesse(), getGeschlecht(), getKleidungsart(), isGruppenKostuem()};
    }

    private int kleidID;
    private String beschreibung;
    private boolean verfuegbarkeit;
    private String groesse;
    private String geschlecht;
    private String kleidungsart;
    private boolean gruppenKostuem;

    @Override
    public String toString() {
        return "\nBeschreibung: " + beschreibung + "\nGröße: " + groesse +
                "\nGeschlecht: " + geschlecht + "\nKleidungsart: " + kleidungsart +
                "\nEin Gruppenkostüm: " + gruppenKostuem;
    }

    public int getKleidID() {
        return kleidID;
    }

    public void setKleidID(int kleidID) {
        this.kleidID = kleidID;
    }

    public String getBeschreibung() {
        return beschreibung;
    }

    public void setBeschreibung(String beschreibung) {
        this.beschreibung = beschreibung;
    }

    public boolean isVerfuegbarkeit() {
        return verfuegbarkeit;
    }

    public void setVerfuegbarkeit(boolean verfuegbarkeit) {
        this.verfuegbarkeit = verfuegbarkeit;
    }

    public String getGroesse() {
        return groesse;
    }

    public void setGroesse(String groesse) {
        this.groesse = groesse;
    }

    public String getGeschlecht() {
        return geschlecht;
    }

    public void setGeschlecht(String geschlecht) {
        this.geschlecht = geschlecht;
    }

    public String getKleidungsart() {
        return kleidungsart;
    }

    public void setKleidungsart(String kleidungsart) {
        this.kleidungsart = kleidungsart;
    }

    public boolean isGruppenKostuem() {
        return gruppenKostuem;
    }

    public void setGruppenKostuem(boolean gruppenKostuem) {
        this.gruppenKostuem = gruppenKostuem;
    }

    // Konstruktor mit allen Parametern
    public Kleidung(int kleidID, String beschreibung, boolean verfuegbarkeit, String groesse, String geschlecht, String kleidungsart, boolean gruppenKostuem) {
        this.kleidID = kleidID;
        this.beschreibung = beschreibung;
        this.verfuegbarkeit = verfuegbarkeit;
        this.groesse = groesse;
        this.geschlecht = geschlecht;
        this.kleidungsart = kleidungsart;
        this.gruppenKostuem = gruppenKostuem;
    }

    // Konstruktor ohne KleidID, um neue Einträge in DB zu machen
    public Kleidung(String beschreibung, boolean verfuegbarkeit, String groesse, String geschlecht, String kleidungsart, boolean gruppenKostuem) {
        this.beschreibung = beschreibung;
        this.verfuegbarkeit = verfuegbarkeit;
        this.groesse = groesse;
        this.geschlecht = geschlecht;
        this.kleidungsart = kleidungsart;
        this.gruppenKostuem = gruppenKostuem;
    }

    public Kleidung(String beschreibung, String groesse, String geschlecht, String kleidungsart, boolean gruppenKostuem) {
        this.beschreibung = beschreibung;
        this.groesse = groesse;
        this.geschlecht = geschlecht;
        this.kleidungsart = kleidungsart;
        this.gruppenKostuem = gruppenKostuem;
    }
    public Kleidung() {
    }

    public Kleidung(int kleidID, boolean verfuegbarkeit) {
        this.kleidID = kleidID;
        this.verfuegbarkeit = verfuegbarkeit;
    }
}
