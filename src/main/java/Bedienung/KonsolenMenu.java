package Bedienung;

import Fachlogik.Kleidungsservice;
import Modell.Kleidung;

import java.util.Scanner;

// TODO automatische Erstellung von DB und Verbindung zu dieser

public class KonsolenMenu {
    Scanner sc = new Scanner(System.in);

    private MenueHelfer menueHelfer;
    private Kleidungsservice kleidungsservice;
    public KonsolenMenu(MenueHelfer menueHelfer, Kleidungsservice kleidungsservice) {
        this.menueHelfer = menueHelfer;
        this.kleidungsservice = kleidungsservice;
    }

    public void manuellKleidungRegistrieren (){
        System.out.println("Hiermit können Sie neues Kleidungsstück registrieren.");

        System.out.println("Bitte fügen Sie eine Beschreibung dem Kleidungsstück hinzu:");
        String beschreibung = sc.nextLine();

        String[] groessen = {"", "XS", "S", "M", "L", "XL"};
        String groesse = menueHelfer.waehleAusListe("Bitte wählen Sie eine Größe aus:" +
                "\n1: XS  |  2: S  |  3: M  |  4: L  |  5: XL", groessen);

        String[] geschlechte = {"", "w", "m"};
        String geschlecht = menueHelfer.waehleAusListe("Bitte wählen Sie das Geschlecht aus:" +
                "\n1: Weiblich  |  2: Männlich", geschlechte);

        String[] kleidungsarten = {"", "Std", "Lat"};
        String kleidungsart = menueHelfer.waehleAusListe("Bitte wählen Sie die Kleidungsart aus:" +
                "\n1: Standard  |  2: Latina", kleidungsarten);

        boolean obGruppenkostuem = menueHelfer.frageJaNein("Ist das Kleidungsstück ein Gruppenkostüm?" +
                "\n1: Ja  |  2: Nein");

        System.out.println("Sie erfassen folgendes Kleidungsstück:" +
                "\nBeschreibung: " + beschreibung + ". Größe: " + groesse +
                ". Geschlecht: " + geschlecht + ". Kleidungsart: " + kleidungsart +
                ". Ein Gruppenkostüm: " + obGruppenkostuem);
        boolean speichern = menueHelfer.frageJaNein("Wollen Sie das Kleidungsstück wirklich speichern?" +
                "\n1. Ja  |  2: Nein");
        if (speichern) {
            Kleidung kleid = new Kleidung(beschreibung, groesse, geschlecht, kleidungsart, obGruppenkostuem);
            try{
                kleidungsservice.registriereKleidung(kleid);
                System.out.println("Das Kleidungsstück wurde erfolgreich gespeichert.");
            } catch (IllegalArgumentException fehler){
                System.out.println("Eingabefehler: " + fehler.getMessage());
            } catch (RuntimeException fehler) {
                fehler.printStackTrace();
                System.out.println("Systemfehler: " + fehler.getMessage());
            }
        }
        else {
            System.out.println("Das Kleidungsstück wurde nicht gespeichert.");
        }
    }
}