import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Random;

public class Game extends JFrame {
    private static final Color BG=new Color(19,21,28), PANEL=new Color(32,36,46), GOLD=new Color(242,184,75), TEXT=new Color(235,237,243);
    private final Random random=new Random();
    private Player player;
    private final JPanel body=new JPanel(new BorderLayout(12,12));
    private final JLabel stats=new JLabel();
    private final JLabel feedback=new JLabel(" ");
    private final JLabel prompt=new JLabel(" ");
    private final JButton[][] frets=new JButton[6][13];
    private JPanel answers;
    private boolean concert, identify, active;
    private int targetString,targetFret,round,hits,seconds;
    private Timer timer;
    public Game() {
        super("Guitar Empire");
        try { player=SaveManager.load(); } catch(Exception e) { player=new Player(); JOptionPane.showMessageDialog(this,"Spielstand konnte nicht geladen werden."); }
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter(){ public void windowClosing(java.awt.event.WindowEvent e){ save(); dispose(); }});
        setMinimumSize(new Dimension(900,550)); setSize(1100,680); setLocationRelativeTo(null);
        JPanel root=new JPanel(new BorderLayout(14,14)); root.setBackground(BG); root.setBorder(new EmptyBorder(20,20,20,20)); setContentPane(root);
        JPanel top=new JPanel(new BorderLayout()); top.setOpaque(false);
        JLabel title=label("GUITAR EMPIRE",32); title.setForeground(GOLD); top.add(title,BorderLayout.WEST);
        stats.setForeground(TEXT); top.add(stats,BorderLayout.EAST); root.add(top,BorderLayout.NORTH);
        JPanel nav=new JPanel(new GridLayout(0,1,8,8)); nav.setOpaque(false);
        nav.add(button("Karriere",()->home())); nav.add(button("Training: Note finden",()->start(false,false)));
        nav.add(button("Training: Note erkennen",()->start(false,true))); nav.add(button("Konzert",()->start(true,false)));
        nav.add(button("Gitarrenshop",()->shop(false))); nav.add(button("Inventar",()->shop(true))); nav.add(button("Speichern",()->{if(save()) JOptionPane.showMessageDialog(this,"Spielstand gespeichert.");}));
        root.add(nav,BorderLayout.WEST); body.setOpaque(false); root.add(body,BorderLayout.CENTER); home();
    }
    private JLabel label(String t,int size){ JLabel l=new JLabel(t); l.setForeground(TEXT); l.setFont(new Font("SansSerif",Font.BOLD,size)); return l; }
    private JButton button(String t,Runnable action){ JButton b=new JButton(t); b.setBackground(PANEL); b.setForeground(TEXT); b.setFocusPainted(false); b.addActionListener(e->action.run()); return b; }
    private JPanel column(){ JPanel p=new JPanel(); p.setOpaque(false); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS)); return p; }
    private void refresh(){ stats.setText("CHF "+player.money+"  |  XP "+player.xp+"  |  Level "+player.level()+"  |  Fans "+player.fans); }
    private boolean save(){ try { SaveManager.save(player); return true; } catch(Exception e){ JOptionPane.showMessageDialog(this,"Speichern fehlgeschlagen: "+e.getMessage()); return false; } }
    private void clear(){ if(timer!=null)timer.stop(); active=false; body.removeAll(); refresh(); }
    private void showPanel(JPanel p){ body.add(p,BorderLayout.CENTER); body.revalidate(); body.repaint(); }
    private void home(){ clear(); JPanel p=column(); p.add(label("Road to Rockstar",30)); p.add(Box.createVerticalStrut(20)); p.add(label("Karriere: "+player.rank(),23)); p.add(label("Gitarre: "+Gear.CATALOG[player.equipped].name(),18)); p.add(label("Konzerte: "+player.concerts,18)); p.add(label("Trefferquote: "+(player.attempts==0?0:100*player.correct/player.attempts)+" %",18)); p.add(Box.createVerticalStrut(20)); p.add(label("Trainiere Noten, spiele Konzerte und kaufe bessere Gitarren.",16)); p.add(label("Je 100 XP steigt dein Level, bis Level 5.",16)); p.add(label("Konzerte: 10 Fragen in 60 Sekunden. Mindestens 6 Treffer.",16)); showPanel(p); }
    private void shop(boolean inventory){ clear(); JPanel p=column(); p.add(label(inventory?"Dein Inventar":"Gitarrenshop",28)); for(int i=0;i<Gear.CATALOG.length;i++){ final int index=i; Gear g=Gear.CATALOG[i]; if(inventory&&!player.owned[i])continue; JPanel row=new JPanel(new BorderLayout(8,8)); row.setBackground(PANEL); row.setBorder(new EmptyBorder(12,12,12,12)); row.add(label(g.name()+"  |  CHF "+g.price()+"  |  +"+g.bonus()+" % Gage",16)); JButton b=button(player.owned[i]?(player.equipped==i?"Ausgerüstet":"Ausrüsten"):"Kaufen",()->{if(player.owned[index])player.equipped=index;else if(!player.buy(index)){JOptionPane.showMessageDialog(this,"Nicht genug Geld.");return;} save();shop(inventory);}); b.setEnabled(player.equipped!=i); row.add(b,BorderLayout.EAST); p.add(row); p.add(Box.createVerticalStrut(8)); } showPanel(p); }
    private void start(boolean gig,boolean recognition){ clear(); concert=gig; identify=recognition; active=true; round=0; hits=0; seconds=60;
        JPanel p=new JPanel(new BorderLayout(10,10)); p.setOpaque(false); JPanel header=column(); prompt.setForeground(GOLD); prompt.setFont(new Font("SansSerif",Font.BOLD,24)); feedback.setForeground(TEXT); feedback.setText(" "); header.add(prompt); header.add(feedback); p.add(header,BorderLayout.NORTH);
        JPanel grid=new JPanel(new GridLayout(7,14,3,5)); grid.setOpaque(false); grid.add(label("Saite",12)); for(int f=0;f<=12;f++)grid.add(label(" "+f,12));
        for(int s=0;s<6;s++){ grid.add(label(Fretboard.STRINGS[s],16)); for(int f=0;f<=12;f++){final int ss=s,ff=f; JButton b=button(" ",()->answer(Fretboard.note(ss,ff))); b.setMargin(new Insets(2,2,2,2)); frets[s][f]=b; grid.add(b); }} p.add(grid,BorderLayout.CENTER);
        answers=new JPanel(new GridLayout(2,6,5,5)); answers.setOpaque(false); if(identify){for(String n:Fretboard.NOTES)answers.add(button(n,()->answer(n)));p.add(answers,BorderLayout.SOUTH);} showPanel(p); next();
        if(concert){timer=new Timer(1000,e->{if(--seconds<=0)finish();else updatePrompt();});timer.start();}
    }
    private void next(){ targetString=random.nextInt(6); targetFret=random.nextInt(Math.min(12,player.level()*3)+1); for(int s=0;s<6;s++)for(int f=0;f<=12;f++){JButton b=frets[s][f];boolean marked=identify&&s==targetString&&f==targetFret;b.setBackground(marked?GOLD:PANEL);b.setText(marked?"X":" ");b.setEnabled(!identify);} updatePrompt(); }
    private void updatePrompt(){prompt.setText((identify?"Welche Note ist markiert?":"Finde die Note "+Fretboard.note(targetString,targetFret))+"   |   "+(concert?(round+1)+"/10 · "+seconds+" s":"Training"));}
    private void answer(String note){if(!active)return; String expected=Fretboard.note(targetString,targetFret); boolean ok=note.equals(expected); player.attempts++;round++; if(ok){hits++;player.correct++;if(!concert){player.xp+=5;player.money+=5;}} feedback.setText(ok?"Richtig!":"Leider falsch. Richtig: "+expected);refresh();if(concert&&round>=10){finish();return;} if(!concert)save();next();}
    private void finish(){if(!active)return;active=false;if(timer!=null)timer.stop(); int pay=0; if(hits>=6){pay=player.reward(50*player.level()+hits*10);player.money+=pay;player.xp+=hits*10;player.fans+=hits*player.level();player.concerts++;} save(); JOptionPane.showMessageDialog(this,"Treffer: "+hits+"/10\nGage: CHF "+pay+(hits>=6?"\nKonzert erfolgreich!":"\nMindestens 6 Treffer erforderlich."));home();}
}
