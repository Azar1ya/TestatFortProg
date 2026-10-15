package Bedienung;

import java.util.Scanner;
import java.util.InputMismatchException;

public class Helfer {
    Scanner sc = new Scanner(System.in);

    // Wurde hinzugefügt, damit aus einem Unterpunkt der User
    // nicht direkt in den ober liegenden Menüpunkt weitergeleitet wird
    public void pausiere(Scanner sc) {
        System.out.println("\n[Zum Fortfahren drücken Sie bitte 'Enter']");
        sc.nextLine();
    }

    // Wurde hinzugefügt, da öfters die int-Eingabe erwartet wird
    // für die Eingabe ganzer Zahlen
    public int intEingeben(Scanner sc) {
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
}
