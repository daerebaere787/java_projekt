import java.util.Random;
import java.util.function.BiFunction;

/** Entscheidungen nach dem ersten Sieg auf einer Bühne. Jede Wahl hat eigene Folgen, manche mit Risiko. */
public final class Backstage {
    public record Choice(String label, int minMoney, BiFunction<Player, Random, String> apply) {}
    public record Event(String title, String text, Choice a, Choice b) {}

    public static final Event[] ALL = {
        new Event("Radiointerview", "Ein lokaler Radiosender möchte euch live im Studio.",
            new Choice("Brav antworten (sicher)", 0, (p, r) -> { p.fans += 30; return "Sympathisch und souverän: +30 Fans."; }),
            new Choice("Einen Jingle improvisieren (Risiko)", 0, (p, r) -> {
                if (r.nextBoolean()) { p.fans += 70; p.xp += 30; return "Der Jingle wird zum Hit im Sender: +70 Fans, +30 XP."; }
                p.fans += 5; return "Der Reim geht daneben, aber alle lachen: +5 Fans."; })),
        new Event("Werbeauftritt", "Ein Musikladen bietet euch einen Auftritt im Schaufenster an.",
            new Choice("Gage nehmen", 0, (p, r) -> { p.money += 120; return "Der Ladenbesitzer zahlt bar: +CHF 120."; }),
            new Choice("Workshop statt Gage", 0, (p, r) -> { p.xp += 50; return "Der Inhaber zeigt dir Tricks am Amp: +50 XP."; })),
        new Event("Jugendclub", "Ein Jugendclub bittet um Unterstützung.",
            new Choice("Workshop geben", 0, (p, r) -> { p.fans += 20; p.xp += 40; return "Die Kids fragen nach Autogrammen: +20 Fans, +40 XP."; }),
            new Choice("Spendenkonzert (CHF 50 Technik)", 50, (p, r) -> { p.money -= 50; p.fans += 60; return "Der Abend füllt den Club: +60 Fans, -CHF 50."; })),
        new Event("Gerissene Saite", "Mitten im Soundcheck reisst die hohe e-Saite.",
            new Choice("Ersatz kaufen (CHF 40)", 40, (p, r) -> { p.money -= 40; p.xp += 30; return "Du lernst, schnell zu wechseln: +30 XP, -CHF 40."; }),
            new Choice("Mit fünf Saiten weiterspielen (Risiko)", 0, (p, r) -> {
                if (r.nextInt(10) < 6) { p.fans += 50; return "Das Publikum liebt das Chaos: +50 Fans."; }
                p.fans = Math.max(0, p.fans - 10); return "Der Ton kippt, einige gehen früher: -10 Fans."; })),
        new Event("Merch-Stand", "Mia schlägt vor, eigene T-Shirts zu drucken.",
            new Choice("Shirts drucken (CHF 80)", 80, (p, r) -> { p.money += 140; return "Die Shirts sind ausverkauft: Gewinn CHF 140 (Einsatz abgezogen)."; }),
            new Choice("Lieber sparen", 0, (p, r) -> { p.xp += 15; return "Du übst stattdessen: +15 XP."; })),
        new Event("Fanbrief", "Hinter der Bühne wartet ein handgeschriebener Brief.",
            new Choice("Persönlich antworten", 0, (p, r) -> { p.fans += 15; p.xp += 10; return "Ein Fan fürs Leben: +15 Fans, +10 XP."; }),
            new Choice("Brief an die Wand hängen", 0, (p, r) -> { p.fans += 10; return "Die Band lächelt jeden Abend: +10 Fans."; }))
    };

    public static int pick(Random r, int previous) {
        int i; do { i = r.nextInt(ALL.length); } while (i == previous && ALL.length > 1); return i;
    }
}
