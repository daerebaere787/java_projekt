/** Publikumsstimmung eines Konzerts: steigt mit Treffern und Combos, sinkt bei Fehlern und mit der Zeit. */
public final class Hype {
    public static final String[] TIERS = {"Kühl", "Warm", "Heiss", "Euphorie", "Ekstase"};
    private static final int[] LIMITS = {0, 25, 50, 75, 90};
    private static final int[] BONUS = {0, 5, 15, 25, 40};   // Prozent auf Gage und Fans

    private int value, peak;
    private final boolean softLanding;   // Mias Perk: Fehler kosten nur halb so viel Stimmung

    public Hype(boolean softLanding, int start) { this.softLanding = softLanding; value = Math.max(0, Math.min(100, start)); peak = value; }

    public int value() { return value; }
    public int peak() { return peak; }
    public void correct(int combo) { value = Math.min(100, value + 15 + Math.min(10, combo * 2)); peak = Math.max(peak, value); }
    public void wrong() { value = Math.max(0, value - (softLanding ? 12 : 25)); }
    public void tick() { value = Math.max(0, value - 1); }

    public static int tier(int v) { int t = 0; for (int i = 0; i < LIMITS.length; i++) if (v >= LIMITS[i]) t = i; return t; }
    public static String tierName(int v) { return TIERS[tier(v)]; }
    public static int bonusPercent(int v) { return BONUS[tier(v)]; }
}
