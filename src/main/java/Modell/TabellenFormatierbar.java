package Modell;

/**
 * Ein Interface für Modell-Klassen, die in der Konsole als formatierte Tabelle ausgegeben werden sollen
 */
public interface TabellenFormatierbar {

    /**
     * Liefert die Werte des Objekts in der passenden Reihenfolge für die Tabellenausgabe.
     * @return Ein Array von Objekten, das die einzelnen Spaltenwerte einer Tabellenzeile repräsentiert
     */
    Object[] getSpaltenWerte();
}
