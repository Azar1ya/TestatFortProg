package Bedienung;

import Modell.TabellenFormatierbar;
import Exception.GueltigkeitException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.InputMismatchException;
import java.util.concurrent.Callable;
import java.util.List;

public class HelferMenu {
    // Man muss den Scanner in dem Fall nicht schließen
    // Java Virtual Machine (JVM) schließt dieses beim Beenden von Programm automatisch
    Scanner sc = new Scanner(System.in);

    // Wurde hinzugefügt, damit aus einem Unterpunkt der User
    // nicht direkt in den ober liegenden Menüpunkt weitergeleitet wird
    public void pausiere() {
        System.out.println("\n[Zum Fortfahren drücken Sie bitte 'Enter']");
        sc.nextLine();
    }

    /**
     *
     * @return
     */
    // Wurde hinzugefügt, da öfters die int-Eingabe erwartet wird
    // für die Eingabe ganzer Zahlen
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
     *
     * @param text
     * @return
     */
    public String textEingeben(String text) {
        System.out.println(text);
        String waehle;

        while (true) {
            waehle = sc.nextLine();
            if (waehle.trim().isBlank()) {
                System.out.println("Der Testfeld darf nicht leer sein.");
                System.out.println(text);
            }
            else  {
                return waehle;
            }
        }
    }

    /**
     *
     * @param text
     * @return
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
                    return LocalDate.parse(datum, DateTimeFormatter.ofPattern("dd.MM.yyyy"));
                }
                catch (DateTimeParseException e) {
                    System.out.println("Ungültige Eingabe. Bitte geben Sie das Datum im Format TT.MM.JJJJ ein:");
                }
            }
        }
    }

    /**
     *
     * @param text
     * @param auswahl
     * @return
     */
    // Für die vordefinierte Varchar Eingaben in SQL (z.B. Geschlecht varchar(1) not null)
    // Gilt nicht für die "Freitexteingaben" wie der Name einer Person,
    // weil da eine vordefinierte Liste an möglichen Varianten nicht möglich ist
    public String waehleAusListe(String text, String[] auswahl){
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
     *
     * @param text
     * @return
     */
    // Kann überall verwendet werden, wo die Frage mit nur Ja oder Nein beantwortet werden kann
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
     *
     * @param text
     * @param platzhalter
     * @param gibObject
     * @param datenBeschaffen
     */
    public void ladeUndDruckeTabelle (String text, String platzhalter, Object[] gibObject,
                                      Callable<List<? extends TabellenFormatierbar>> datenBeschaffen) {
        System.out.println();
        System.out.println(text);
        System.out.println();

        String kopfzeile = String.format(platzhalter, gibObject);
        String trennlinie = "-".repeat(kopfzeile.replace(System.lineSeparator(),"").length());
        String fusszeile = platzhalter;

        try {
            List<? extends TabellenFormatierbar> elemente = datenBeschaffen.call();

            System.out.println(kopfzeile + trennlinie);
            for (TabellenFormatierbar element : elemente) {
                System.out.printf(fusszeile, element.getSpaltenWerte());
            }
        } catch (GueltigkeitException fehler){
            System.out.println("Hinweis: " + fehler.getMessage());
        } catch (Exception fehler) {
            System.out.println("Systemfehler: " + fehler.getMessage());
        }

    }

    /**
     *
     * @param speichern
     * @param objekt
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
}