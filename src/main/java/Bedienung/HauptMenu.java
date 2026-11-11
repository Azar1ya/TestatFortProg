package Bedienung;

// TODO automatische Erstellung von DB und Verbindung zu dieser

/**
 * Das zentrale Navigationsmenü der Anwendung.
 * Bündelt alle Untermenüs und leitet den Benutzer in die entsprechenden Verwaltungsbereiche weiter.
 */
@SuppressWarnings("ClassCanBeRecord")
public class HauptMenu {
    private final HelferMenu helferMenu;
    private final BuchungsMenu buchungsMenu;
    private final TaenzerMenu taenzerMenu;
    private final KleidungsMenu kleidungsMenu;
    private final VeranstaltungsMenu veranstaltungsMenu;

    public HauptMenu(HelferMenu helferMenu, BuchungsMenu buchungsMenu, TaenzerMenu taenzerMenu,
                     KleidungsMenu kleidungsMenu, VeranstaltungsMenu veranstaltungsMenu) {
        this.helferMenu = helferMenu;
        this.buchungsMenu = buchungsMenu;
        this.taenzerMenu = taenzerMenu;
        this.kleidungsMenu = kleidungsMenu;
        this.veranstaltungsMenu = veranstaltungsMenu;
    }

    /**
     * Startet die Endlosschleife des Hauptmenüs und verarbeitet die zentrale Navigation der Anwendung.
     */
    public void startHaupt(){
        System.out.println("""
                
                Hinweis: Aus Gründen der Lesbarkeit wird in diesem Programm auf eine Gendersprache verzichtet.
                Sämtliche Personenbezeichnungen gelten gleichermaßen für beide Geschlechter.""");
        helferMenu.pausiere();

        boolean laufen = true;

        while (laufen) {
            System.out.println("\n=== Hauptmenü ===");
            System.out.println("1. Buchungsverwaltung");
            System.out.println("2. Tänzerverwaltung");
            System.out.println("3. Kleidungsverwaltung");
            System.out.println("4. Veranstaltungsverwaltung");
            System.out.println("0. Exit");
            System.out.println("Ihre Wahl:");

            switch (helferMenu.intEingeben()) {
                case 1:
                    buchungsMenu.startBuchung();
                    break;
                case 2:
                    taenzerMenu.startTaenzer();
                    break;
                case 3:
                    kleidungsMenu.startKleidung();
                    break;
                case 4:
                    veranstaltungsMenu.startVeranstaltungen();
                    break;
                case 0:
                    System.out.println("Auf Wiedersehen!");
                    laufen = false;
                    break;
                default:
                    System.out.println("Ungültige Eingabe. Versuchen Sie es noch mal.");
            }
        }
    }
}