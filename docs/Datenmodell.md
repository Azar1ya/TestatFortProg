# Datenmodell

Vier Tabellen in H2. Das Schema steht in `src/main/resources/schema.sql` und wird von Anwendung und Tests
identisch verwendet.

```mermaid
erDiagram
    VERANSTALTUNGEN ||--o{ BUCHUNGEN : "enthält"
    TAENZER ||--o{ BUCHUNGEN : "bucht"
    KLEIDUNG ||--o{ BUCHUNGEN : "wird ausgeliehen in"

    VERANSTALTUNGEN {
        int VAT_ID PK
        varchar VAT_Name
        date Datum
    }
    TAENZER {
        int Taenzer_ID PK
        varchar Vorname
        varchar Nachname
        varchar Geschlecht
        varchar IBAN
    }
    KLEIDUNG {
        int Kleid_ID PK
        varchar Beschreibung
        boolean Verfuegbarkeit
        varchar Groesse
        varchar Geschlecht
        varchar Kleidungsart
        boolean Gruppenkostuem
    }
    BUCHUNGEN {
        int Buchung_ID PK
        int VAT_ID FK "UNIQUE zusammen mit Taenzer_ID"
        int Taenzer_ID FK "UNIQUE zusammen mit VAT_ID"
        int Kleid_ID FK
        boolean TeilDesTeams
        decimal Gebuehr
    }
```

## Beschreibung

| Tabelle             | Bedeutung                                                       | Besonderheiten                                                                                                                                          |
|---------------------|-----------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------|
| `Veranstaltungen`   | Tanzveranstaltungen mit Datum                                   | Eintrag 1 "Ohne Veranstaltung" (Datum 9999-12-31) steht für eine Leihe ohne Termin (kann aber wie die andere Veranstaltungen nur einmal gebucht werden) |
| `Taenzer`           | Personen, die Kostüme ausleihen                                 | `Geschlecht` ist `w` oder `m`; IBAN ohne Leerzeichen                                                                                                    |
| `Kleidung`          | Kostümbestand                                                   | `Verfuegbarkeit` ist standardmäßig `true`; `Kleidungsart` ist `Std` oder `Lat`; `Gruppenkostuem` kennzeichnet Teamkostüme                               |
| `Buchungen`         | Anmeldung eines Tänzers zu einer Veranstaltung mit einem Kostüm | Fremdschlüssel auf alle drei anderen Tabellen; `UNIQUE (VAT_ID, Taenzer_ID)` verhindert Doppelbuchungen; Gebühr 0.00 für Teams, 50.00 für Einzeltänzer  |

Die Fremdschlüssel sorgen dafür, dass ein Tänzer, eine Veranstaltung oder ein Kostüm mit bestehender Buchung
nicht gelöscht werden kann. Das wird durch `SchemaTest` und `TaenzerServiceIntegrationTest` nachgewiesen.