package modell;

import lombok.*;

import java.time.LocalDate;

/**
 * Repräsentiert eine Veranstaltung in der Datenbank
 */
@Data // Diese Annotationen (aus Lombok) ersetzen Getter, Setter,
// toStrings, hashCodes, leere und vollständige Konstruktoren
@AllArgsConstructor
@NoArgsConstructor
public class Veranstaltung implements TabellenFormatierbar {

    @Override
    public Object[] getSpaltenWerte() {
        return new Object[] {
                String.valueOf(vatID),
                vatName,
                datum
        };
    }

    // Primary Key
    private int vatID;

    private String vatName;
    private LocalDate datum;

    public String toString(){
        return "\nVeranstaltungsname: " + vatName + "\nDatum: " + datum;
    }

    public static final int MINDESTVORLAUF_WOCHEN = 1;

    // Ohne ID
    public Veranstaltung(String vatName, LocalDate datum) {
        this.vatName = vatName;
        this.datum = datum;
    }

    /** Eine Veranstaltung ist buchbar, wenn sie mindestens eine Woche nach dem Bezugstag liegt. */
    public boolean istBuchbar(LocalDate heute) {
        return !datum.isBefore(heute.plusWeeks(MINDESTVORLAUF_WOCHEN));
    }
}
