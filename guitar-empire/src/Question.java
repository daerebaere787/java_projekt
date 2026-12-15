import java.util.Random;

/** Eine Konzertfrage. Reine Logik ohne Swing, damit sie sich testen lässt. */
public final class Question {
    public enum Kind { FIND, STRING, IDENTIFY, INTERVAL }

    static final String[] INTERVAL_NAMES = {"kleine Terz", "grosse Terz", "Quarte", "Quinte", "grosse Sexte", "kleine Septime"};
    static final int[] INTERVAL_STEPS = {3, 4, 5, 7, 9, 10};
    private static final String[] STRING_NAMES = {"hohen e", "B", "G", "D", "A", "tiefen E"};

    public final Kind kind;
    public final int string, fret;      // Markierung bzw. Zielsaite
    public final String expected;       // erwartete Tonklasse
    public final String prompt;

    private Question(Kind kind, int string, int fret, String expected, String prompt) {
        this.kind = kind; this.string = string; this.fret = fret; this.expected = expected; this.prompt = prompt;
    }

    /** IDENTIFY und INTERVAL werden über die zwölf Notenknöpfe beantwortet. */
    public boolean needsButtons() { return kind == Kind.IDENTIFY || kind == Kind.INTERVAL; }
    /** Bei diesen Typen wird die Ausgangsnote auf dem Griffbrett markiert. */
    public boolean marksBoard() { return needsButtons(); }

    public boolean accepts(String note, int s) {
        if (!note.equals(expected)) return false;
        return kind != Kind.STRING || s == string;
    }

    public String solution(int maxFret) {
        if (kind == Kind.STRING) {
            for (int f = 0; f <= maxFret; f++)
                if (Fretboard.note(string, f).equals(expected)) return expected + " auf der " + STRING_NAMES[string] + "-Saite: Bund " + f;
        }
        return "die richtige Note ist " + expected;
    }

    /** Welche Fragetypen ein Konzert verwendet, steigt mit der Bühne. */
    static Kind[] rotation(int venue) {
        if (venue <= 0) return new Kind[]{Kind.FIND, Kind.FIND, Kind.IDENTIFY};
        if (venue <= 2) return new Kind[]{Kind.FIND, Kind.STRING, Kind.IDENTIFY};
        if (venue <= 5) return new Kind[]{Kind.FIND, Kind.STRING, Kind.INTERVAL, Kind.IDENTIFY};
        return new Kind[]{Kind.STRING, Kind.INTERVAL, Kind.FIND, Kind.INTERVAL, Kind.IDENTIFY};
    }

    public static Question make(Random r, Kind kind, int venue, int maxFret) {
        return make(r, kind, venue, maxFret, Curriculum.strings(venue), venue == 0 && kind != Kind.INTERVAL);
    }

    static Question make(Random r, Kind kind, int venue, int maxFret, int count, boolean naturalOnly) {
        int s = 6-count+r.nextInt(count), f = r.nextInt(maxFret + 1);
        while(naturalOnly && !Curriculum.natural(s,f)) { s=6-count+r.nextInt(count); f=r.nextInt(maxFret+1); }
        String note = Fretboard.note(s, f);
        switch (kind) {
            case STRING:
                return new Question(kind, s, f, note, "Finde " + note + " auf der " + STRING_NAMES[s] + "-Saite");
            case IDENTIFY:
                return new Question(kind, s, f, note, "Welche Note ist markiert?");
            case INTERVAL: {
                int pool = venue >= 6 ? INTERVAL_STEPS.length : 4;   // später auch Sexte und Septime
                int i = r.nextInt(pool);
                String target = Fretboard.NOTES[(java.util.Arrays.asList(Fretboard.NOTES).indexOf(note) + INTERVAL_STEPS[i]) % 12];
                return new Question(kind, s, f, target, "Welche Note liegt eine " + INTERVAL_NAMES[i] + " über " + note + "?");
            }
            default:
                return new Question(kind, s, f, note, "Finde die Note " + note);
        }
    }

    static Question at(Kind kind,int s,int f){String note=Fretboard.note(s,f);return switch(kind){
        case IDENTIFY -> new Question(kind,s,f,note,"Welche Note ist markiert?");
        case STRING -> new Question(kind,s,f,note,"Finde "+note+" auf der "+STRING_NAMES[s]+"-Saite");
        default -> new Question(Kind.FIND,s,f,note,"Finde die Note "+note);
    };}
    public static Question forRound(Random r, int venue, int round, int maxFret) {
        Kind[] rot = rotation(venue);
        return make(r, rot[round % rot.length], venue, maxFret);
    }
}
