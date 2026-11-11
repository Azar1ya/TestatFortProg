package Bedienung;

import Exception.GueltigkeitException;

/**
 * Ein funktionales Interface zur Kapselung von Speicher-Operationen (Services).
 * Ermöglicht die Ausführung von Lambda-Ausdrücken innerhalb der zentralen Speicher-Abfrage.
 */
@FunctionalInterface
public interface EingabenSpeichern {
    void speichernObjekt() throws GueltigkeitException;
}
