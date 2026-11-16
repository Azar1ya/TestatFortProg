package modell;

import lombok.*;

/**
 * Repräsentiert ein Kleidungsstück in der Datenbank
 */
@Data // Diese Annotationen (aus Lombok) ersetzen Getter, Setter,
// toStrings, hashCodes, leere und vollständige Konstruktoren
@AllArgsConstructor
@NoArgsConstructor
public class Kleidung implements TabellenFormatierbar{

    @Override
    public Object[] getSpaltenWerte() {
        return new Object[] {getKleidID(), getBeschreibung(), isVerfuegbarkeit(),
                getGroesse(), getGeschlecht(), getKleidungsart(), isGruppenKostuem()};
    }

    // Primary Key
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

    public Kleidung(String beschreibung, String groesse, String geschlecht, String kleidungsart, boolean gruppenKostuem) {
        this.beschreibung = beschreibung;
        this.groesse = groesse;
        this.geschlecht = geschlecht;
        this.kleidungsart = kleidungsart;
        this.gruppenKostuem = gruppenKostuem;
    }

    public Kleidung(int kleidID, boolean verfuegbarkeit) {
        this.kleidID = kleidID;
        this.verfuegbarkeit = verfuegbarkeit;
    }
}
