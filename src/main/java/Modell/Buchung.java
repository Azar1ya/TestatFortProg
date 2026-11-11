package Modell;

import lombok.*;

import java.math.BigDecimal;

/**
 * Repräsentiert eine Buchung in der Datenbank
 */
@Data // Diese Annotationen (aus Lombok) ersetzen Getter, Setter,
// toStrings, hashCodes, leere und vollständige Konstruktoren
@AllArgsConstructor
@NoArgsConstructor
public class Buchung implements TabellenFormatierbar{

    @Override
    public Object[] getSpaltenWerte() {
        return new Object[] {getBuchungID(), getVatID(), getTaenzerID(), getKleidID(), isTeilDesTeams(), getGebuehr()};
    }

    // Primary Key
    private int buchungID;

    private int vatID;
    private int taenzerID;
    private int kleidID;
    private boolean teilDesTeams;
    private BigDecimal gebuehr;

    // Konstruktor
    public Buchung(int vatID, int taenzerID, int kleidID, boolean teilDesTeams, BigDecimal gebuehr) {
        this.vatID = vatID;
        this.taenzerID = taenzerID;
        this.kleidID = kleidID;
        this.teilDesTeams = teilDesTeams;
        this.gebuehr = gebuehr;
    }

    public Buchung(int vatID, int taenzerID, int kleidID) {
        this.vatID = vatID;
        this.taenzerID = taenzerID;
        this.kleidID = kleidID;
    }
}