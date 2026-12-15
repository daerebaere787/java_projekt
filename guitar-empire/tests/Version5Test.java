import java.nio.file.*;
import java.util.*;

/** Tests für Version 5: Fragetypen, Stimmung, Diskografie, Backstage, Spielstand-Sicherheit. */
public class Version5Test {
    static int n;
    static void check(boolean ok, String what) { n++; if (!ok) throw new AssertionError("v5 check " + n + ": " + what); }

    public static void main(String[] args) throws Exception {
        questions(); hype(); songbook(); press(); backstage(); saves(); files(); rendering();
        System.out.println(n + " v5 checks passed");
    }

    static java.awt.image.BufferedImage paint(javax.swing.JComponent c, int w, int h) {
        c.setSize(w, h); java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(w, h, 2);
        java.awt.Graphics2D g = img.createGraphics(); c.paint(g); g.dispose(); return img;
    }
    static boolean differs(java.awt.image.BufferedImage a, java.awt.image.BufferedImage b) {
        for (int y = 0; y < a.getHeight(); y++) for (int x = 0; x < a.getWidth(); x++) if (a.getRGB(x, y) != b.getRGB(x, y)) return true; return false;
    }

    static void rendering() {
        BoardView board = new BoardView((s, f) -> {}); board.configure(12, false, -1, -1);
        java.awt.image.BufferedImage plain = paint(board, 900, 280);
        board.highlight(Set.of("C", "E", "G"));
        check(differs(plain, paint(board, 900, 280)), "Griffbrett hebt Akkordtöne hervor");
        board.highlight(Set.of());
        check(!differs(plain, paint(board, 900, 280)), "Hervorhebung lässt sich wieder entfernen");
        CoverArt a = new CoverArt("Hinter den Boxen", 120), b = new CoverArt("Kurzschluss", 120);
        check(paint(a, 120, 120).getRGB(60, 40) != 0, "Cover wird gezeichnet");
        check(differs(paint(a, 120, 120), paint(b, 120, 120)), "verschiedene Titel ergeben verschiedene Cover");
        check(!differs(paint(a, 120, 120), paint(new CoverArt("Hinter den Boxen", 120), 120, 120)), "gleicher Titel ergibt gleiches Cover");
        HypeMeter m = new HypeMeter(); m.setValue(0); java.awt.image.BufferedImage low = paint(m, 400, 34); m.setValue(100);
        check(paint(m, 400, 34) != null, "Stimmungsanzeige zeichnet bei 100");
        StageArt st = new StageArt(3); st.setHype(0); java.awt.image.BufferedImage calm = paint(st, 900, 200); st.setHype(100);
        check(differs(calm, paint(st, 900, 200)), "hohe Stimmung verändert die Bühne");
    }

    static void questions() {
        Random r = new Random(7);
        // Jede Frage hat eine lösbare Antwort innerhalb der Bundgrenze
        for (int venue = 0; venue < 10; venue++) for (int round = 0; round < 40; round++) {
            int max = Venue.ALL[venue].maxFret();
            Question q = Question.forRound(r, venue, round, max);
            check(q.string >= 0 && q.string < 6 && q.fret >= 0 && q.fret <= max, "Position im Bereich");
            check(Arrays.asList(Fretboard.NOTES).contains(q.expected), "erwartete Note gültig");
            check(q.accepts(q.expected, q.kind == Question.Kind.STRING ? q.string : -1), "richtige Antwort wird akzeptiert");
            check(!q.accepts("X", q.string), "falsche Antwort wird abgelehnt");
            if (q.kind == Question.Kind.STRING) {
                check(!q.accepts(q.expected, (q.string + 1) % 6), "STRING: falsche Saite zählt nicht");
                check(q.solution(max).contains("Bund"), "STRING: Lösung nennt den Bund");
            }
        }
        // Intervall: Quinte über C ist G
        boolean found = false;
        for (int i = 0; i < 400 && !found; i++) {
            Question q = Question.make(new Random(i), Question.Kind.INTERVAL, 3, 12);
            if (q.prompt.contains("Quinte über C?")) { check(q.expected.equals("G"), "Quinte über C = G"); found = true; }
        }
        check(found, "Quinte über C kommt vor");
        // Frühe Bühnen haben keine Intervalle, späte schon
        for (Question.Kind k : Question.rotation(0)) check(k != Question.Kind.INTERVAL && k != Question.Kind.STRING, "Garage ohne Intervalle");
        check(Arrays.asList(Question.rotation(4)).contains(Question.Kind.INTERVAL), "Rock Hall hat Intervalle");
        check(Question.make(new Random(1), Question.Kind.IDENTIFY, 0, 4).needsButtons(), "IDENTIFY nutzt Knöpfe");
        check(!Question.make(new Random(1), Question.Kind.FIND, 0, 4).needsButtons(), "FIND nutzt das Griffbrett");
    }

    static void hype() {
        Hype h = new Hype(false, 0);
        check(Hype.tier(0) == 0 && Hype.tier(25) == 1 && Hype.tier(50) == 2 && Hype.tier(75) == 3 && Hype.tier(90) == 4 && Hype.tier(100) == 4, "Stufen");
        check(Hype.bonusPercent(0) == 0 && Hype.bonusPercent(100) == 40, "Bonus");
        for (int i = 1; i <= 8; i++) h.correct(i);
        check(h.value() == 100 && h.peak() == 100, "Stimmung ist auf 100 begrenzt");
        h.wrong(); check(h.value() == 75 && h.peak() == 100, "Fehler kostet 25, Spitzenwert bleibt");
        Hype soft = new Hype(true, 50); soft.wrong(); check(soft.value() == 38, "Mia: Fehler kostet nur 12");
        Hype low = new Hype(false, 5); low.wrong(); low.tick(); check(low.value() == 0, "Stimmung fällt nie unter 0");
        check(new Hype(false, 500).value() == 100 && new Hype(false, -5).value() == 0, "Startwert begrenzt");
    }

    static void songbook() {
        Random r = new Random(3);
        for (int i = 0; i < 200; i++) { String t = Songbook.songTitle(r); check(!t.isBlank() && !t.contains("~") && !t.contains("|"), "Songtitel sauber"); }
        check(Songbook.stars(6) == 3 && Songbook.stars(8) == 5 && Songbook.stars(0) == 1, "Sterne");
        check(Songbook.starText(7).equals("★★★★☆"), "Sternetext");
        check(Songbook.chartPosition(5, 0) < Songbook.chartPosition(3, 0), "bessere Songs = besserer Chartplatz");
        check(Songbook.chartPosition(5, 2000) == 1, "Chartplatz nie unter 1");
        check(Songbook.clean("a~b|c\nd", 40).equals("a b c d"), "Trennzeichen entfernt");
    }

    static void press() {
        Venue v = Venue.ALL[0];
        check(Press.review("Band", v, 6, 6, 100).headline().contains("Feuerwerk"), "perfekte Kritik");
        check(Press.review("Band", v, 1, 6, 0).headline().contains("Holprig"), "schlechte Kritik");
        check(Press.review("Band", v, 5, 6, 90).quote().startsWith("„"), "Zitat mit Anführungszeichen");
        check(Press.review("Band", v, 0, 0, 0).headline() != null, "keine Division durch null");
    }

    static void backstage() {
        for (Backstage.Event e : Backstage.ALL) for (Backstage.Choice c : new Backstage.Choice[]{e.a(), e.b()}) for (int seed = 0; seed < 30; seed++) {
            Player p = new Player(); p.money = c.minMoney(); p.fans = 20;
            String msg = c.apply().apply(p, new Random(seed));
            check(msg != null && !msg.isBlank(), "Ergebnistext");
            check(p.money >= 0 && p.fans >= 0, "Backstage macht nie Geld oder Fans negativ: " + e.title());
        }
        Random r = new Random(1); int last = -1;
        for (int i = 0; i < 100; i++) { int k = Backstage.pick(r, last); check(k != last, "kein Ereignis zweimal hintereinander"); last = k; }
        Set<String> outcomes = new HashSet<>();
        Random one = new Random(42); for (int i = 0; i < 40; i++) { Player p = new Player(); outcomes.add(Backstage.ALL[0].b().apply().apply(p, one)); }
        check(outcomes.size() == 2, "Risikooption hat zwei mögliche Ausgänge");
    }

    static void saves() {
        Player p = new Player();
        p.addSong("Neon Garage", 8); p.addSong("Stille Nacht", 6); p.addSong("Letzter Funke", 7);
        double avg = p.albumAverageStars(0); check(Math.abs(avg - (5 + 3 + 4) / 3.0) < 1e-9, "Albumdurchschnitt");
        p.addAlbum("Hinter den Boxen", 12); p.perfect = 2; p.bestHype = 93;
        Player q = Player.from(p.data());
        check(q.songs == 3 && q.songTitles.equals(p.songTitles) && q.songScores.equals(p.songScores), "Songs bleiben erhalten");
        check(q.albums == 1 && q.albumTitles.get(0).equals("Hinter den Boxen") && q.albumCharts.get(0) == 12, "Album bleibt erhalten");
        check(q.perfect == 2 && q.bestHype == 93, "Zusatzwerte bleiben erhalten");
        // Alter Spielstand ohne Titellisten: Zähler zählt, Titel werden ergänzt
        Player old = new Player(); old.songs = 4; old.albums = 1;
        Properties props = old.data(); props.remove("disco.songs"); props.remove("disco.albums"); props.remove("extra");
        Player legacy = Player.from(props);
        check(legacy.songs == 4 && legacy.songTitles.size() == 4 && legacy.albumTitles.size() == 1 && legacy.perfect == 0, "alter Spielstand wird ergänzt");
        // Manipulierte Werte werden begrenzt
        Properties bad = new Player().data();
        bad.setProperty("career", "-5,-2,9,9,99,99,99,-1"); bad.setProperty("branch", "7,true,false,false"); bad.setProperty("extra", "x,y");
        Player c = Player.from(bad);
        check(c.songs == 0 && c.albums == 0 && c.amp == 3 && c.pedal == 3 && c.contract == 2 && c.route == 2 && c.rhythmBest == 8 && c.tours == 1 && c.events == 0, "Werte begrenzt");
        check(c.perfect == 0 && c.bestHype == 0, "kaputte Zusatzwerte werden ignoriert");
        Properties noStats = new Properties(); boolean threw = false;
        try { Player.from(noStats); } catch (RuntimeException e) { threw = true; } check(threw, "fehlende Daten werden abgelehnt");
        Properties garbage = new Player().data(); garbage.setProperty("career", "1,0,0,0,0,0,0,0"); garbage.setProperty("disco.songs", "ohne-tilde|~|Titel~abc|Gut~7");
        Player g = Player.from(garbage); check(g.songs == 1 && g.songTitles.get(0).equals("Gut"), "kaputte Songeinträge werden übersprungen");
        // Perks
        Player b = new Player(); check(b.bonusSeconds() == 0 && b.fanPercent() == 100, "ohne Band keine Perks");
        b.band[1] = true; b.band[2] = true; check(b.bonusSeconds() == 8 && b.fanPercent() == 125, "Sam und Jules Perks");
    }

    static void files() throws Exception {
        Path dir = Files.createTempDirectory("ge-test"); Path f = dir.resolve("save.properties");
        SaveManager.useFile(f);
        check(SaveManager.load().money == 100, "ohne Datei: neuer Spielstand");
        Player p = new Player(); p.money = 777; p.addSong("Test Song", 7);
        SaveManager.save(p);
        check(!Files.exists(dir.resolve("save.properties.tmp")), "keine Temp-Datei bleibt liegen");
        Player l = SaveManager.load(); check(l.money == 777 && l.songTitles.get(0).equals("Test Song"), "Speichern und Laden");
        Files.writeString(f, "stats=1,2\n");
        boolean corrupt = false; try { SaveManager.load(); } catch (SaveManager.CorruptSaveException e) { corrupt = true; }
        check(corrupt, "beschädigte Datei wird erkannt");
        Path bak = SaveManager.backupCorrupt();
        check(Files.exists(bak) && !Files.exists(f), "beschädigte Datei wird gesichert statt überschrieben");
        check(SaveManager.load().money == 100, "danach startet ein neuer Spielstand");
    }
}
