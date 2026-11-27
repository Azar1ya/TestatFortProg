package bedienung;

import exception.DatenbankException;
import modell.TabellenFormatierbar;

import exception.GueltigkeitException;

import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import java.util.OptionalInt;
import java.util.Scanner;
import java.util.InputMismatchException;
import java.util.concurrent.Callable;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * Stellt zentrale Hilfsmethoden für die Konsoleneingabe und -ausgabe bereit.
 * Kapselt den Scanner und sorgt für fehlerresistente Benutzereingaben.
 */
public class HelferMenu {
    private static final DateTimeFormatter DATUM_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    // Man muss den Scanner in dem Fall nicht schließen
    // Java Virtual Machine (JVM) schließt dieses beim Beenden von Programm automatisch
    Scanner sc = new Scanner(System.in);

    /**
     * Unterbricht den Programmablauf und wartet auf eine Bestätigung (Enter) des Benutzers.
     * Dient der besseren Lesbarkeit von Erfolgs- und Fehlermeldungen vor Menüwechseln.
     */
    public void pausiere() {
        System.out.println("\n[Zum Fortfahren drücken Sie bitte 'Enter']");
        sc.nextLine();
    }

    /**
     * Fordert den Benutzer zur Eingabe einer ganzen Zahl auf und fängt Falscheingaben (z.B. Buchstaben) sicher ab.
     *
     * @return Die validierte Ganzzahl.
     */
    public int intEingeben() {
        while (true) {
            try {
                int wahl = sc.nextInt();
                sc.nextLine();
                return wahl;
            } catch (InputMismatchException e) {
                System.out.println("Fehler! Geben Sie bitte eine ganze Zahl ein:");
                sc.nextLine();
            }
        }
    }

    /**
     * Fordert den Benutzer zur Eingabe eines Textes auf und verhindert leere (blank) Eingaben.
     *
     * @param text Der Anzeigetext für den Benutzer.
     * @return Der validierte Text-String.
     */
    public String textEingeben(String text) {
        System.out.println(text);
        String waehle;

        while (true) {
            waehle = sc.nextLine();
            if (waehle.trim().isBlank()) {
                System.out.println("Der Textfeld darf nicht leer sein.");
                System.out.println(text);
            }
            else  {
                return waehle;
            }
        }
    }

    /**
     * Fordert den Benutzer zur Eingabe eines Datums im Format "TT.MM.JJJJ" auf und validiert das Format.
     *
     * @param text Der Anzeigetext für den Benutzer.
     * @return Das validierte LocalDate-Objekt.
     */
    public LocalDate datumEingeben(String text) {
        System.out.println(text);
        String datum;

        while (true) {
            datum = sc.nextLine();
            if (datum.trim().isBlank()) {
                System.out.println("Das Datum darf nicht leer sein.");
                System.out.println(text);
            }
            else  {
                try {
                    return LocalDate.parse(datum, DATUM_FORMAT);
                }
                catch (DateTimeParseException e) {
                    System.out.println("Ungültige Eingabe. Bitte geben Sie das Datum im Format TT.MM.JJJJ (inklusive führende Nullen) ein:");
                }
            }
        }
    }

    /**
     * Präsentiert dem Benutzer eine nummerierte Auswahl an vordefinierten Optionen und gibt die getroffene Wahl zurück.
     *
     * @param text Der Anzeigetext für den Benutzer.
     * @param auswahl Ein Array mit den zur Verfügung stehenden Optionen.
     * @return Der vom Benutzer ausgewählte String aus dem Array.
     */
    public String waehleAusListe(String text, String @NotNull[] auswahl){
        System.out.println(text);
        int waehle = 1;
        for (String s : auswahl) {
            System.out.print(waehle + ": " + s + "  |  ");
            waehle++;
        }
        System.out.println();

        while(true){
            int wahl = intEingeben();
            if (wahl > 0 && wahl <= auswahl.length) {
                return auswahl[wahl - 1];
            }
            else {
                System.out.println("Die Eingabe liegt außerhalb des gekennzeichneten Bereichs. " + text);
            }
        }
    }

    /**
     * Stellt dem Benutzer eine geschlossene Ja- oder Nein-Frage (1/2) und validiert die Eingabe.
     *
     * @param text Die Fragestellung an den Benutzer.
     * @return true bei Auswahl von 'Ja' (1), false bei 'Nein' (2).
     */
    public boolean frageJaNein(String text) {
        System.out.println(text);
        System.out.println("1. Ja  |  2: Nein");
        while (true) {
            int wahl = intEingeben();
            if (wahl == 1) return true;
            if (wahl == 2) return false;
            System.out.println("Ungültige Eingabe. Bitte geben Sie eine 1 für 'Ja' und 2 für 'Nein' ein.");
        }
    }

    /**
     * Generiert dynamisch eine formatierte Konsolentabelle aus einer Liste von Objekten.
     * Führt die übergebene Service-Methode zur Datenbeschaffung aus. Meldet der Service ein
     * fachliches Problem (z.B. keine Ergebnisse) per GueltigkeitException, wird deren Meldung
     * als "Hinweis" ausgegeben. Alle anderen Fehler (z.B. Datenbankfehler) werden als
     * "Systemfehler" ausgegeben.
     *
     * @param text           Der Titel der Tabelle.
     * @param platzhalter    Der Format-String (z.B. "%-10s") für die Spaltenausrichtung.
     * @param spaltenKoepfe  Ein Array mit den Bezeichnungen der Tabellenköpfe.
     * @param datenBeschaffen Ein Callable (Service-Methode), das eine Liste von TabellenFormatierbar-Objekten liefert.
     * @return true, wenn die Tabelle ausgegeben wurde; false, wenn stattdessen eine Fehlermeldung ausgegeben wurde.
     */
    public boolean ladeUndDruckeTabelle (String text, String platzhalter, Object[] spaltenKoepfe,
                                      Callable<List<? extends TabellenFormatierbar>> datenBeschaffen) {
        System.out.println();
        System.out.println(text);
        System.out.println();

        String kopfzeile = String.format(platzhalter, spaltenKoepfe);
        String trennlinie = "-".repeat(kopfzeile.replace(System.lineSeparator(),"").length());

        try {
            List<? extends TabellenFormatierbar> elemente = datenBeschaffen.call();

            System.out.println(kopfzeile + trennlinie);
            for (TabellenFormatierbar element : elemente) {
                System.out.printf(platzhalter, element.getSpaltenWerte());
            }
            return true;
        } catch (GueltigkeitException fehler){
            System.out.println("Hinweis: " + fehler.getMessage());
            return false;
        } catch (Exception fehler) {
            System.out.println("Systemfehler: " + fehler.getMessage());
            return false;
        }

    }

    /**
     * Führt eine übergebene Speicher-Operation (Lambda) aus und fängt alle auftretenden Fehler sicher ab.
     * Gibt dem Benutzer direktes Feedback über Erfolg oder Art des Fehlers in der Konsole aus.
     *
     * @param speichern true, wenn der Nutzer die Eingaben speichern möchte, false bei Abbruch.
     * @param objekt Die auszuführende Service-Methode (z.B. registriereTaenzer) als Lambda-Ausdruck.
     */
    public void datenSpeichern (boolean speichern, EingabenSpeichern objekt) {
        if (speichern) {
            try{
                objekt.speichernObjekt();
                System.out.println("Die Eingaben wurden erfolgreich gespeichert.");
            } catch (GueltigkeitException fehler){
                System.out.println("Eingabefehler: " + fehler.getMessage()
                        + "\nDie Eingaben konnten nicht gespeichert werden.");
            } catch (RuntimeException fehler) {
                System.out.println("Systemfehler: " + fehler.getMessage()
                        + "\nDie Eingaben konnten nicht gespeichert werden.");
            }
        }
        else {
            System.out.println("Die Eingaben wurden nicht gespeichert.");
        }
    }

    /**
     * Fragt wiederholt nach einer ID, bis die Prüfung ohne Fehler durchläuft.
     * Der Nutzer kann mit 0 abbrechen.
     *
     * @param aufforderung Text, der dem Nutzer vor der Eingabe angezeigt wird
     * @param pruefung     Prüfung der eingegebenen ID; wirft bei ungültiger ID eine Exception,
     *                     die von {@code istEingabeGueltig} behandelt wird
     * @return die gültige ID oder ein leeres {@link OptionalInt}, wenn der Nutzer abgebrochen hat
     */
    public OptionalInt frageIdBisGueltig(String aufforderung, IntConsumer pruefung) {
        while (true) {
            System.out.println(aufforderung + " (0 = Abbrechen)");
            int id = intEingeben();
            if (id == 0) {
                return OptionalInt.empty();
            }
            if (istEingabeGueltig(() -> pruefung.accept(id))) {
                return OptionalInt.of(id);
            }
        }
    }

    /** Führt eine Prüfung aus und gibt bei einem Fehler eine Meldung aus. Liefert true, wenn die Eingabe gültig ist. */
    public boolean istEingabeGueltig(Runnable pruefung) {
        try {
            pruefung.run();
            return true;
        } catch (GueltigkeitException e) {
            System.out.println("Fehler: " + e.getMessage());
        } catch (DatenbankException e) {
            System.out.println("Systemfehler: " + e.getMessage());
        }
        return false;
    }
}