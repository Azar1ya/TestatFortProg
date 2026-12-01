package modell;

import lombok.*;

/**
 * Repräsentiert einen Tänzer in der Datenbank
 */
@Data // Diese Annotationen (aus Lombok) ersetzen Getter, Setter,
// toStrings, hashCodes, leere und vollständige Konstruktoren
@AllArgsConstructor
@NoArgsConstructor
public class Taenzer implements TabellenFormatierbar{

    @Override
    public Object[] getSpaltenWerte() {
        return new Object[] {getTaenzerID(), getVorname(), getNachname(), getGeschlecht(), getIban()};
    }

    // Primary Key
    private int taenzerID;

    private String vorname;
    private String nachname;
    private String geschlecht;
    private String iban;

    public String toString() {
        return "\nVorname: " + vorname + "\nNachname: " + nachname +
                "\nGeschlecht: " + geschlecht + "\nIBAN: " + iban;
    }

    // Ohne ID
    public Taenzer(String vorname, String nachname, String geschlecht, String iban) {
        this.vorname = vorname;
        this.nachname = nachname;
        this.geschlecht = geschlecht;
        this.iban = iban;
    }

}
