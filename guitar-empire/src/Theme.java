import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Consistent game skin, with a custom gradient shell and interactive buttons. */
final class Theme {
    static void install(){UIManager.put("Panel.background",Game.PANEL);UIManager.put("Label.foreground",Game.TEXT);UIManager.put("Button.background",Game.CARD);UIManager.put("Button.foreground",Game.TEXT);UIManager.put("ComboBox.background",Game.CARD);UIManager.put("ComboBox.foreground",Game.TEXT);UIManager.put("TextField.background",Game.CARD);UIManager.put("TextField.foreground",Game.TEXT);UIManager.put("Spinner.background",Game.CARD);UIManager.put("CheckBox.foreground",Game.TEXT);UIManager.put("OptionPane.background",Game.PANEL);UIManager.put("OptionPane.messageForeground",Game.TEXT);UIManager.put("ScrollBar.thumb",new Color(69,81,105));UIManager.put("ScrollBar.track",Game.BG);UIManager.put("List.background",Game.PANEL);UIManager.put("List.foreground",Game.TEXT);UIManager.put("ProgressBar.selectionForeground",Game.BG);UIManager.put("ProgressBar.selectionBackground",Game.TEXT);}
    static class ScrollContent extends JPanel implements Scrollable {
        ScrollContent(){super(new BorderLayout());setOpaque(false);}
        public Dimension getPreferredScrollableViewportSize(){return getPreferredSize();}
        public int getScrollableUnitIncrement(Rectangle r,int o,int d){return 25;}
        public int getScrollableBlockIncrement(Rectangle r,int o,int d){return Math.max(25,r.height-35);}
        public boolean getScrollableTracksViewportWidth(){return true;}
        public boolean getScrollableTracksViewportHeight(){return false;}
    }
    static class Shell extends JPanel {Shell(LayoutManager m){super(m);}protected void paintComponent(Graphics gg){Graphics2D g=(Graphics2D)gg.create();int w=getWidth(),h=getHeight();if(w<=0||h<=0){g.dispose();return;}g.setPaint(new GradientPaint(0,0,new Color(24,28,43),w,h,new Color(11,13,19)));g.fillRect(0,0,w,h);g.setPaint(new RadialGradientPaint(new Point2D.Float(w*.82f,h*.12f),Math.max(w,h)*.65f,new float[]{0,1},new Color[]{new Color(123,64,41,85),new Color(15,15,21,0)}));g.fillRect(0,0,w,h);g.setColor(new Color(220,180,130,12));for(int x=0;x<w+h;x+=65)g.drawLine(x,0,x-h,h);g.dispose();}}
    static class Button extends JButton {Button(String text){super(text);setContentAreaFilled(false);setOpaque(false);setRolloverEnabled(true);}protected void paintComponent(Graphics gg){Graphics2D g=(Graphics2D)gg.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);Color c=getBackground();if(!isEnabled())c=new Color(36,42,54);else if(getModel().isPressed())c=c.darker();else if(getModel().isRollover())c=c.brighter();g.setPaint(new GradientPaint(0,0,c,0,getHeight(),c.darker()));g.fillRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);g.setColor(new Color(255,255,255,isEnabled()?27:10));g.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);g.dispose();super.paintComponent(gg);}}
}
