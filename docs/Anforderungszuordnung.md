# Anforderungszuordnung und Testfälle

Alle Tests: `mvn clean test`. Gesamt **46 automatisierte Tests**, davon **26 mit tatsächlicher Datenbank**
(In-Memory-H2, vor jedem Test frisch aufgebaut) und 13 ohne Datenbank.

## 1. Anforderungen zu Funktionen und Tests

| Nr. | Anforderung | Umsetzung | Nachweis (Tests) |
|---|---|---|---|
| 1 | Mindestens 3 Anwendungsfälle | Tänzer verwalten (`TaenzerService`), Buchung erstellen (`BuchungsService`), Kleidung und Veranstaltungen verwalten (`Kleidungsservice`, `Veranstaltungsservice`) |  |
| 2 | Datenmodell: 3+ Tabellen, PK, 2+ FK | `schema.sql`: 4 Tabellen, 3 Fremdschlüssel, `UNIQUE (VAT_ID, Taenzer_ID)` | `SchemaTest`: Fremdschlüssel, Eindeutigkeit |
| 3 | JDBC: Anlegen, Lesen, Ändern, Löschen, parametrisierte Suche | DAO-Klassen mit `PreparedStatement` | Anlegen: `taenzerWirdAngelegtUndVereinheitlicht`; Löschen: `taenzerOhneBuchungWirdGeloescht`; Ändern: `verfuegbarkeitWirdGeaendert`; Suche: `sucheLiefertPassendesKleidungsstueck`; Parameterbindung: `sqlInjectionInDerSucheBleibtWirkungslos` |
| 4 | Transaktion mit 2+ Schreibschritten | `BuchungsService.erstelleBuchung` (Kleidungsstatus ändern + Buchung einfügen, Commit/Rollback) | Commit: `einzelbuchungWirdGespeichert`, `teambuchungIstGebuehrenfrei`; Rollback: `fehlerBeimZweitenSchreibschrittMachtAllesRueckgaengig` |
| 5 | Fehlerbehandlung | `GueltigkeitException` (fachlich), `DatenbankException` (technisch) | Eingaben: `TaenzerServiceTest`, `VeranstaltungsserviceTest`, `KleidungsserviceTest`; fehlende Datensätze: `unbekannterTaenzerKannNichtGeloeschtWerden`, `unbekannteKleidIdWirdAbgelehnt`, `unbekannteVeranstaltungWirdAbgelehnt`, `unbekannterTaenzerWirdAbgelehnt`; Verbindung: `VerbindungsfehlerTest`; Unterscheidung: `technischerFehlerWirdAlsDatenbankExceptionGemeldet` |
| 6 | Ressourcen werden geschlossen | try-with-resources für Connection, Statement und ResultSet in allen DAO- und Service-Klassen | Code-Review |
| 7 | Struktur und Lesbarkeit | Pakete `bedienung`, `fachlogik`, `datenzugriff`, `modell`, `exception`; Javadoc mit Fachregeln | Code-Review |
| 8 | SQL und Testdaten reproduzierbar | `schema.sql`, `demo-data.sql`, `testdata.sql`; je Tabelle mindestens 5 Datensätze (Veranstaltungen 6, Tänzer 6, Kleidung 12, Buchungen 5) | `DatenbankTestBasis` baut vor jedem Test neu auf |
| 9 | Mindestens 12 Tests mit aussagekräftigen Assertions | 39 Tests | alle Testklassen |
| 10 | Mindestens 6 Datenbanktests mit Commit und Rollback | 26 Datenbanktests | Rollback prüft Datenbestand (Kleidungsstatus, Anzahl und Existenz der Buchung) |
| 11 | Wiederholbarkeit, Trennung von Test- und Anwendungsdaten | In-Memory-DB für Tests, `DROP ALL OBJECTS` + Skripte vor jedem Test, `testdata.sql` nur in `src/test` | `DatenbankTestBasis`, `UnitTestBasis` |
| 12 | GitHub Actions | `.github/workflows/maven.yml` | grüner Lauf im Actions-Tab |
| 13 | Reproduzierbare Messung | `src/test/java/messung/LaufzeitMessung.java` | [Messung.md](Messung.md) |
| 14 | Refactoring mit Vorher/Nachher | Regel "Veranstaltung mindestens eine Woche im Voraus" in `Veranstaltung.istBuchbar` gebündelt | [Refactoring.md](Refactoring.md); bestehende Fachtests sichern das Verhalten ab |
| 15 | Abgabe und Anleitung | README, docs-Ordner | [README](../README.md) |

## 2. Testfälle je Anwendungsfall

### Anwendungsfall 1: Tänzer verwalten

| Fall | Ausgangslage | Aktion | Erwartetes Ergebnis | Test |
|---|---|---|---|---|
| Normal | 6 Tänzer, IBAN noch nicht vorhanden | Tänzer mit Leerzeichen im Vornamen, Geschlecht "Weiblich" und IBAN mit Leerzeichen anlegen | 7 Tänzer; Vorname getrimmt, Geschlecht `w`, IBAN ohne Leerzeichen gespeichert | `taenzerWirdAngelegtUndVereinheitlicht` |
| Normal | Tänzer 5 hat keine Buchung | Tänzer 5 löschen | Tänzer 5 existiert nicht mehr, einer weniger | `taenzerOhneBuchungWirdGeloescht` |
| Fehler | Tänzer 1 hat eine Buchung | Tänzer 1 löschen | Ablehnung (`GueltigkeitException`), Bestand unverändert | `taenzerMitBuchungWirdNichtGeloescht` |
| Fehler | Tänzer 99 existiert nicht | Tänzer 99 löschen | Ablehnung, Bestand unverändert | `unbekannterTaenzerKannNichtGeloeschtWerden` |
| Fehler | Vorname nur Leerzeichen | Tänzer registrieren | Ablehnung, Meldung nennt "Vorname" | `leererVornameWirdAbgelehnt` |
| Fehler | Geschlecht "x" | Tänzer registrieren | Ablehnung, Meldung nennt "Geschlecht" | `ungueltigesGeschlechtWirdAbgelehnt` |
| Fehler | IBAN beginnt mit AT | Tänzer registrieren | Ablehnung, Hinweis auf DE | `auslaendischeIbanWirdAbgelehnt` |
| Grenzfall | deutsche IBAN, falsche Prüfsumme | Tänzer registrieren | Ablehnung, IBAN ungültig | `ibanMitFalscherPruefsummeWirdAbgelehnt` |
| Technisch | gültige Eingaben, DAO wirft `SQLException` | Tänzer registrieren | `DatenbankException` (nicht fachlich), Ursache bleibt erhalten | `technischerFehlerWirdAlsDatenbankExceptionGemeldet` |

### Anwendungsfall 2: Buchung erstellen

| Fall | Ausgangslage | Aktion | Erwartetes Ergebnis | Test |
|---|---|---|---|---|
| Normal | Tänzer 5 ohne Buchung, Veranstaltung 5 buchbar, Kleid 6 frei | Einzelbuchung erstellen | eine Buchung mehr, Gebühr 50.00, Kleid 6 nicht mehr verfügbar | `einzelbuchungWirdGespeichert` |
| Normal | Kleid 11 (Gruppenkostüm) frei | Teambuchung erstellen | Gebühr 0.00, Kleid 11 nicht mehr verfügbar | `teambuchungIstGebuehrenfrei` |
| Fehler (Rollback) | Kleid 6 frei, DAO scheitert beim Einfügen der Buchung | Buchung erstellen | `DatenbankException`; Kleid 6 weiterhin verfügbar, keine neue Buchung | `fehlerBeimZweitenSchreibschrittMachtAllesRueckgaengig` |
| Fehler | Tänzerin 3 ist bereits für Veranstaltung 5 gebucht | erneut buchen | `BuchungBereitsVorhandenException`, Bestand unverändert | `doppelbuchungWirdAbgelehnt` |
| Fehler | Kleid 5 ist verliehen | Kleid 5 buchen | `KleidungsStatusException`, keine Buchung | `verlieheneKleidungWirdAbgelehnt` |
| Fehler | Tänzer 5 männlich, Kleid 2 weiblich | buchen | Ablehnung, Bestand unverändert | `falschesGeschlechtWirdAbgelehnt` |
| Grenzfall | Veranstaltung 3 in 3 Tagen | buchen | Ablehnung, Bestand unverändert | `zuKurzfristigeVeranstaltungWirdAbgelehnt` |
| Normal / Grenzfall | Veranstaltung 5 buchbar; neue Veranstaltung in genau 7 Tagen | Eingabe prüfen | keine Ablehnung | `buchbareVeranstaltungWirdAkzeptiert`, `veranstaltungInGenauEinerWocheIstBuchbar` |
| Fehler | Veranstaltung 99 / 3 Tage entfernt / Tänzer 99 | Eingabe prüfen | `GueltigkeitException` mit verständlicher Meldung | `unbekannteVeranstaltungWirdAbgelehnt`, `zuKurzfristigeVeranstaltungWirdAbgelehnt` (Prüfung), `unbekannterTaenzerWirdAbgelehnt` |
| Normal | Tänzer 5 existiert | Eingabe prüfen | keine Ablehnung | `vorhandenerTaenzerWirdAkzeptiert` |
| Technisch | Datenbank nicht erreichbar | Buchung erstellen / Tänzerliste laden | `DatenbankException` mit verständlicher Meldung | `verbindungsfehlerBeimBuchenWirdGemeldet`, `verbindungsfehlerBeimLadenWirdGemeldet` |
| Schema | Tabelle Buchungen mit Testdaten | Buchung mit unbekannter Veranstaltung, Tänzer oder Kleidung bzw. doppelter Kombination direkt einfügen | `SQLException` (Constraint), Anzahl unverändert | `fremdschluesselVerhindernUngueltigeBuchungen`, `doppelteKombinationWirdVonDerDatenbankAbgelehnt` |

### Anwendungsfall 3: Kleidung und Veranstaltungen verwalten

| Fall | Ausgangslage | Aktion | Erwartetes Ergebnis | Test |
|---|---|---|---|---|
| Normal | 12 Kleidungsstücke | Kleidung mit Größe " m ", Geschlecht "Weiblich", Art "Standard" anlegen | 13 Stück; Größe `M`, Geschlecht `w`, Art `Std`, verfügbar | `kleidungWirdAngelegtUndVereinheitlicht` |
| Normal | nur Kleid 6 passt (m, S, Std, Einzel, frei) | Suche mit diesen Kriterien | genau ein Treffer, ID 6 | `sucheLiefertPassendesKleidungsstueck` |
| Fehler | kein männliches Kleid in XS | Suche | `GueltigkeitException` (kein Treffer) | `sucheOhneTrefferWirdGemeldet` |
| Sicherheit | 12 Kleidungsstücke | Suche mit `S'; DROP TABLE Kleidung; --` und `' OR '1'='1` | keine Treffer, Tabelle unverändert | `sqlInjectionInDerSucheBleibtWirkungslos` |
| Normal | Kleid 1 verliehen | Verfügbarkeit auf "verfügbar" setzen | Status in der Datenbank geändert | `verfuegbarkeitWirdGeaendert` |
| Fehler | Kleid 1 bereits verliehen | erneut auf "nicht verfügbar" setzen | `KleidungsStatusException`, Status unverändert | `gleicherStatusWirdAbgelehnt` |
| Fehler | Kleid 99 existiert nicht | Status ändern | `GueltigkeitException` | `unbekannteKleidIdWirdAbgelehnt` |
| Fehler | Beschreibung leer / Größe XXL / Art "Unbekannt" | Kleidung registrieren | Ablehnung, Meldung nennt das Feld | `leereBeschreibungWirdAbgelehnt`, `ungueltigeGroesseWirdAbgelehnt`, `unbekannteKleidungsartWirdAbgelehnt` |
| Grenzfall | Datum in 6 Tagen / in 2 Jahren + 1 Tag | Veranstaltung registrieren | Ablehnung (Frist 1 Woche / 2 Jahre) | `datumUnterEinerWocheWirdAbgelehnt`, `datumJenseitsZweiJahrenWirdAbgelehnt` |
| Fehler | Titel mit 51 Zeichen | Veranstaltung registrieren | Ablehnung, Meldung nennt 50 Zeichen | `zuLangerTitelWirdAbgelehnt` |

### Übergreifend: Tabellenausgabe in der Konsole (Absicherung Refactoring 1)
 
Betrifft alle Listenansichten der drei Anwendungsfälle (Tänzer, Buchungen, Kleidung, Veranstaltungen). Die Datenbeschaffung wird durch ein Lambda ersetzt, die Konsolenausgabe wird abgefangen und geprüft.
 
| Fall | Ausgangslage | Aktion | Erwartetes Ergebnis | Test |
|---|---|---|---|---|
| Normal | Datenbeschaffung liefert eine Zeile (ID 1, Anna) | `ladeUndDruckeTabelle` aufrufen | Rückgabe `true`; Kopf- und Datenzeile ausgegeben, weder "Hinweis:" noch "Systemfehler:" | `tabelleWirdAusgegebenWennDatenVorhanden` |
| Fehler (fachlich) | Datenbeschaffung wirft `GueltigkeitException` ("Keinen Tänzer gefunden.") | `ladeUndDruckeTabelle` aufrufen | Rückgabe `false`; "Hinweis: Keinen Tänzer gefunden.", keine Tabelle, kein "Systemfehler:" | `fachlicheAblehnungWirdAlsHinweisAusgegeben` |
| Fehler (technisch) | Datenbeschaffung wirft `DatenbankException` | `ladeUndDruckeTabelle` aufrufen | Rückgabe `false`; "Systemfehler: Fehler beim Laden", keine Tabelle, kein "Hinweis:" | `technischerFehlerWirdAlsSystemfehlerAusgegeben` |

## 3. Testklassen im Überblick

| Klasse | Art | Anzahl |
|---|---|---|
| `BuchungsServiceTest` | Datenbank | 7 |
| `BuchungsServicePruefungTest` | Datenbank | 6 |
| `TaenzerServiceIntegrationTest` | Datenbank | 4 |
| `KleidungsserviceIntegrationTest` | Datenbank | 7 |
| `SchemaTest` | Datenbank | 2 |
| `TaenzerServiceTest` | ohne Datenbank | 5 |
| `VeranstaltungsserviceTest` | ohne Datenbank | 3 |
| `KleidungsserviceTest` | ohne Datenbank | 3 |
| `VerbindungsfehlerTest` | ohne Datenbank | 2 |
| `VeranstaltungTest` | ohne Datenbank | 4 |
| `HelferMenuTest` | ohne Datenbank | 3 |
| **Summe** | | **39** |
