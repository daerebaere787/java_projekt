import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
/** Readable fretboard heatmap: blue is new, amber needs work, green is secure. */
final class MasteryView extends JComponent {
    private final Mastery m;private final int strings,frets;
    MasteryView(Mastery m,int strings,int frets){this.m=m;this.strings=strings;this.frets=frets;setPreferredSize(new Dimension(700,strings*29+45));setMaximumSize(new Dimension(Integer.MAX_VALUE,strings*29+45));setToolTipText("Lernkarte");addMouseListener(new MouseAdapter(){public void mousePressed(MouseEvent e){int[] pos=position(e);if(pos!=null)GuitarSound.play(Fretboard.midi(pos[0],pos[1]));}});}
    private int cell(){return Math.max(1,(getWidth()-55)/(frets+1));}
    private int[] position(MouseEvent e){int s=6-strings+(e.getY()-26)/29,f=(e.getX()-42)/cell();return e.getX()>=42&&e.getY()>=26&&s<6&&f>=0&&f<=frets?new int[]{s,f}:null;}
    public String getToolTipText(MouseEvent e){int[] p=position(e);return p==null?null:Fretboard.STRINGS[p[0]]+" · Bund "+p[1]+": "+Fretboard.note(p[0],p[1])+" — "+m.correct(p[0],p[1])+" von "+m.seen(p[0],p[1])+" richtig";}
    protected void paintComponent(Graphics gg){Graphics2D g=(Graphics2D)gg.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setFont(new Font("SansSerif",Font.BOLD,12));int w=cell();for(int f=0;f<=frets;f++){g.setColor(Game.MUTED);g.drawString(""+f,42+f*w+Math.max(0,(w-12)/2),17);}for(int s=6-strings;s<6;s++){int y=26+(s-(6-strings))*29;g.setColor(Game.TEXT);g.drawString(Fretboard.STRINGS[s],12,y+18);for(int f=0;f<=frets;f++){int x=42+f*w;Color c=m.mastered(s,f)?new Color(38,126,100):m.seen(s,f)==0?new Color(42,58,81):new Color(139,99,50);g.setColor(c);g.fillRoundRect(x,y,Math.max(1,w-3),25,7,7);String note=Fretboard.note(s,f);g.setColor(Game.TEXT);g.setFont(new Font("SansSerif",Font.BOLD,w<30?10:12));g.drawString(note,x+(w-g.getFontMetrics().stringWidth(note))/2-1,y+17);}}g.dispose();}
}
