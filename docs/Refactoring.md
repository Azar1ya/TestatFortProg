# Refactoring: Tabellenausgabe in HelferMenu

## Ausgangslage
Die formatierte Konsolenausgabe einer Tabelle samt Fehlerbehandlung kam im ehemaligen KonsolenMenu
(bevor es differenziert in Buchungs-/Taenzer-/Kleidungs-/Veranstaltungs- und HauptMenu wurde) vor:
`taenzerListeAusgeben`, `kleidungListeAusgeben`, `buchungenListeAusgeben` und
`veranstaltungenListeAusgeben`. Alle vier Methoden hatten denselben Aufbau
(Titel, `try`, Tabellenkopf, Trennlinie, `for`-Schleife, zwei `catch`-Blöcke) und unterschieden sich
nur in Daten und Spalten. Jeder Block umfasste ca. 20 bis 25 Zeilen.

Statt den Code weiter zu kopieren, wurde er in `HelferMenu.ladeUndDruckeTabelle` ausgelagert.
Der Vergleich stammt aus dem Commit
"Alle Selects * from Veranstaltungen/Buchungen/Taenzer/Kleidung fertig"
([PR #11](https://github.com/Azar1ya/TestatFortProg/pull/11)).

## Ziel
- **Duplikate vermeiden:** gleiche Logik nur an einer Stelle
- **Verantwortlichkeiten trennen:** Der Service entscheidet, was fachlich ein Fehler ist,
  das Menü gibt nur aus
- **Leichter erweiterbar:** Eine neue Tabelle braucht nur Titel, Format, Spaltenköpfe und eine Service-Methode

## Vorher (Hauptbeispiel: `KonsolenMenu.taenzerListeAusgeben`)
```java
public void taenzerListeAusgeben () {
    System.out.println("Folgende Tänzer sind in der Datenbank registriert:");

    try {
        List<Taenzer> taenzer = taenzerService.taenzerListePruefen();

        // Tabellenkopf drucken
        System.out.printf("%-5s | %-15s | %-15s | %-10s | %-27s%n",
                "ID", "Vorname", "Nachname", "Geschlecht", "IBAN");
        System.out.println("------------------------------------------------------------------------------");

        // Tabelleninhalt drucken
        for (Taenzer t : taenzer) {
            System.out.printf("%-5s | %-15s | %-15s | %-10s | %-27s%n",
                    t.getTaenzerID(),
                    t.getVorname(),
                    t.getNachname(),
                    t.getGeschlecht(),
                    t.getIban());
        }
    } catch (GueltigkeitException fehler){
        System.out.println("Hinweis: " + fehler.getMessage());
    } catch (RuntimeException fehler) {
        System.out.println("Systemfehler: " + fehler.getMessage());
    }
}
```

Dieselbe Struktur gab es vorher auch in `kleidungListeAusgeben`, `buchungenListeAusgeben` und
`veranstaltungenListeAusgeben` in KonsolenMenu (siehe Diff im verlinkten Commit).

## Nachher
Aufruf (damals im KonsolenMenu, heute in TaenzerMenu):
```java
public void taenzerListeAusgeben () {
    helferMenu.ladeUndDruckeTabelle("Folgende Tänzer sind in der Datenbank registriert:",
            "%-5s | %-15s | %-15s | %-10s | %-27s%n",
            new Object[]{"ID", "Vorname", "Nachname", "Geschlecht", "IBAN"},
            taenzerService::taenzerListePruefen);
}
```

Zentrale Methode in `HelferMenu`:
```java
public boolean ladeUndDruckeTabelle(String text, String platzhalter, Object[] spaltenKoepfe,
                                    Callable<List<? extends TabellenFormatierbar>> datenBeschaffen) {
    System.out.println();
    System.out.println(text);
    System.out.println();

    String kopfzeile = String.format(platzhalter, spaltenKoepfe);
    String trennlinie = "-".repeat(kopfzeile.replace(System.lineSeparator(), "").length());

    try {
        List<? extends TabellenFormatierbar> elemente = datenBeschaffen.call();

        System.out.println(kopfzeile + trennlinie);
        for (TabellenFormatierbar element : elemente) {
            System.out.printf(platzhalter, element.getSpaltenWerte());
        }
        return true;
    } catch (GueltigkeitException fehler) {
        System.out.println("Hinweis: " + fehler.getMessage());
        return false;
    } catch (Exception fehler) {
        System.out.println("Systemfehler: " + fehler.getMessage());
        return false;
    }
}
```
Die Methode wird derzeit an 6 Stellen im Programmcode verwendet. Der Aufruf in `TaenzerMenu` umfasst 4 statt 24 Zeilen.

## Begründung
- **Duplikate:** Tabellenausgabe und Fehlerbehandlung existieren nur noch einmal statt pro Menü.
  Ein Fehler wird an einer Stelle behoben, nicht in jedem Menü einzeln.
- **Verantwortlichkeiten:** Das Menü kennt die Datenbeschaffung nicht mehr, es bekommt die
  Service-Methode als `Callable` übergeben. Fachliche Ablehnungen (z.B. leere Liste) meldet der Service
  als `GueltigkeitException`, sie erscheinen als "Hinweis". Technische Fehler (z.B. `DatenbankException`)
  erscheinen als "Systemfehler". So sind fachliche Ablehnung und technischer Fehler unterscheidbar.
- **Verständlichkeit:** Der Aufruf zeigt nur noch, *was* ausgegeben wird (Titel, Format, Köpfe, Datenquelle),
  nicht mehr, *wie*. Der Parameter gibObject wurde in spaltenKoepfe umbenannt.
- **Testbarkeit:** Die Datenbeschaffung wird als `Callable` übergeben. Dadurch kann die
  Tabellenausgabe im Test ohne Datenbank geprüft werden: Ein Lambda ersetzt die
  Service-Methode und liefert Daten oder wirft gezielt eine `GueltigkeitException`
  beziehungsweise `DatenbankException`.

## Was sich verändert hat und was nicht
| Aspekt | Vorher | Nachher |
|---|---|---|
| Fachliche Ablehnung | "Hinweis: …" | unverändert |
| Technischer Fehler | "Systemfehler: …" (nur `RuntimeException`) | "Systemfehler: …" (alle `Exception`, auch geprüfte) |
| Tabelleninhalt (Tänzer) | alle Datensätze, gleiches Spaltenformat | unverändert |
| Ausgabe-Details | feste Trennlinie, keine Leerzeilen | Trennlinie aus Kopfzeilenlänge, Leerzeilen um den Titel |
| Kleidung | Spalte "Verfügbarkeit" | Spalte "Verfügbar", angepasste Spaltenbreiten |
| Veranstaltungen | Ausgabe in Listen-Schreibweise (`Arrays.toString`) | echte Tabelle mit Spaltenköpfen |
| Technischer Fehler (Buchungen) | zusätzlich `fehler.printStackTrace()` | nur noch "Systemfehler: …", kein Stacktrace |
| Buchungen | Spalte "Gebühren", Breite 12 | Spalte "Gebühr", Breite 6 |

Das fachliche Verhalten (Hinweis bei Ablehnung, Systemfehler bei technischem Problem, Rückgabewert)
ist unverändert. Geändert wurden nur Details der Ausgabe. Bei Veranstaltungen war die alte Version ein
Zwischenstand, die Ausgabe wurde dort bewusst verbessert.

## Absicherung durch Tests
`HelferMenu.ladeUndDruckeTabelle` wird mit Unit-Tests ohne Datenbank geprüft. Die
Datenbeschaffung wird durch Lambdas (`Callable`) ersetzt, die Konsolenausgabe wird in einen
Puffer umgeleitet und von dort geprüft. Die Aktion ist in allen drei Fällen der Aufruf von
`ladeUndDruckeTabelle`.

| Testfall | Ausgangslage                                                                  | Erwartetes Ergebnis                                                                                                |
|---|-------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------|
| `tabelleWirdAusgegebenWennDatenVorhanden` | Die Datenbeschaffung liefert eine Zeile (ID 1, Name Anna)                     | Rückgabe `true`; “Kopfzeile und Datenzeile stehen in der Ausgabe, es erscheint weder “Hinweis:” noch “Systemfehler:””                                                  |
| `fachlicheAblehnungWirdAlsHinweisAusgegeben` | Die Datenbeschaffung wirft `GueltigkeitException` ("Keinen Tänzer gefunden.") | Rückgabe `false`; Ausgabe enthält "Hinweis: Keinen Tänzer gefunden.", aber weder "Systemfehler:" noch eine Tabelle |
| `technischerFehlerWirdAlsSystemfehlerAusgegeben` | Die Datenbeschaffung wirft `DatenbankException`                               | Rückgabe `false`; Ausgabe enthält "Systemfehler: Fehler beim Laden", aber weder "Hinweis:" noch eine Tabelle       |

Die Tests liegen in `src/test/java/bedienung/HelferMenuTest.java`.