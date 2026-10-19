package Bedienung;

import Modell.Kleidung;

import java.util.Scanner;

public class KonsolenMenu {
    private Helfer helfer;
    public KonsolenMenu(Helfer helfer) {
        this.helfer = helfer;
    }

    public void manuellKleidungRegistrieren (){
        Scanner sc = new Scanner(System.in);
        System.out.println("Hiermit können Sie neues Kleidungsstück registrieren.");

        System.out.println("Bitte fügen Sie eine Beschreibung dem Kleidungsstück hinzu:");
        String beschreibung = sc.nextLine();

        System.out.println("Bitte wählen Sie eine Größe aus:" +
                "\n1: XS  |  2: S  |  3: M  |  4: L  |  5: XL");
        String[] groessen = {"", "XS", "S", "M", "L", "XL"};
        String groesse = "";

        while(true){
            int wahl = helfer.intEingeben(sc);
            if (wahl >= 1 && wahl <= 5) {
                groesse = groessen[wahl];
                break;
            }
            else {
                System.out.println("Bitte wählen Sie eine der dargestellten Größen:" +
                        "\n1: XS  |  2: S  |  3: M  |  4: L  |  5: XL");
            }
        }

        System.out.println("Bitte wählen Sie das Geschlecht aus:" +
                "\n1: Weiblich  |  2: Männlich");
        String[] geschlechte = {"", "w", "m"};
        String geschlecht = "";

        while(true){
            int wahl = helfer.intEingeben(sc);
            if (wahl >= 1 && wahl <= 2) {
                geschlecht = geschlechte[wahl];
                break;
            }
            else {
                System.out.println("Bitte wählen Sie das Geschlecht aus:" +
                        "\n1: Weiblich  |  2: Männlich");
            }
        }
    }
}
