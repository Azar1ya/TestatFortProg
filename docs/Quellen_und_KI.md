# Quellen und KI-Unterstützung

## Verwendete Quellen

- Unterlagen und Aufgabenblatt der Lehrveranstaltung Fortgeschrittene Programmierung (Hochschule Weserbergland)
- H2 Database Engine: Dokumentation (Features, SQL-Grammatik, `RUNSCRIPT`, `SYSTEM_RANGE`, Verbindungs-URLs)
- Oracle JDBC-Dokumentation (`PreparedStatement`, Transaktionen, try-with-resources)
- JUnit 5 User Guide
- iban4j (IBAN-Validierung), Project Lombok

## Eingesetzte KI-Unterstützung

Eingesetzt wurde **Claude (Anthropic, Modell Claude Sonnet 5.5)** als Assistent. Verwendungszwecke:

| Bereich                   | Art der Unterstützung                                                                                                                                                                                                    |
|---------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Review                    | Durchsicht von Quellcode, SQL-Skripten und Build-Dateien anhand der Bewertungskriterien; Hinweise auf Schwächen (zum Beispiel abgelaufene Datumswerte in Testdaten, vermischte Test- und Anwendungsdaten, `System.exit`) |
| Tests                     | Testkonzept sowie Entwürfe der automatisierten Tests, der Testdaten für Tests und der Basisklassen                                                                                                                       |
| Refactoring und Fachlogik | Vorschläge für `istBuchbar`, frühe Eingabeprüfungen im Buchungsablauf und das Entfernen von `System.exit`                                                                                                                |
| Dokumentation             | Entwürfe für README, Anforderungszuordnung, Datenmodell, Javadoc und Commit-/Pull-Request-Texte                                                                                                                          |
| CI                        | Hinweise zur Erweiterung des Workflows um `verify` und das Hochladen der JAR-Datei                                                                                                                                       |

Die Ergebnisse wurden vom Team geprüft, angepasst und in das Projekt übernommen. Die Messergebnisse in
[Messung.md](Messung.md) stammen aus eigenen Läufen.