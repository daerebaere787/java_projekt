import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.function.IntConsumer;

/** Rhythm training in 4/4, with two bars of targets and a one-bar count-in. */
final class RhythmView extends JPanel {
    private final IntConsumer done; private final boolean recording; private final Timer clock;
    private final JComboBox<String> pattern=new JComboBox<>(new String[]{"Viertelnoten","Achtelnoten","Triolen","Sechzehntelnoten"});
    private final JSpinner tempo=new JSpinner(new SpinnerNumberModel(90,60,140,5));
    private final JLabel text=new JLabel("Wähle Rhythmus und Tempo."), points=new JLabel(" ");
    private final JButton start=new JButton("Session starten"), strike=new JButton("SCHLAGEN / SPACE");
    private final JPanel track; private long origin; private double beat; private int division,hits,extras,lastClick; private int[] judged; private boolean running,held;
    private final KeyEventDispatcher keys=e->{if(!isShowing()||!SwingUtilities.getWindowAncestor(this).isActive()||e.getKeyCode()!=KeyEvent.VK_SPACE)return false;if(e.getID()==KeyEvent.KEY_PRESSED){if(!held){held=true;hit(e.getWhen());}}else if(e.getID()==KeyEvent.KEY_RELEASED)held=false;return true;};
    RhythmView(boolean recording,boolean sound,IntConsumer done){this.recording=recording;this.done=done;setLayout(new BorderLayout(12,12));setBackground(Game.PANEL);text.setForeground(Color.WHITE);points.setForeground(Game.GOLD);
        JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT));top.setBackground(Game.PANEL);JLabel bpm=new JLabel("BPM");bpm.setForeground(Game.MUTED);top.add(pattern);top.add(tempo);top.add(bpm);top.add(start);top.add(text);text.setForeground(Game.TEXT);add(top,BorderLayout.NORTH);
        track=new JPanel(){protected void paintComponent(Graphics gg){super.paintComponent(gg);Graphics2D g=(Graphics2D)gg.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);int w=getWidth(),h=getHeight(),x0=w/4;double now=running?elapsed():0;g.setColor(Game.GOLD);g.fillRect(x0-3,35,6,h-70);g.setFont(new Font("SansSerif",Font.BOLD,22));g.drawString("HIT",x0-22,28);if(judged!=null){for(int i=0;i<judged.length;i++){int x=x0+(int)((target(i)-now)*w/2500);g.setColor(judged[i]==1?Game.GREEN:judged[i]==-1?Color.RED:i%division==0?Game.GOLD:new Color(70,190,230));g.fillRoundRect(x-12,h/2-30,24,60,12,12);}if(running){int b=(int)(now/beat);for(int i=0;i<4;i++){g.setColor(i==b%4?Game.GOLD:Game.CARD);g.fillOval(w/2-80+i*42,h-65,27,27);}g.setColor(Color.WHITE);g.drawString(b<4?"Einzählen: "+(b+1):b<12?"Takt "+(b/4)+"  •  Schlag "+(b%4+1):"Fertig",20,55);}}g.dispose();}};track.setBackground(Game.BG);add(track);
        JPanel bottom=new JPanel(new BorderLayout());bottom.setBackground(Game.PANEL);bottom.add(strike);bottom.add(points,BorderLayout.EAST);add(bottom,BorderLayout.SOUTH);strike.setFocusable(false);strike.addActionListener(e->hit());start.addActionListener(e->begin());clock=new Timer(8,e->update());}
    /** Hängt einen Hinweis an die Statuszeile an (z. B. den Songtitel nach einer Aufnahme). */
    void announce(String info){text.setText(text.getText()+"  •  "+info);}
    static double target(double beat,int division,int i){return 4*beat+i*beat/division;}
    private double target(int i){return target(beat,division,i);} private double elapsed(){return (System.nanoTime()-origin)/1e6;}
    void begin(){if(running)return;division=pattern.getSelectedIndex()+1;beat=60000.0/(int)tempo.getValue();judged=new int[8*division];hits=extras=0;lastClick=-1;held=false;origin=System.nanoTime();running=true;GuitarSound.scene(-1);start.setEnabled(false);pattern.setEnabled(false);tempo.setEnabled(false);points.setText("0 / "+judged.length);text.setText("Einzählen: 1, 2, 3, 4");clock.start();}
    private double tolerance(){return Math.min(150,beat/division*.42);}
    private void hit(){hit(0);}
    /** whenMillis ist der Zeitstempel der Taste; so zählt der Moment des Drückens, nicht der der Verarbeitung. */
    private void hit(long whenMillis){if(!running)return;double t=elapsed();if(whenMillis>0){long lag=System.currentTimeMillis()-whenMillis;if(lag>0&&lag<150)t-=lag;}if(t<target(0)-tolerance())return;int best=-1;double d=tolerance();for(int i=0;i<judged.length;i++)if(judged[i]==0&&Math.abs(target(i)-t)<=d){best=i;d=Math.abs(target(i)-t);}if(best>=0){judged[best]=1;hits++;text.setText("Treffer: "+Math.round(d)+" ms");GuitarSound.play(40+best%5);}else{extras++;text.setText("Daneben!");}points.setText(hits+" / "+judged.length+" | Fehler: "+extras);track.repaint();}
    private void update(){double t=elapsed();int b=(int)(t/beat);if(b!=lastClick&&b<12){lastClick=b;GuitarSound.click(b%4==0);}for(int i=0;i<judged.length;i++)if(judged[i]==0&&t>target(i)+tolerance())judged[i]=-1;if(t>12*beat+200){running=false;clock.stop();start.setEnabled(true);pattern.setEnabled(true);tempo.setEnabled(true);int result=Math.max(0,8*(hits-extras)/judged.length);text.setText((recording?(result>=6?"Song aufgenommen!":"Aufnahme fehlgeschlagen"):"Session beendet")+" • "+result+"/8 Wertung");done.accept(result);GuitarSound.scene(recording?2:1);}track.repaint();}
    @Override public void addNotify(){super.addNotify();KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(keys);}
    @Override public void removeNotify(){running=false;clock.stop();KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(keys);super.removeNotify();}
}
