import java.util.Random;

/** Zufällige Song- und Albumtitel, Sterne und Chartplätze für die Diskografie. */
public final class Songbook {
    private static final String[] ADJ = {"Neon", "Staubige", "Letzte", "Laute", "Goldene", "Verbotene", "Elektrische", "Stille", "Wilde", "Gläserne", "Rostige", "Endlose"};
    private static final String[] NOUN = {"Garage", "Strasse", "Nacht", "Saite", "Stadt", "Wölfe", "Echo", "Fabrik", "Sommer", "Verstärker", "Funken", "Highway"};
    private static final String[] TAIL = {"", "", " (Live)", " II", " (Demo)", " in E-Moll", " bei Nacht", " 3 Uhr"};
    private static final String[] ALBUM_HEAD = {"Hinter den Boxen", "Volle Lautstärke", "Letzter Soundcheck", "Ohne Netz", "Rost & Gold", "Kurzschluss", "Nachtschicht", "Feedback"};

    public static String songTitle(Random r) { return ADJ[r.nextInt(ADJ.length)] + " " + NOUN[r.nextInt(NOUN.length)] + TAIL[r.nextInt(TAIL.length)]; }
    public static String albumTitle(Random r) { return ALBUM_HEAD[r.nextInt(ALBUM_HEAD.length)]; }

    /** Rhythmuswertung 6..8 wird zu 3..5 Sternen. */
    public static int stars(int score) { return Math.max(1, Math.min(5, score - 3)); }
    public static String starText(int score) { int s = stars(score); return "★".repeat(s) + "☆".repeat(5 - s); }

    /** Je besser die Songs und je mehr Fans, desto weiter oben (1 = Spitze). */
    public static int chartPosition(double avgStars, int fans) {
        return Math.max(1, (int) Math.round(60 - avgStars * 8 - fans / 40.0));
    }

    static String clean(String s, int max) {
        String c = s.replaceAll("[~|\\r\\n]", " ").strip();
        return c.length() > max ? c.substring(0, max) : c;
    }
}
