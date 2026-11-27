# Reproduzierbare Messung: Laufzeit von `erstelleBuchung`

## 1. Fragestellung

Wie lange dauert das Erstellen einer Buchung (`BuchungsService.erstelleBuchung`, ein Anwendungsfall mit
Transaktion), und **steigt die Zeit pro Buchung**, wenn mehr Tänzer und Kleidungsstücke in der Datenbank sind?

Hintergrund: Jede Buchung führt mehrere Datenbankzugriffe aus (Tänzer, Veranstaltung, Doppelbuchungsprüfung,
Kleidung lesen, Kleidungsstatus ändern, Buchung einfügen). Gemessen wird, ob die Laufzeit pro Buchung bei
wachsendem Datenbestand stabil bleibt. Eine Leistungssteigerung ist nicht das Ziel.

## 2. Testdaten

Vor jedem Messlauf wird die In-Memory-Datenbank vollständig neu aufgebaut:

1. `schema.sql` und `testdata.sql` (die üblichen Testdaten),
2. zusätzlich **n Tänzer** (männlich, gültige IBAN) und **n Einzelkostüme** (männlich, Größe S, Standard, frei),
   per `INSERT ... SELECT ... FROM SYSTEM_RANGE(1, n)`.

Es wird **eine** gemeinsame Veranstaltung (ID 5, buchbar) verwendet. Jeder neue Tänzer bucht ein eigenes
Kleidungsstück, sodass jede Buchung gültig ist. Nach dem Lauf wird geprüft, dass genau n neue Buchungen
vorhanden sind. Sonst bricht das Programm ab (kein ungültiges Messergebnis).

## 3. Messgröße und Vorgehen

- **Messgröße:** Laufzeit in Millisekunden für n aufeinanderfolgende Aufrufe von `erstelleBuchung`
  (`System.nanoTime()`), daraus Mikrosekunden pro Buchung.
- **Werte für n:** 50, 100, 200, 400.
- **Wiederholungen:** je n 5 Läufe, ausgewiesen werden Median, Minimum und Maximum.
- **Aufwärmlauf:** Ein Lauf mit n = 50 vorab, dessen Ergebnis verworfen wird (Klassenladen, JIT).
- **Nicht gemessen:** Datenbankaufbau und Erzeugen der Testdaten.

## 4. Durchführung

1. Projekt in IntelliJ öffnen, Maven-Abhängigkeiten laden.
2. `src/test/java/messung/LaufzeitMessung.java` öffnen und `main` starten (Run).
3. Die Tabelle wird auf der Konsole ausgegeben.

## 5. Ergebnis

Umgebung: _CPU Intel(R) Core(TM) i7-1360P, RAM 16GB, Windows, Java-Version 25, H2.

| Buchungen (n) | Median gesamt (ms) | Median pro Buchung (µs) | Min (ms) | Max (ms) |
|---------------|--------------------|-------------------------|----------|----------|
| 50            | 113,3              | 2266,3                  | 92,1     | 206,7    |
| 100           | 155,8              | 1557,7                  | 111,3    | 198,9    |
| 200           | 152,2              | 760,8                   | 136,2    | 166,5    |
| 400           | 189,5              | 473,8                   | 151,7    | 348,7    |

## 6. Auswertung

**Beobachtung.** Die Zeit pro Buchung sinkt von rund 2270 µs (n = 50) auf rund 470 µs (n = 400), obwohl der
Datenbestand wächst. Die Gesamtzeit steigt dagegen nur von 113 ms auf 190 ms, also um den Faktor 1,7 bei
8-facher Anzahl an Buchungen.

**Deutung.** Ein großer Teil der Zeit ist ein **fester Anteil, der nicht von n abhängt**. Je mehr Buchungen sich
diesen Anteil teilen, desto kleiner wird der Wert pro Buchung. Die Kennzahl "Zeit pro Buchung" ist deshalb für
kleine n irreführend. Aussagekräftiger ist der Zuwachs der Gesamtzeit: Zwischen n = 50 und n = 400 kommen etwa
76 ms für 350 weitere Buchungen hinzu, das sind **rund 0,2 ms (220 µs) je zusätzlicher Buchung**. Der feste
Anteil beträgt demnach grob 100 ms. (Diese Schätzung stammt aus den Medianen von n = 50 und n = 400.)

**Antwort auf die Fragestellung.** Es gibt keinen Hinweis darauf, dass der Aufwand pro Buchung mit wachsendem
Datenbestand steigt: Eine Buchung kostet auch bei 400 Datensätzen nur wenige Zehntelmillisekunden.

**Einschränkungen.**
- Die Läufe streuen stark (n = 50: 92 bis 207 ms; n = 400: 152 bis 349 ms). Der Median von n = 100 liegt über
  dem von n = 200. Kleine Unterschiede zwischen einzelnen n sind daher nicht aussagekräftig.
- Es wurden nur 5 Wiederholungen je n gemessen, und die In-Memory-Datenbank ist schneller als eine Datei-Datenbank.


**Einordnung zum Code.** `erstelleBuchung` liest das Kleidungsstück zweimal (einmal im `BuchungsService`, einmal im
`Kleidungsservice`) und öffnet eine Verbindung pro Aufruf. Die Messung gibt keinen Hinweis, dass dies spürbar ins
Gewicht fällt, da der Zuwachs je Buchung gering ist. Isoliert gemessen wurde es nicht. 
