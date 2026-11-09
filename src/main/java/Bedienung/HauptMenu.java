package Bedienung;

// TODO automatische Erstellung von DB und Verbindung zu dieser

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

    public void startHaupt(){
        boolean laufen = true;

        while (laufen) {
            System.out.println("\n=== Hauptmenü ===");
            System.out.println("1. Buchungsverwaltung");
            System.out.println("2. Tänzerverwaltung"); // Готово
            System.out.println("3. Kleidungsverwaltung"); // Готово
            System.out.println("4. Veranstaltungsverwaltung"); // Готово
            System.out.println("0. Exit"); // Готово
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