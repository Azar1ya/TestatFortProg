package Bedienung;

import java.sql.SQLException;
import Exception.GueltigkeitException;

@FunctionalInterface
public interface EingabenSpeichern {
    void speichernObjekt() throws GueltigkeitException;
}
