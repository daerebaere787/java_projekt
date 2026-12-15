import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

/** Aus dem Albumtitel erzeugtes Cover: jeder Titel ergibt immer dasselbe Bild. */
public final class CoverArt extends JComponent {
    private final String title;
    CoverArt(String title, int size) { this.title = title; setPreferredSize(new Dimension(size, size)); setMinimumSize(new Dimension(size, size)); setMaximumSize(new Dimension(size, size)); }
    @Override protected void paintComponent(Graphics gg) {
        Graphics2D g = (Graphics2D) gg.create(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight(); Random r = new Random(title.hashCode());
        Color a = Color.getHSBColor(r.nextFloat(), .65f, .85f), b = Color.getHSBColor(r.nextFloat(), .8f, .30f);
        g.setPaint(new GradientPaint(0, 0, a, w, h, b)); g.fillRoundRect(0, 0, w, h, 14, 14);
        for (int i = 0; i < 5; i++) {
            g.setColor(new Color(255, 255, 255, 30 + r.nextInt(50)));
            int d = w / 4 + r.nextInt(w / 2);
            if (r.nextBoolean()) g.fill(new Ellipse2D.Double(r.nextInt(w) - d / 2.0, r.nextInt(h) - d / 2.0, d, d));
            else { g.setStroke(new BasicStroke(3 + r.nextInt(5))); g.drawLine(r.nextInt(w), 0, r.nextInt(w), h); }
        }
        g.setColor(new Color(0, 0, 0, 150)); g.fillRect(0, h - h / 4, w, h / 4);
        g.setColor(Color.WHITE);
        String t = title.toUpperCase(); int size = Math.max(9, w / 8);
        g.setFont(new Font("SansSerif", Font.BOLD, size));
        while (g.getFontMetrics().stringWidth(t) > w - 10 && size > 8) { size--; g.setFont(new Font("SansSerif", Font.BOLD, size)); }
        while (g.getFontMetrics().stringWidth(t) > w - 10 && t.length() > 3) t = t.substring(0, t.length() - 2);
        g.drawString(t, 6, h - h / 10); g.dispose();
    }
}
