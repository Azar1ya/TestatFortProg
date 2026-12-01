# TestatFortProg – Kostümverleih für Tanzveranstaltungen

[![Java CI with Maven](https://github.com/Azar1ya/TestatFortProg/actions/workflows/maven.yml/badge.svg)](https://github.com/Azar1ya/TestatFortProg/actions/workflows/maven.yml)

Konsolenanwendung in Java 25 für das Testat **Fortgeschrittene Programmierung** (Hochschule Weserbergland).
Ein Tanzverein verwaltet damit seine Tänzer, seinen Kostümbestand und Tanzveranstaltungen und meldet Tänzer
mit einem Kostüm zu Veranstaltungen an. Die Daten liegen dauerhaft in einer lokalen **H2-Datenbank** und werden
über **JDBC** gelesen und geschrieben.

---

## Inhalt

1. [Projektsteckbrief](#1-projektsteckbrief)
2. [Voraussetzungen](#2-voraussetzungen)
3. [Einrichtung](#3-einrichtung)
4. [Anwendung starten](#4-anwendung-starten)
5. [Tests ausführen](#5-tests-ausführen)
6. [Datenbank](#6-datenbank)
7. [Demonstration der drei Anwendungsfälle](#7-demonstration-der-drei-anwendungsfälle)
8. [Projektstruktur](#8-projektstruktur)
9. [Continuous Integration](#9-continuous-integration)
10. [Weitere Dokumentation](#10-weitere-dokumentation)

---

## 1. Projektsteckbrief

**Problem.** Tanzvereine besitzen einen Bestand an Turnier- und Gruppenkostümen, der an Mitglieder für
Veranstaltungen verliehen wird. Ohne Verwaltung ist unklar, welches Kostüm gerade verliehen ist, ob es zu
Größe und Geschlecht passt und ob ein Tänzer bereits für eine Veranstaltung angemeldet ist.

**Zielgruppe.** Kostüm- bzw. Turnierwarte eines Tanzvereins.

**Nutzen.** Eine Buchung meldet einen Tänzer zu einer Veranstaltung an und reserviert gleichzeitig ein passendes
Kostüm. Doppelbuchungen, zu kurzfristige Anmeldungen und bereits verliehene Kostüme werden abgelehnt.

**Anwendungsfälle und zentrale Fachregeln**

| Anwendungsfall                                         | Fachregeln                                                                                                                                                                                                                                                                                                                                                                                                                      |
|--------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **1. Tänzer verwalten** (anzeigen, anlegen, löschen)   | Vor- und Nachname dürfen nicht leer sein; Geschlecht `w` oder `m` (auch „Weiblich“/„Männlich“ wird akzeptiert); nur gültige deutsche IBAN (Prüfsumme via iban4j), IBAN wird ohne Leerzeichen gespeichert; ein Tänzer mit Buchung kann nicht gelöscht werden                                                                                                                                                                     |
| **2. Buchung erstellen** (Transaktion)                 | Veranstaltung muss mindestens **eine Woche** in der Zukunft liegen; ein Tänzer kann pro Veranstaltung nur **einmal** gebucht werden; Kostüm muss verfügbar sein und zum Geschlecht passen; Teammitglieder brauchen ein Gruppenkostüm; Gebühr **50,00 €** für Einzeltänzer, **0,00 €** für Teams. Kostümstatus ändern und Buchung einfügen erfolgen in **einer Transaktion** – scheitert ein Schritt, wird alles zurückgenommen  |
| **3. Kleidung und Veranstaltungen verwalten**          | Kleidung: Beschreibung nicht leer, Größe `XS`–`XL`, Art `Std` (Standard) oder `Lat` (Latein), parametrisierte Suche nach passenden freien Kostümen, Verfügbarkeit ändern. Veranstaltungen: Titel max. 50 Zeichen, Datum mindestens 1 Woche und höchstens 2 Jahre in der Zukunft                                                                                                                                                 |

**Dauerhaft gespeicherte Daten:** Veranstaltungen, Tänzer, Kleidung, Buchungen (siehe [Datenmodell](docs/Datenmodell.md)).

**Wichtige Fehlerfälle:** ungültige Eingaben, nicht vorhandene Datensätze (z. B. unbekannte ID), Doppelbuchung,
bereits verliehenes Kostüm, nicht erreichbare Datenbank. Fachliche Ablehnungen erscheinen als
„Hinweis“/„Fehler“ (`GueltigkeitException` und Unterklassen), technische Fehler als „Systemfehler“
(`DatenbankException`).

**Arbeitsaufteilung**

| Dateiname/Package-Bezeichnung                             | Marharyta Dmytruk | Rada Archangelski | Zusammen |
|-----------------------------------------------------------|-------------------|-------------------|----------|
| [Anforderungszuordnung.md](docs/Anforderungszuordnung.md) | x                 |                   |          |
| [Datenmodell.md](docs/Datenmodell.md)                     | x                 |                   |          |
| [Messung.md](docs/Messung.md)                             | x                 |                   |          |
| [Quellen_und_KI.md](docs/Quellen_und_KI.md)               | x                 |                   |          |
| [Refactoring.md](docs/Refactoring.md)                     |                   | x                 |          |
| [README.md](README.md)                                    | x                 |                   |          |
| [datenzugriff (Test)](src/test/java/datenzugriff)         | x                 |                   |          |
| [fachlogik (Test)](src/test/java/fachlogik)               | x                 |                   |          |
| [messung (Test)](src/test/java/messung)                   | x                 |                   |          |
| [testhilfe (Test)](src/test/java/testhilfe)               | x                 |                   |          |
| [bedienung (Test)](src/test/java/bedienung)               |                   | x                 |          |
| [modell (Test)](src/test/java/modell)                     |                   | x                 |          |
| [resources (Test)](src/test/resources)                    | x                 |                   |          |
| [bedienung](src/main/java/bedienung)                      |                   | x                 |          |
| [datenzugriff](src/main/java/datenzugriff)                |                   | x                 |          |
| [fachlogik](src/main/java/fachlogik)                      |                   | x                 |          |
| [modell](src/main/java/modell)                            |                   | x                 |          |
| [example (Main)](src/main/java/org/example)               |                   | x                 |          |
| [exception](src/main/java/exception)                      |                   |                   | x        |
| [resources](src/main/resources)                           |                   |                   | x        |
| [.gitignore](.gitignore)                                  |                   |                   | x        |
| [pom.xml](pom.xml)                                        |                   |                   | x        |
| [qodana.yaml](qodana.yaml)                                | x                 |                   |          |

*Hinweis: Die oben stehende Aufteilung bildet die Hauptverantwortlichkeiten der einzelnen Projektbereiche ab. 
Im Zuge der gemeinsamen Integration, Fehlersuche (Debugging) und Code-Überarbeitung wurden teilweise 
auch kleinere Anpassungen an den Komponenten der jeweiligen Projektpartnerin vorgenommen.*

---

## 2. Voraussetzungen

| Werkzeug       | Version                    | Hinweis                                                      |
|----------------|----------------------------|--------------------------------------------------------------|
| JDK            | **25**                     | z. B. Eclipse Temurin 25 (`java -version` prüfen)            |
| Maven          | 3.9 oder neuer             | in IntelliJ bereits enthalten                                |
| IDE (optional) | IntelliJ IDEA oder Eclipse | Lombok-Plugin aktivieren / Annotation Processing einschalten |
| Git            | beliebig                   | zum Klonen                                                   |

Eine separate Datenbankinstallation ist **nicht** nötig – H2 wird als Maven-Abhängigkeit eingebunden.

---

## 3. Einrichtung

```bash
git clone https://github.com/Azar1ya/TestatFortProg.git
cd TestatFortProg
mvn clean package
```

`mvn clean package` lädt alle Abhängigkeiten (H2, JUnit 5, iban4j, Lombok), kompiliert, führt alle Tests aus
und erzeugt die ausführbare Datei `target/TestatFortProg-1.0-SNAPSHOT.jar`.

**In IntelliJ:** *File → Open* → Ordner `TestatFortProg` wählen → als Maven-Projekt importieren →
Project SDK auf **Java 25** stellen. Unter *Settings → Build → Compiler → Annotation Processors*
muss „Enable annotation processing“ aktiv sein (für Lombok).

---

## 4. Anwendung starten

**Kommandozeile** (aus dem Projektordner):

```bash
java -jar target/TestatFortProg-1.0-SNAPSHOT.jar
```

**IntelliJ:** `src/main/java/org/example/Main.java` öffnen und *Run* ausführen.
Als Arbeitsverzeichnis muss der Projektordner eingestellt sein (Standard), da die Datenbankdatei relativ dazu
in `./data/` angelegt wird.

Beim **ersten Start** wird die Datenbank automatisch aus `schema.sql` und `demo-data.sql` aufgebaut:

```
Datenbank wurde neu aufgebaut und mit Startdaten befüllt.
```

Bei jedem weiteren Start wird der vorhandene Datenbestand verwendet. Bedienung über das Hauptmenü:

```
=== Hauptmenü ===
1. Buchungsverwaltung
2. Tänzerverwaltung
3. Kleidungsverwaltung
4. Veranstaltungsverwaltung
0. Exit
```

**Datenbestand zurücksetzen:** Anwendung beenden, den Ordner `data/` löschen und neu starten – die
Startdaten werden dann erneut eingespielt.

---

## 5. Tests ausführen

```bash
mvn clean test
```

In IntelliJ: Rechtsklick auf `src/test/java` → *Run 'All Tests'*.

- **46 automatisierte JUnit-5-Tests**, davon **26 Integrationstests mit einer echten H2-Datenbank**
  (In-Memory) und 20 Tests ohne Datenbank (Fachregeln, Fehlerfälle, Menüausgabe).
- Enthalten sind ein **erfolgreicher Commit** und ein **gezielt ausgelöster Rollback**
  (`BuchungsServiceTest.fehlerBeimZweitenSchreibschrittMachtAllesRueckgaengig`), bei dem der Datenbestand
  (Kostümstatus, Anzahl der Buchungen) geprüft wird – nicht nur die Exception.
- Die Tests sind **unabhängig vom persönlichen Datenbestand**: `testhilfe/DatenBankTestBasis` schaltet auf die
  In-Memory-Datenbank um, führt vor **jedem** Test `DROP ALL OBJECTS` aus und spielt `schema.sql` und
  `src/test/resources/testdata.sql` neu ein. Die Datei-Datenbank in `data/` wird von den Tests nie angefasst.
- Verbindungsfehler werden in `VerbindungsfehlerTest` über eine absichtlich ungültige JDBC-URL simuliert.

Die Zuordnung jedes Tests zu Anwendungsfall, Ausgangslage, Aktion und erwartetem Ergebnis steht in
[docs/Anforderungszuordnung.md](docs/Anforderungszuordnung.md).

---

## 6. Datenbank

| Eigenschaft         | Wert                                                                                                       |
|---------------------|------------------------------------------------------------------------------------------------------------|
| System              | **H2 Database Engine** (eingebettet, über JDBC)                                                            |
| Version             | **2.3.232** – einheitlich in `pom.xml` für Anwendung, lokale Tests und CI                                  |
| Anwendung           | Datei-Datenbank `jdbc:h2:./data/testatdb;AUTO_SERVER=TRUE;DB_CLOSE_DELAY=-1` → Datei `data/testatdb.mv.db` |
| Tests / CI          | In-Memory-Datenbank `jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1`                                                 |
| Benutzer / Passwort | `sa` / `1234` (nur lokal)                                                                                  |
| Konfiguration       | `src/main/java/datenzugriff/DatabaseManager.java`                                                          |

**Begründung für H2:** keine Server- oder Containereinrichtung nötig, das Projekt läuft auf jedem Rechner und in
GitHub Actions allein über die Maven-Abhängigkeit. Mit `AUTO_SERVER=TRUE` kann die Datei parallel z. B. in der
IntelliJ-Datenbankansicht geöffnet werden.

**SQL-Skripte und Ausführungsreihenfolge**

| Reihenfolge | Skript                             | Zweck                                                                                                                                    |
|-------------|------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------|
| 1           | `src/main/resources/schema.sql`    | Tabellen `Veranstaltungen`, `Taenzer`, `Kleidung`, `Buchungen` mit Primärschlüsseln, 3 Fremdschlüsseln und `UNIQUE (VAT_ID, Taenzer_ID)` |
| 2a          | `src/main/resources/demo-data.sql` | Startdaten der Anwendung (nur beim ersten Start)                                                                                         |
| 2b          | `src/test/resources/testdata.sql`  | Testdaten (nur in Tests und CI) – mind. 5 Datensätze je Tabelle                                                                          |

Test- und Anwendungsdaten sind getrennt. Datenbankdateien werden nicht mitgeliefert (`*.mv.db` und `data/`
stehen in `.gitignore`); die Skripte reichen für den vollständigen Neuaufbau.

---

## 7. Demonstration der drei Anwendungsfälle

Ausgangspunkt ist eine frische Datenbank (Ordner `data/` löschen, Anwendung starten). Die IDs beziehen sich auf
die Startdaten aus `demo-data.sql`. Die Schritte in dieser Reihenfolge ausführen.

### Anwendungsfall 1 – Tänzer verwalten

1. `2` Tänzerverwaltung → `1` Alle Tänzer anzeigen: sechs Tänzer erscheinen.
2. `2` Tänzer hinzufügen: z. B. Vorname `  Lena `, Nachname `Schulz`, Geschlecht `Weiblich`,
   IBAN `DE89 3704 0044 0532 0130 00` → wird gespeichert, Vorname getrimmt, Geschlecht als `w`,
   IBAN ohne Leerzeichen.
3. **Fehlerfall:** erneut anlegen mit IBAN `AT61 1904 3002 3457 3201` → Ablehnung (nur deutsche IBAN).
4. **Fehlerfall:** `3` Tänzer löschen mit ID `1` (Andrea Baumann hat eine Buchung) → Ablehnung, Bestand unverändert.
5. `3` Tänzer löschen mit der ID der eben angelegten Tänzerin → wird gelöscht.

### Anwendungsfall 2 – Buchung erstellen (Transaktion)

1. `1` Buchungsverwaltung → `1` Alle Buchungen anzeigen: fünf Buchungen.
2. `2` Buchung hinzufügen: Veranstaltung `6` (Regionalturnier), Tänzer `5` (Morkov Rot, männlich),
   Kleidungsstück `6` (Wind, männlich, frei), Einzelbuchung → Buchung mit Gebühr 50,00 € gespeichert,
   Kostüm 6 ist anschließend nicht mehr verfügbar (prüfbar unter *Kleidungsverwaltung → Alle Kleidungsstücke anzeigen*).
3. **Fehlerfall Doppelbuchung:** Veranstaltung `5`, Tänzer `3` (ist bereits gebucht) → Ablehnung.
4. **Fehlerfall verliehenes Kostüm:** Veranstaltung `6`, Tänzer `4`, Kleidungsstück `5` (verliehen) → Ablehnung.
5. **Grenzfall:** Veranstaltung `2` mit dem Datum 09.11.2026 (Datum liegt in der Vergangenheit) → Ablehnung.

Der Rollback bei einem technischen Fehler im zweiten Schreibschritt lässt sich über die Konsole nicht gezielt
auslösen; er wird automatisiert in `BuchungsServiceTest.fehlerBeimZweitenSchreibschrittMachtAllesRueckgaengig`
nachgewiesen (`mvn test -Dtest=BuchungsServiceTest`).

### Anwendungsfall 3 – Kleidung und Veranstaltungen verwalten

1. `3` Kleidungsverwaltung → `2` Kleidungsstück hinzufügen: Beschreibung `Saphir`, Größe ` m `,
   Geschlecht `Weiblich`, Art `Standard` → gespeichert als `M`, `w`, `Std`, verfügbar.
2. **Fehlerfall:** Größe `XXL` → Ablehnung mit Hinweis auf das Feld.
3. `3` Verfügbarkeit ändern: Kleidungsstück `1` auf „verfügbar“ setzen → Status geändert.
   Erneut auf denselben Status setzen → Ablehnung, Status unverändert.
4. Die **parametrisierte Suche** nach passenden freien Kostümen wird beim Buchen (Anwendungsfall 2) verwendet;
   SQL-Injection-Versuche bleiben wirkungslos (`KleidungsserviceIntegrationTest.sqlInjectionInDerSucheBleibtWirkungslos`).
5. `4` Veranstaltungsverwaltung → `2` Veranstaltung hinzufügen mit einem Datum in ca. einem Monat → gespeichert.
   **Grenzfall:** Datum in 3 Tagen → Ablehnung (Mindestvorlauf eine Woche).

---

## 8. Projektstruktur

Bedienung, Fachlogik und Datenzugriff sind in getrennten Paketen umgesetzt:

```
src/main/java
├── org/example/Main.java     Einstiegspunkt, verdrahtet DAOs, Services und Menüs
├── bedienung/                Konsolenmenüs (Haupt-, Tänzer-, Kleidungs-, Veranstaltungs-, Buchungsmenü, HelferMenu)
├── fachlogik/                Services mit Fachregeln und Transaktionssteuerung
├── datenzugriff/             DAO-Klassen (JDBC, PreparedStatement) und DatabaseManager
├── modell/                   Fachklassen Taenzer, Kleidung, Veranstaltung, Buchung
└── exception/                GueltigkeitException (fachlich) und Unterklassen, DatenbankException (technisch)

src/main/resources            schema.sql, demo-data.sql
src/test/java
├── fachlogik/                Unit- und Integrationstests der Services, Rollback, Verbindungsfehler
├── datenzugriff/SchemaTest   Fremdschlüssel und Eindeutigkeit im Schema
├── modell/, bedienung/       Unit-Tests für Veranstaltung.istBuchbar und HelferMenu
├── testhilfe/                Basisklassen für Datenbank- und Unit-Tests
└── messung/LaufzeitMessung   reproduzierbare Laufzeitmessung (main-Methode, kein JUnit-Test)
src/test/resources            testdata.sql
docs/                         Qualitätsnachweise und Projektdokumentation
```

Ressourcen (Connection, Statement, ResultSet) werden durchgängig mit **try-with-resources** geschlossen,
Nutzereingaben ausschließlich als SQL-Parameter gebunden.

---

## 9. Continuous Integration

Der Workflow [`.github/workflows/maven.yml`](.github/workflows/maven.yml) läuft bei jedem Push und Pull Request:

1. Repository auschecken, **JDK 25 (Temurin)** einrichten
2. `mvn -B clean test` – baut das Projekt und führt alle Tests aus; die Tests bauen pro Lauf eine frische
   In-Memory-H2-Datenbank aus `schema.sql` und `testdata.sql` auf
3. `mvn -B clean verify` – erzeugt die ausführbare JAR
4. JAR als Build-Artefakt hochladen

SQL-, Build- oder Testfehler lassen den Lauf fehlschlagen. Es werden keine vorbereiteten Dateien oder
Datenbanken benötigt. Zusätzlich prüft `qodana_code_quality.yml` die Codequalität (veraltet).

---

## 10. Weitere Dokumentation

| Dokument                                                        | Inhalt                                                                                 |
|-----------------------------------------------------------------|----------------------------------------------------------------------------------------|
| [docs/Anforderungszuordnung.md](docs/Anforderungszuordnung.md)  | Zuordnung der Bewertungskriterien zu Funktionen und Tests; Testfälle je Anwendungsfall |
| [docs/Datenmodell.md](docs/Datenmodell.md)                      | ER-Diagramm und Tabellenbeschreibung                                                   |
| [docs/Messung.md](docs/Messung.md)                              | Reproduzierbare Laufzeitmessung von `erstelleBuchung`                                  |
| [docs/Refactoring.md](docs/Refactoring.md)                      | Zwei Refactorings mit Vorher-Nachher-Vergleich und absichernden Tests                  |
| [docs/Quellen_und_KI.md](docs/Quellen_und_KI.md)                | Verwendete Quellen und eingesetzte KI-Unterstützung                                    |
