package Bedienung;

import java.util.Scanner;
import java.util.InputMismatchException;

public class MenueHelfer {
    // Man muss den Scanner in dem Fall nicht schließen
    // Java Virtual Machine (JVM) schließt dieses beim Beenden von Programm automatisch
    Scanner sc = new Scanner(System.in);

    // Wurde hinzugefügt, damit aus einem Unterpunkt der User
    // nicht direkt in den ober liegenden Menüpunkt weitergeleitet wird
    public void pausiere() {
        System.out.println("\n[Zum Fortfahren drücken Sie bitte 'Enter']");
        sc.nextLine();
    }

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
}