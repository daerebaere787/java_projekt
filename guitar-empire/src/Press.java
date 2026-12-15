/** Kurze Zeitungskritik nach jedem Konzert. */
public final class Press {
    private static final String[] OUTLETS = {"Rock Kurier", "Amp & Ohr", "Tagblatt Live", "Saitenwechsel", "Backstage Post"};

    public record Review(String headline, String quote) {}

    public static Review review(String band, Venue v, int hits, int total, int peakHype) {
        String outlet = OUTLETS[Math.floorMod((band + v.name()).hashCode(), OUTLETS.length)];
        double ratio = total == 0 ? 0 : hits / (double) total;
        String h, q;
        if (ratio >= 1.0) {
            h = band + " verwandeln " + v.name() + " in ein Feuerwerk";
            q = "Kein einziger falscher Ton. Das Publikum wollte gar nicht mehr nach Hause.";
        } else if (ratio >= 0.8) {
            h = "Starker Abend: " + band + " begeistern in " + v.name();
            q = peakHype >= 75 ? "Als der Saal mitsang, war klar: Hier wächst etwas Grosses." : "Sauber gespielt, mit viel Druck. Da geht noch mehr.";
        } else if (ratio >= 0.6) {
            h = band + " überzeugen mit Herz, nicht mit Präzision";
            q = "Ein paar wacklige Griffe, aber der Funke sprang trotzdem über.";
        } else {
            h = "Holpriger Auftritt in " + v.name();
            q = "Die Band braucht dringend mehr Zeit am Griffbrett.";
        }
        return new Review(h, "„" + q + "“ – " + outlet);
    }
}
