import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Comparator;
import java.util.InputMismatchException;

// #################################################################################
// # TEIL 1: PRODUKT-KLASSEN (DIE HIERARCHIE)
// #################################################################################

/**
 * Abstrakte Basisklasse für alle Produkte.
 * Definiert die gemeinsamen Eigenschaften (Name, Preise)
 * und erzwingt die Implementierung von 'getWeitereEigenschaft'.
 */
abstract class Produkt {
    String name;
    double einkaufspreis;
    double verkaufspreis;

    public Produkt(String name, double einkaufspreis, double verkaufspreis) {
        this.name = name;
        this.einkaufspreis = einkaufspreis;
        this.verkaufspreis = verkaufspreis;
    }

    // Abstrakte Methoden MÜSSEN von Unterklassen implementiert (überschrieben) werden.
    /**
     * Gibt die "Weitere Eigenschaft" als lesbaren String zurück.
     */
    public abstract String getWeitereEigenschaft();

    /**
     * Gibt den reinen Wert der Eigenschaft zum Vergleichen zurück.
     */
    public abstract Comparable getEigenschaftWert();

    @Override
    public String toString() {
        // Hilfreich für die Anzeige in Menüs
        return String.format("%s (%.2f€)", this.name, this.verkaufspreis);
    }
}

/**
 * Konkrete Klasse für Lebensmittel.
 * Fügt das Mindesthaltbarkeitsdatum (MHD) hinzu.
 */
class Lebensmittel extends Produkt {
    LocalDate mindesthaltbarkeitsdatum;

    public Lebensmittel(String name, double einkaufspreis, double verkaufspreis, LocalDate mhd) {
        super(name, einkaufspreis, verkaufspreis);
        this.mindesthaltbarkeitsdatum = mhd;
    }

    @Override
    public String getWeitereEigenschaft() {
        return "MHD: " + mindesthaltbarkeitsdatum.toString();
    }

    @Override
    public Comparable getEigenschaftWert() {
        return mindesthaltbarkeitsdatum;
    }
}

/**
 * Konkrete Klasse für Haushaltsartikel.
 * Fügt den Recycling-Anteil hinzu.
 */
class Haushaltsartikel extends Produkt {
    int recyclingAnteil; // in Prozent

    public Haushaltsartikel(String name, double einkaufspreis, double verkaufspreis, int recyclingAnteil) {
        super(name, einkaufspreis, verkaufspreis);
        this.recyclingAnteil = recyclingAnteil;
    }

    @Override
    public String getWeitereEigenschaft() {
        return "Recycling-Anteil: " + recyclingAnteil + "%";
    }

    @Override
    public Comparable getEigenschaftWert() {
        return recyclingAnteil;
    }
}

/**
 * Konkrete Klasse für Sonstige Artikel.
 * Fügt die FSK-Kategorie hinzu.
 */
class Sonstige extends Produkt {
    int fskKategorie;

    public Sonstige(String name, double einkaufspreis, double verkaufspreis, int fsk) {
        super(name, einkaufspreis, verkaufspreis);
        this.fskKategorie = fsk;
    }

    @Override
    public String getWeitereEigenschaft() {
        return "FSK: " + fskKategorie;
    }

    @Override
    public Comparable getEigenschaftWert() {
        return fskKategorie;
    }
}


// #################################################################################
// # TEIL 2: WARENKORB-KLASSEN (DIE HIERARCHIE)
// #################################################################################

/**
 * Standard-Warenkorb.
 * Dient als Basisklasse für alle speziellen Körbe.
 */
class Warenkorb {
    // protected: Sichtbar für diese Klasse UND alle Unterklassen
    protected List<Produkt> inhalt = new ArrayList<>();
    protected String korbTyp = "Standard";

    /**
     * Fügt ein Produkt zum Korb hinzu.
     * Diese Methode ist 'virtual' (in Java Standard) und kann überschrieben werden.
     * @return true, wenn das Hinzufügen erfolgreich war, sonst false.
     */
    public boolean wareHinzufuegen(Produkt p) {
        inhalt.add(p);
        System.out.println("-> " + p.name + " zum Korb hinzugefügt.");
        return true;
    }

    /**
     * Entfernt ein Produkt aus dem Korb (falls vorhanden).
     */
    public boolean wareEntfernen(Produkt p) {
        boolean entfernt = inhalt.remove(p);
        if (entfernt) {
            System.out.println("-> " + p.name + " aus Korb entfernt.");
        } else {
            System.out.println("-> " + p.name + " war nicht im Korb.");
        }
        return entfernt;
    }

    /**
     * Berechnet den Gesamtwert des Korbs.
     * Basis-Implementierung nutzt den Verkaufspreis.
     */
    public double getGesamtwert() {
        double summe = 0;
        for (Produkt p : inhalt) {
            summe += p.verkaufspreis;
        }
        return summe;
    }

    /**
     * Zeigt den Inhalt des Korbs an.
     */
    public void inhaltAnzeigen() {
        if (inhalt.isEmpty()) {
            System.out.println("Der Korb ist leer.");
            return;
        }
        System.out.println("--- Inhalt des Korbs ---");
        for (int i = 0; i < inhalt.size(); i++) {
            System.out.printf("%d: %s (%.2f€)\n", i + 1, inhalt.get(i).name, inhalt.get(i).verkaufspreis);
        }
        System.out.println("------------------------");
    }

    /**
     * Zeigt die "Weiteren Eigenschaften" aller Produkte im Korb.
     */
    public void weitereEigenschaftenAnzeigen() {
        if (inhalt.isEmpty()) {
            System.out.println("Der Korb ist leer.");
            return;
        }
        System.out.println("--- Weitere Eigenschaften im Korb ---");
        for (Produkt p : inhalt) {
            System.out.printf("%s: %s\n", p.name, p.getWeitereEigenschaft());
        }
        System.out.println("-------------------------------------");
    }

    /**
     * Findet das Produkt mit der höchsten/niedrigsten Eigenschaft eines bestimmten Typs.
     * @param produktTyp Der Klassentyp (z.B. Lebensmittel.class)
     * @param hoechste true für den höchsten Wert, false für den niedrigsten
     * @return Das gefundene Produkt oder null
     */
    public Produkt getProduktMitEigenschaft(Class<?> produktTyp, boolean hoechste) {
        // Filtere die Liste nach dem Typ
        List<Produkt> gefiltert = new ArrayList<>();
        for (Produkt p : inhalt) {
            if (produktTyp.isInstance(p)) {
                gefiltert.add(p);
            }
        }

        if (gefiltert.isEmpty()) {
            return null; // Nichts gefunden
        }

        // Finde Min/Max
        Comparator<Produkt> comparator = Comparator.comparing(Produkt::getEigenschaftWert);
        if (hoechste) {
            return gefiltert.stream().max(comparator).get();
        } else {
            return gefiltert.stream().min(comparator).get();
        }
    }

    public boolean istLeer() {
        return inhalt.isEmpty();
    }

    public List<Produkt> getInhalt() {
        return inhalt;
    }

    @Override
    public String toString() {
        // Für die Korb-Auswahl
        return String.format("%s (%.2f€)", korbTyp, getGesamtwert());
    }
}

/**
 * Öko-Korb: Lehnt Wurst und Plastikbesteck ab.
 */
class OekoWarenkorb extends Warenkorb {
    public OekoWarenkorb() {
        super();
        this.korbTyp = "Öko-Korb";
    }

    @Override
    public boolean wareHinzufuegen(Produkt p) {
        if (p.name.equals("Wurst") || p.name.equals("Plastikbesteck")) {
            System.out.println("-> ÖKO-KORB: " + p.name + " wird aus Umweltgründen abgelehnt.");
            return false;
        }
        // Ruft die 'wareHinzufuegen' Methode der Basisklasse (Warenkorb) auf
        return super.wareHinzufuegen(p);
    }
}

/**
 * U18-Korb: Lehnt Wein und Actionfilme (FSK 18) ab.
 */
class U18Warenkorb extends Warenkorb {
    public U18Warenkorb() {
        super();
        this.korbTyp = "U18-Korb";
    }

    @Override
    public boolean wareHinzufuegen(Produkt p) {
        // Wir prüfen den Namen UND die FSK-Eigenschaft
        boolean altersbeschraenkt = false;
        if (p.name.equals("Flasche Wein")) {
            altersbeschraenkt = true;
        } else if (p instanceof Sonstige) {
            // Prüfe FSK, wenn es ein "Sonstige"-Produkt ist
            Sonstige film = (Sonstige) p;
            if (film.fskKategorie >= 18) { // z.B. FSK 18
                altersbeschraenkt = true;
            }
        }

        if (altersbeschraenkt) {
            System.out.println("-> U18-KORB: " + p.name + " wird wegen Altersbeschränkung abgelehnt.");
            return false;
        }
        return super.wareHinzufuegen(p);
    }
}

/**
 * Mitarbeiter-Korb: Berechnet Gesamtwert basierend auf Einkaufspreis.
 */
class MitarbeiterWarenkorb extends Warenkorb {
    public MitarbeiterWarenkorb() {
        super();
        this.korbTyp = "Mitarbeiter-Korb";
    }

    @Override
    public double getGesamtwert() {
        double summe = 0;
        for (Produkt p : inhalt) {
            summe += p.einkaufspreis; // Der einzige Unterschied!
        }
        return summe;
    }
}

/**
 * Spar-Korb: Limit von 50 Euro.
 */
class SparWarenkorb extends Warenkorb {
    private static final double LIMIT = 50.0;

    public SparWarenkorb() {
        super();
        this.korbTyp = "Spar-Korb";
    }

    @Override
    public boolean wareHinzufuegen(Produkt p) {
        // WICHTIG: Prüft, ob der Korb ein Mitarbeiterkorb sein KÖNNTE.
        // In dieser Implementierung sind die Typen exklusiv,
        // also prüft ein Spar-Korb den normalen Verkaufspreis.
        double aktuellerWert = getGesamtwert();
        double neuerWert = p.verkaufspreis;

        if (aktuellerWert + neuerWert > LIMIT) {
            System.out.printf("-> SPAR-KORB: Hinzufügen von %s (%.2f€) würde das Limit von %.2f€ überschreiten.\n",
                    p.name, p.verkaufspreis, LIMIT);
            return false;
        }
        return super.wareHinzufuegen(p);
    }
}


// #################################################################################
// # TEIL 3: DIE HAUPTANWENDUNG
// #################################################################################

/**
 * Hauptklasse, die das Programm steuert und die Benutzeroberfläche (Konsole) verwaltet.
 */
public class SupermarktSoftware {

    // --- Instanzvariablen ---
    private List<Produkt> produktKatalog = new ArrayList<>();
    private List<Warenkorb> warenkoerbe = new ArrayList<>();
    private Warenkorb aktuellerWarenkorb = null;
    private double tagesEinnahmen = 0.0;
    private Scanner scanner; // Für Benutzereingaben

    // --- Konstruktor ---
    /**
     * Initialisiert die Software: Erstellt den Produktkatalog und den Scanner.
     */
    public SupermarktSoftware() {
        scanner = new Scanner(System.in);
        erstelleProduktKatalog();
    }

    /**
     * Füllt den Katalog mit den 12 Produkten aus der Aufgabenstellung.
     */
    private void erstelleProduktKatalog() {
        LocalDate heute = LocalDate.now();

        // Lebensmittel
        produktKatalog.add(new Lebensmittel("Mineralwasser", 0.40, 0.89, heute.plus(365, ChronoUnit.DAYS)));
        produktKatalog.add(new Lebensmittel("Toastbrot", 0.50, 1.99, heute.plus(7, ChronoUnit.DAYS)));
        produktKatalog.add(new Lebensmittel("Butter", 0.39, 1.49, heute.plus(30, ChronoUnit.DAYS)));
        produktKatalog.add(new Lebensmittel("Wurst", 0.69, 1.99, heute.plus(14, ChronoUnit.DAYS)));
        produktKatalog.add(new Lebensmittel("Käse", 0.49, 1.29, heute.plus(21, ChronoUnit.DAYS)));
        produktKatalog.add(new Lebensmittel("Flasche Wein", 2.30, 6.99, heute.plus(730, ChronoUnit.DAYS)));

        // Haushaltsartikel
        produktKatalog.add(new Haushaltsartikel("Klobürste", 0.99, 4.99, 20));
        produktKatalog.add(new Haushaltsartikel("Plastikbesteck", 0.05, 0.69, 0));
        produktKatalog.add(new Haushaltsartikel("Putzlappen", 0.15, 1.19, 50));
        produktKatalog.add(new Haushaltsartikel("Zahncreme", 0.50, 1.99, 10));

        // Sonstige
        produktKatalog.add(new Sonstige("DVD Actionfilm", 0.99, 8.99, 18));
        produktKatalog.add(new Sonstige("DVD Familienfilm", 0.89, 7.99, 12));
    }

    // --- Haupt-Schleife ---
    /**
     * Startet die Hauptschleife des Programms (das Hauptmenü).
     */
    public void run() {
        boolean laeuft = true;
        while (laeuft) {
            hauptmenueAnzeigen();
            int wahl = liesZahl();

            switch (wahl) {
                case 1:
                    warenkorbMenue(); // Aktuellen Korb verwalten
                    break;
                case 2:
                    neuenWarenkorbAnlegen();
                    break;
                case 3:
                    warenkorbWechseln();
                    break;
                case 4:
                    warenkorbBezahlen();
                    break;
                case 5:
                    geschenkkorbErstellen();
                    break;
                case 6:
                    laeuft = false;
                    System.out.println("Programm wird beendet. Auf Wiedersehen!");
                    break;
                default:
                    System.out.println("Ungültige Eingabe. Bitte 1-6 wählen.");
            }
        }
        scanner.close();
    }

    // --- Menü-Methoden ---

    /**
     * Zeigt das Hauptmenü an.
     */
    private void hauptmenueAnzeigen() {
        System.out.println("\n========================================");
        System.out.println("WILLKOMMEN BEI DER SUPERMARKT-SOFTWARE");
        System.out.println("========================================");
        System.out.printf("Aktuelle Tageseinnahmen: %.2f€\n", tagesEinnahmen);
        System.out.printf("Aktive Warenkörbe: %d\n", warenkoerbe.size());

        if (aktuellerWarenkorb == null) {
            System.out.println("Aktueller Warenkorb: Keiner ausgewählt");
        } else {
            // Zeigt den Index (1-basiert) und Typ des Korbs
            int index = warenkoerbe.indexOf(aktuellerWarenkorb) + 1;
            System.out.printf("Aktueller Warenkorb: Nr. %d (%s) - Wert: %.2f€\n",
                    index, aktuellerWarenkorb.korbTyp, aktuellerWarenkorb.getGesamtwert());
        }

        System.out.println("\n--- HAUPTMENÜ ---");
        System.out.println("1. Aktuellen Warenkorb verwalten");
        System.out.println("2. Neuen Warenkorb anlegen");
        System.out.println("3. Warenkorb wechseln");
        System.out.println("4. Aktuellen Warenkorb bezahlen");
        System.out.println("5. Geschenkkorb erstellen");
        System.out.println("6. Beenden");
        System.out.print("Ihre Wahl: ");
    }

    /**
     * Zeigt das Menü zur Verwaltung des aktuell ausgewählten Warenkorbs.
     */
    private void warenkorbMenue() {
        if (aktuellerWarenkorb == null) {
            System.out.println("-> Fehler: Es ist kein Warenkorb ausgewählt. Bitte erst Korb anlegen (2) oder wechseln (3).");
            return;
        }

        boolean zurueck = false;
        while (!zurueck) {
            int index = warenkoerbe.indexOf(aktuellerWarenkorb) + 1;
            System.out.println("\n--- VERWALTE KORB NR. " + index + " (" + aktuellerWarenkorb.korbTyp + ") ---");
            aktuellerWarenkorb.inhaltAnzeigen(); // Zeigt aktuellen Inhalt
            System.out.printf("Aktueller Gesamtwert: %.2f€\n", aktuellerWarenkorb.getGesamtwert());
            System.out.println("--------------------------------");
            System.out.println("1. Ware zum Korb hinzufügen");
            System.out.println("2. Ware aus Korb entfernen");
            System.out.println("3. 'Weitere Eigenschaften' anzeigen");
            System.out.println("4. Produkt mit min/max Eigenschaft finden");
            System.out.println("5. Zurück zum Hauptmenü");
            System.out.print("Ihre Wahl: ");

            int wahl = liesZahl();
            switch (wahl) {
                case 1:
                    wareZumKorbHinzufuegen();
                    break;
                case 2:
                    wareAusKorbEntfernen();
                    break;
                case 3:
                    aktuellerWarenkorb.weitereEigenschaftenAnzeigen();
                    break;
                case 4:
                    produktMitEigenschaftFinden();
                    break;
                case 5:
                    zurueck = true;
                    break;
                default:
                    System.out.println("Ungültige Eingabe. Bitte 1-5 wählen.");
            }
        }
    }


    // --- Logik-Methoden (aufgerufen von Menüs) ---

    /**
     * Fragt den Benutzer nach dem Korb-Typ und erstellt ein neues Objekt.
     */
    private void neuenWarenkorbAnlegen() {
        System.out.println("\n--- Neuen Warenkorb anlegen ---");
        System.out.println("Welchen Korb-Typ möchten Sie?");
        System.out.println("1. Standard-Korb");
        System.out.println("2. Öko-Korb (lehnt Wurst/Plastik ab)");
        System.out.println("3. U18-Korb (lehnt Wein/FSK18-Filme ab)");
        System.out.println("4. Mitarbeiter-Korb (nutzt Einkaufspreise)");
        System.out.println("5. Spar-Korb (Limit 50€)");
        System.out.print("Ihre Wahl: ");

        int wahl = liesZahl();
        Warenkorb neuerKorb;

        switch (wahl) {
            case 2:
                neuerKorb = new OekoWarenkorb();
                break;
            case 3:
                neuerKorb = new U18Warenkorb();
                break;
            case 4:
                neuerKorb = new MitarbeiterWarenkorb();
                break;
            case 5:
                neuerKorb = new SparWarenkorb();
                break;
            case 1:
            default: // Fällt zurück auf Standard
                neuerKorb = new Warenkorb();
                break;
        }

        warenkoerbe.add(neuerKorb);
        aktuellerWarenkorb = neuerKorb; // Der neue Korb ist direkt aktiv
        System.out.println("-> " + neuerKorb.korbTyp + " wurde erstellt und ist jetzt aktiv.");
    }

    /**
     * Zeigt alle aktiven Körbe und lässt den Benutzer einen auswählen.
     */
    private void warenkorbWechseln() {
        if (warenkoerbe.isEmpty()) {
            System.out.println("-> Es sind keine Warenkörbe vorhanden.");
            return;
        }

        System.out.println("\n--- Warenkorb wechseln ---");
        System.out.println("Bitte wählen Sie den Ziel-Korb:");
        for (int i = 0; i < warenkoerbe.size(); i++) {
            System.out.printf("%d: %s\n", i + 1, warenkoerbe.get(i).toString());
        }
        System.out.print("Ihre Wahl (Nummer): ");

        int wahl = liesZahl();
        if (wahl >= 1 && wahl <= warenkoerbe.size()) {
            aktuellerWarenkorb = warenkoerbe.get(wahl - 1); // Index ist 0-basiert
            System.out.println("-> Korb Nr. " + wahl + " ist jetzt aktiv.");
        } else {
            System.out.println("-> Ungültige Korb-Nummer.");
        }
    }

    /**
     * Markiert den aktuellen Korb als "bezahlt", addiert den Wert zu den
     * Tageseinnahmen und entfernt den Korb.
     */
    private void warenkorbBezahlen() {
        if (aktuellerWarenkorb == null) {
            System.out.println("-> Fehler: Es ist kein Warenkorb zum Bezahlen ausgewählt.");
            return;
        }
        if (aktuellerWarenkorb.istLeer()) {
            System.out.println("-> Der Korb ist leer und kann nicht bezahlt werden.");
            return;
        }

        double wert = aktuellerWarenkorb.getGesamtwert();
        tagesEinnahmen += wert;

        System.out.printf("\n-> Korb (Wert: %.2f€) wurde bezahlt.\n", wert);
        System.out.printf("Tageseinnahmen steigen auf %.2f€.\n", tagesEinnahmen);

        // Korb aus der Liste entfernen
        warenkoerbe.remove(aktuellerWarenkorb);

        // Nächsten Korb auswählen oder auf null setzen
        if (warenkoerbe.isEmpty()) {
            aktuellerWarenkorb = null;
        } else {
            aktuellerWarenkorb = warenkoerbe.get(0); // Wähle den ersten Korb als neuen aktiven Korb
        }
    }

    /**
     * Erstellt einen Geschenkkorb mit einem Zielwert.
     * Füllt ihn "greedy" (einfach) mit Produkten, bis der Wert erreicht ist.
     */
    private void geschenkkorbErstellen() {
        System.out.println("\n--- Geschenkkorb erstellen ---");
        System.out.println("Wählen Sie einen Wert:");
        System.out.println("1. 10€");
        System.out.println("2. 20€");
        System.out.println("3. 50€");
        System.out.print("Ihre Wahl: ");

        double zielWert;
        int wahl = liesZahl();
        switch(wahl) {
            case 1: zielWert = 10.0; break;
            case 2: zielWert = 20.0; break;
            case 3: zielWert = 50.0; break;
            default:
                System.out.println("-> Ungültige Wahl. Abgebrochen.");
                return;
        }

        Warenkorb geschenkkorb = new Warenkorb(); // Ein Standard-Korb
        geschenkkorb.korbTyp = "Geschenkkorb";

        // Einfache "Greedy"-Füllmethode:
        // Gehe den Katalog durch und füge hinzu, was passt.
        double aktuellerWert = 0;
        for (Produkt p : produktKatalog) {
            if (aktuellerWert + p.verkaufspreis <= zielWert) {
                geschenkkorb.wareHinzufuegen(p);
                aktuellerWert += p.verkaufspreis;
            }
        }

        warenkoerbe.add(geschenkkorb);
        aktuellerWarenkorb = geschenkkorb; // Direkt aktivieren
        System.out.printf("-> Geschenkkorb (Ziel: %.2f€, Tatsächlicher Wert: %.2f€) wurde erstellt und ist aktiv.\n",
                zielWert, geschenkkorb.getGesamtwert());
        geschenkkorb.inhaltAnzeigen();
    }


    // --- Hilfsmethoden für das Korb-Menü ---

    /**
     * Zeigt den Produktkatalog und lässt den Benutzer einen Artikel auswählen,
     * der dann versucht wird, dem Korb hinzuzufügen.
     */
    private void wareZumKorbHinzufuegen() {
        System.out.println("\n--- Produktkatalog ---");
        for (int i = 0; i < produktKatalog.size(); i++) {
            System.out.printf("%d: %s\n", i + 1, produktKatalog.get(i).toString());
        }
        System.out.print("Welches Produkt hinzufügen (Nummer): ");

        int wahl = liesZahl();
        if (wahl >= 1 && wahl <= produktKatalog.size()) {
            Produkt gewaehltesProdukt = produktKatalog.get(wahl - 1);
            // Die wareHinzufuegen-Methode des KORBS wird aufgerufen.
            // Der Korb (z.B. OekoWarenkorb) entscheidet, ob das Produkt OK ist.
            aktuellerWarenkorb.wareHinzufuegen(gewaehltesProdukt);
        } else {
            System.out.println("-> Ungültige Produkt-Nummer.");
        }
    }

    /**
     * Zeigt den Korbinhalt und lässt den Benutzer einen Artikel entfernen.
     */
    private void wareAusKorbEntfernen() {
        if (aktuellerWarenkorb.istLeer()) {
            System.out.println("-> Der Korb ist bereits leer.");
            return;
        }

        System.out.println("\n--- Produkt aus Korb entfernen ---");
        aktuellerWarenkorb.inhaltAnzeigen(); // Zeigt den Inhalt mit Nummern
        System.out.print("Welches Produkt entfernen (Nummer): ");

        int wahl = liesZahl();
        List<Produkt> inhalt = aktuellerWarenkorb.getInhalt();

        if (wahl >= 1 && wahl <= inhalt.size()) {
            Produkt zuEntfernen = inhalt.get(wahl - 1); // Produkt an der Position holen
            aktuellerWarenkorb.wareEntfernen(zuEntfernen);
        } else {
            System.out.println("-> Ungültige Produkt-Nummer.");
        }
    }

    /**
     * Fragt den Benutzer, nach welcher Eigenschaft (MHD, Recycling, FSK)
     * und ob Min/Max gesucht werden soll.
     */
    private void produktMitEigenschaftFinden() {
        System.out.println("\n--- Produkt mit min/max Eigenschaft finden ---");
        System.out.println("Welche Eigenschaft suchen?");
        System.out.println("1. Mindesthaltbarkeitsdatum (MHD)");
        System.out.println("2. Recycling-Anteil");
        System.out.println("3. FSK-Kategorie");
        System.out.print("Ihre Wahl: ");
        int eigenschaftWahl = liesZahl();

        System.out.println("Soll der höchste (1) oder niedrigste (2) Wert gesucht werden?");
        System.out.print("Ihre Wahl: ");
        int minMaxWahl = liesZahl();
        boolean hoechste = (minMaxWahl == 1);

        Class<?> typSuchen;
        String beschreibung;

        switch (eigenschaftWahl) {
            case 1:
                typSuchen = Lebensmittel.class;
                beschreibung = hoechste ? "längstem MHD" : "kürzestem MHD";
                break;
            case 2:
                typSuchen = Haushaltsartikel.class;
                beschreibung = hoechste ? "höchstem Recycling-Anteil" : "niedrigstem Recycling-Anteil";
                break;
            case 3:
                typSuchen = Sonstige.class;
                beschreibung = hoechste ? "höchster FSK" : "niedrigster FSK";
                break;
            default:
                System.out.println("-> Ungültige Wahl.");
                return;
        }

        Produkt gefunden = aktuellerWarenkorb.getProduktMitEigenschaft(typSuchen, hoechste);

        if (gefunden == null) {
            System.out.println("-> Kein Produkt dieses Typs im Korb gefunden.");
        } else {
            System.out.printf("-> Produkt mit %s:\n   %s (%s)\n",
                    beschreibung, gefunden.name, gefunden.getWeitereEigenschaft());
        }
    }


    // --- Allgemeine Hilfsmethode ---

    /**
     * Liest eine Zahl (Integer) sicher von der Konsole ein.
     * Verhindert Abstürze bei Fehleingaben (z.B. Text).
     */
    private int liesZahl() {
        while (true) {
            try {
                int zahl = scanner.nextInt();
                scanner.nextLine(); // Wichtig: Den Zeilenumbruch (Enter) "konsumieren"
                return zahl;
            } catch (InputMismatchException e) {
                System.out.println("-> Fehler: Bitte geben Sie eine gültige ZAHL ein.");
                scanner.nextLine(); // Falsche Eingabe verwerfen
                System.out.print("Ihre Wahl: ");
            }
        }
    }


    // --- Startpunkt des Programms ---
    public static void main(String[] args) {
        // 1. Erstelle ein Objekt der Hauptklasse
        SupermarktSoftware app = new SupermarktSoftware();
        // 2. Rufe die 'run'-Methode auf, um die Schleife zu starten
        app.run();
    }
}
