import javax.swing.*;
import java.awt.*;
import java.util.Random;

/** Animierte Stimmungsanzeige mit Funkenflug, wenn eine neue Stufe erreicht wird. */
public final class HypeMeter extends JComponent {
    private int value, shown, tier; private final Timer timer; private final Random rnd = new Random();
    private final double[][] sparks = new double[24][4]; // x, y, vx, leben
    HypeMeter() { setPreferredSize(new Dimension(400, 34)); setMaximumSize(new Dimension(Integer.MAX_VALUE, 34)); setAlignmentX(LEFT_ALIGNMENT); timer = new Timer(33, e -> step()); }
    void setValue(int v) {
        int newTier = Hype.tier(v);
        if (newTier > tier) burst();
        tier = newTier; value = v; repaint();
    }
    private void burst() { for (double[] s : sparks) { s[0] = Math.max(0.05, Math.min(0.95, value / 100.0)); s[1] = 0.5; s[2] = (rnd.nextDouble() - .5) * .04; s[3] = 1; } }
    private void step() {
        if (shown < value) shown++; else if (shown > value) shown -= Math.min(2, shown - value);
        for (double[] s : sparks) if (s[3] > 0) { s[0] += s[2]; s[1] -= .03; s[3] -= .04; }
        repaint();
    }
    @Override public void addNotify() { super.addNotify(); timer.start(); }
    @Override public void removeNotify() { timer.stop(); super.removeNotify(); }
    @Override protected void paintComponent(Graphics gg) {
        Graphics2D g = (Graphics2D) gg.create(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight(), barW = w - 210;
        g.setColor(Game.CARD); g.fillRoundRect(0, 6, barW, h - 12, 14, 14);
        int fill = (int) (barW * shown / 100.0);
        if (fill > 0) { g.setPaint(new GradientPaint(0, 0, new Color(250, 200, 80), barW, 0, new Color(240, 70, 60))); g.fillRoundRect(0, 6, fill, h - 12, 14, 14); }
        g.setColor(new Color(255, 255, 255, 60));
        for (int i = 1; i < 5; i++) g.drawLine(barW * i / 5, 8, barW * i / 5, h - 8);
        for (double[] s : sparks) if (s[3] > 0) { g.setColor(new Color(255, 220, 120, (int) (255 * s[3]))); g.fillOval((int) (s[0] * barW), (int) (s[1] * h), 5, 5); }
        g.setColor(Game.GOLD); g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("STIMMUNG: " + Hype.tierName(value).toUpperCase(), barW + 12, h / 2 + 5);
        g.dispose();
    }
}
