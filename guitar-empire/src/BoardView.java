import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.function.BiConsumer;

/** Clickable fretboard with string gauges, frets and inlays. */
public final class BoardView extends JComponent {
    private int max=12, markString=-1, markFret=-1, selectedString=-1, selectedFret=-1;
    private boolean showNotes, right; private int highlightString=-1;
    private java.util.Set<String> highlight=java.util.Set.of();
    private final BiConsumer<Integer,Integer> listener;
    BoardView(BiConsumer<Integer,Integer> listener){this.listener=listener;setPreferredSize(new Dimension(900,280));setToolTipText("Klicke auf eine Saite in einem Bund.");addMouseListener(new MouseAdapter(){public void mousePressed(MouseEvent e){int f=(int)Math.floor((e.getX()-42)/width());int s=(int)Math.round((e.getY()-top())/spacing());if(f>=0&&f<=max&&s>=0&&s<6&&Math.abs(e.getY()-top()-s*spacing())<=spacing()/2)listener.accept(s,f);}});}
    private double width(){return Math.max(1,(getWidth()-56.0)/(max+1));}
    private double top(){return 56;}
    private double spacing(){return Math.max(14,(getHeight()-108.0)/5);}
    void configure(int max,boolean showNotes,int s,int f){this.max=max;this.showNotes=showNotes;markString=s;markFret=f;selectedString=-1;highlight=java.util.Set.of();highlightString=-1;repaint();}
    /** Hebt alle Positionen dieser Tonklassen hervor (Akkorde und Skalen). */
    void reveal(String note,int string){highlight=java.util.Set.of(note);highlightString=string;showNotes=true;repaint();}
    void highlight(java.util.Set<String> notes){highlightString=-1;highlight=notes;showNotes=!notes.isEmpty();repaint();}
    void select(int s,int f,boolean right){selectedString=s;selectedFret=f;this.right=right;repaint();}
    protected void paintComponent(Graphics graphics){Graphics2D g=(Graphics2D)graphics.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);double w=width(),h=spacing();int bottom=(int)(top()+5*h+24);g.setPaint(new GradientPaint(0,35,new Color(121,79,49),0,bottom,new Color(38,27,26)));g.fillRoundRect(42,34,getWidth()-56,bottom-34,12,12);
        g.setColor(new Color(240,196,129,17));for(int j=0;j<34;j++){int yy=36+j*Math.max(1,(bottom-36)/34);g.drawLine(44,yy,getWidth()-16,yy+(j%3-1)*3);}
        for(int f=0;f<=max;f++){int x=(int)(42+f*w),mid=(int)(x+w/2);g.setColor(new Color(180,185,193));g.setFont(new Font("SansSerif",Font.BOLD,12));g.drawString(""+f,mid-5,23);g.setColor(f==1?new Color(232,220,185):new Color(153,151,145));g.setStroke(new BasicStroke(f==1?4:2));g.drawLine(x,35,x,bottom);if(f==3||f==5||f==7||f==9||f==12||f==15||f==17||f==19||f==21||f==24){g.setColor(new Color(220,210,190,100));int y=(int)(top()+2.5*h);if(f%12==0){g.fillOval(mid-5,(int)(top()+h*1.5)-5,10,10);g.fillOval(mid-5,(int)(top()+h*3.5)-5,10,10);}else g.fillOval(mid-5,y-5,10,10);}}
        for(int s=0;s<6;s++){int y=(int)(top()+s*h);g.setColor(new Color(220,223,232));g.setFont(new Font("SansSerif",Font.BOLD,15));g.drawString(Fretboard.STRINGS[s],15,y+5);g.setColor(new Color(227,219,192));g.setStroke(new BasicStroke(1+s*.48f));g.drawLine(42,y,getWidth()-14,y);for(int f=0;f<=max;f++){int x=(int)(42+(f+.5)*w);boolean marked=s==markString&&f==markFret,chosen=s==selectedString&&f==selectedFret;boolean hl=!highlight.isEmpty()&&highlight.contains(Fretboard.note(s,f))&&(highlightString<0||highlightString==s);if(!highlight.isEmpty()&&!hl&&!marked&&!chosen)continue;if(marked||chosen||showNotes){int r=(int)Math.min(15,Math.max(8,w/2-2));g.setColor(chosen?(right?new Color(70,195,135):new Color(225,88,95)):marked?new Color(247,184,69):hl?new Color(91,150,235):new Color(22,25,32,220));g.fillOval(x-r,y-r,2*r,2*r);g.setColor(marked||chosen?new Color(20,24,29):Color.WHITE);g.setFont(new Font("SansSerif",Font.BOLD,Math.min(12,r)));String t=showNotes?Fretboard.note(s,f):marked?"?":"";g.drawString(t,x-g.getFontMetrics().stringWidth(t)/2,y+4);}}}g.dispose();}
}
