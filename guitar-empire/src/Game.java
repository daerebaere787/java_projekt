import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Random;

public class Game extends JFrame {
    static final Color BG=new Color(15,18,26), PANEL=new Color(30,36,49), CARD=new Color(38,45,60), GOLD=new Color(248,184,73), TEXT=new Color(237,239,246), MUTED=new Color(166,177,196), GREEN=new Color(91,211,151);
    private final Random random=new Random();
    private Player player;
    private final JPanel body=new JPanel(new BorderLayout(12,12));
    private final JLabel stats=new JLabel(), feedback=new JLabel(" "), prompt=new JLabel(" "), score=new JLabel(" ");
    private final JProgressBar progress=new JProgressBar();
    private BoardView board;
    private JPanel answers;
    private boolean identify, active, free, waiting;
    private int venue=-1,round,hits,seconds,combo,maxFret,trainingRewards,lastEvent=-1;
    static final int TRAINING_CAP=12;   // belohnte Übungsantworten pro Runde (verhindert endloses XP-Farmen)
    private Question question; private Hype hype; private HypeMeter hypeMeter; private StageArt stage;
    private Timer timer, transition;
    public Game(){super("Guitar Empire | Road to Rockstar");
        try{player=SaveManager.load();}catch(Exception e){player=new Player();String hint="";try{hint="\nDie alte Datei wurde gesichert als: "+SaveManager.backupCorrupt().getFileName();}catch(Exception ignored){}JOptionPane.showMessageDialog(this,"Spielstand konnte nicht geladen werden."+hint);}
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);addWindowListener(new java.awt.event.WindowAdapter(){public void windowClosing(java.awt.event.WindowEvent e){if(save()||JOptionPane.showConfirmDialog(Game.this,"Der Spielstand konnte nicht gespeichert werden. Trotzdem beenden?","Beenden",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){GuitarSound.stop();dispose();}}});
        setMinimumSize(new Dimension(1024,780));setSize(1320,850);setLocationRelativeTo(null);
        JPanel root=new JPanel(new BorderLayout(20,18));root.setBackground(BG);root.setBorder(new EmptyBorder(20,20,20,20));setContentPane(root);
        JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);JPanel brand=column();JLabel title=label("GUITAR EMPIRE",32);title.setForeground(GOLD);brand.add(title);brand.add(label("ROAD TO ROCKSTAR  /  SEASON 01",12,MUTED));top.add(brand,BorderLayout.WEST);stats.setForeground(TEXT);stats.setFont(new Font("SansSerif",Font.BOLD,15));top.add(stats,BorderLayout.EAST);root.add(top,BorderLayout.NORTH);
        JPanel nav=column();nav.setPreferredSize(new Dimension(192,600));nav.add(label("DEIN STUDIO",12,MUTED));nav.add(Box.createVerticalStrut(14));nav(nav,"Übersicht",this::home);nav(nav,"Karriere & Konzerte",this::career);nav(nav,"Note finden",()->start(-1,false,false));nav(nav,"Note erkennen",()->start(-1,true,false));nav(nav,"Freies Griffbrett",()->start(-1,false,true));nav(nav,"Gitarrenshop",()->shop(false));nav(nav,"Inventar",()->shop(true));nav(nav,"Band & Studio",this::studio);nav(nav,"Diskografie",this::discography);nav(nav,"Management",this::management);nav(nav,"Band-Geschichte",this::branches);nav(nav,"Rhythmus",()->rhythm(false));nav(nav,"Akkorde & Skalen",this::theory);nav(nav,"Erfolge & Profil",this::profile);nav.add(Box.createVerticalGlue());JButton sound=button(player.sound?"Sound: AN":"Sound: AUS",null);sound.setAlignmentX(Component.LEFT_ALIGNMENT);sound.setBorder(new EmptyBorder(8,13,8,13));sound.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));sound.setHorizontalAlignment(SwingConstants.LEFT);sound.addActionListener(e->{player.sound=!player.sound;sound.setText(player.sound?"Sound: AN":"Sound: AUS");GuitarSound.enable(player.sound);save();});nav.add(sound);nav.add(Box.createVerticalStrut(6));nav(nav,"Speichern",()->{if(save())JOptionPane.showMessageDialog(this,"Spielstand gespeichert.");});JScrollPane navScroll=new JScrollPane(nav);navScroll.setBorder(null);navScroll.setOpaque(false);navScroll.getViewport().setOpaque(false);navScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);navScroll.setPreferredSize(new Dimension(205,600));root.add(navScroll,BorderLayout.WEST);body.setOpaque(false);root.add(body,BorderLayout.CENTER);GuitarSound.enable(player.sound);GuitarSound.warmup();home();
    }
    private JLabel label(String t,int size){return label(t,size,TEXT);}
    private JLabel label(String t,int size,Color c){JLabel l=new JLabel(t);l.setForeground(c);l.setFont(new Font("SansSerif",Font.BOLD,size));return l;}
    private JButton button(String t,Runnable action){JButton b=new JButton(t);b.setBackground(CARD);b.setForeground(TEXT);b.setFont(new Font("SansSerif",Font.BOLD,13));b.setFocusPainted(false);b.setBorder(new EmptyBorder(11,13,11,13));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));if(action!=null)b.addActionListener(e->action.run());return b;}
    private JButton primary(String t,Runnable r){JButton b=button(t,r);b.setBackground(GOLD);b.setForeground(BG);return b;}
    private void nav(JPanel p,String text,Runnable r){JButton b=button(text,r);b.setAlignmentX(Component.LEFT_ALIGNMENT);b.setBorder(new EmptyBorder(8,13,8,13));b.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));b.setHorizontalAlignment(SwingConstants.LEFT);p.add(b);p.add(Box.createVerticalStrut(6));}
    private JPanel column(){JPanel p=new JPanel(){@Override public Component add(Component c){if(c instanceof JComponent j)j.setAlignmentX(Component.LEFT_ALIGNMENT);return super.add(c);}@Override public Dimension getMaximumSize(){return new Dimension(Integer.MAX_VALUE,super.getMaximumSize().height);}};p.setOpaque(false);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));return p;}
    private JPanel card(){JPanel p=column();p.setOpaque(true);p.setBackground(PANEL);p.setBorder(new EmptyBorder(16,16,16,16));return p;}
    private void refresh(){stats.setText("CHF "+player.money+"     XP "+player.xp+"     LEVEL "+player.level()+"     FANS "+player.fans);}
    private boolean save(){try{SaveManager.save(player);return true;}catch(Exception e){JOptionPane.showMessageDialog(this,"Speichern fehlgeschlagen: "+e.getMessage());return false;}}
    private void clear(){if(timer!=null)timer.stop();if(transition!=null)transition.stop();active=false;waiting=false;GuitarSound.stop();GuitarSound.scene(0);body.removeAll();refresh();}
    private void showPanel(JPanel p){body.add(p,BorderLayout.CENTER);body.revalidate();body.repaint();}
    private JPanel page(String title,String subtitle){JPanel p=new JPanel(new BorderLayout(12,12));p.setOpaque(false);JPanel header=column();header.add(label(title,30));header.add(Box.createVerticalStrut(5));header.add(label(subtitle,14,MUTED));p.add(header,BorderLayout.NORTH);return p;}
    private JScrollPane scroll(JPanel p){JScrollPane s=new JScrollPane(p);s.setBorder(null);s.getViewport().setBackground(BG);s.getVerticalScrollBar().setUnitIncrement(18);s.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);return s;}
    private JProgressBar bar(int value,int max){JProgressBar b=new JProgressBar(0,Math.max(1,max));b.setValue(value);b.setStringPainted(true);b.setForeground(GOLD);b.setBackground(CARD);return b;}
    private JPanel metric(String name,String value){JPanel p=card();p.add(label(name,13,MUTED));p.add(Box.createVerticalStrut(8));p.add(label(value,25));return p;}
    private int nextVenue(){for(int i=0;i<Venue.ALL.length;i++)if(player.wins[i]==0&&!(i==1&&player.route==2)&&!(i==2&&player.route==1)&&!(i==5&&player.van))return i;return Venue.ALL.length-1;}
    private void home(){clear();JPanel page=page("Dein Rockstar-Dashboard","Trainiere, spiele Konzerte und baue dein Gitarrenimperium auf.");JPanel content=column();JPanel hero=card();hero.add(label("LEVEL "+player.level()+"  /  "+player.rank().toUpperCase(),15,GOLD));hero.add(Box.createVerticalStrut(10));hero.add(label(player.bandName+" / Deine Bühne wartet.",28));hero.add(new StageArt(nextVenue()));hero.add(Box.createVerticalStrut(10));int n=nextVenue();Venue v=Venue.ALL[n];hero.add(label((player.wins[9]>0?"Karriere abgeschlossen: spiele jede Bühne erneut":"Nächstes Ziel: "+v.name()),19));hero.add(label("XP: "+player.xp+" / "+v.xp()+"   •   Fans: "+player.fans+" / "+v.fans(),14,MUTED));hero.add(Box.createVerticalStrut(12));hero.add(bar(player.xp,v.xp()));hero.add(Box.createVerticalStrut(10));hero.add(primary("Zur Karriere",this::career));content.add(hero);content.add(Box.createVerticalStrut(14));JPanel metrics=new JPanel(new GridLayout(1,3,12,0));metrics.setOpaque(false);metrics.add(metric("KONZERTE",""+player.concerts));metrics.add(metric("TREFFERQUOTE",(player.attempts==0?0:100*player.correct/player.attempts)+" %"));metrics.add(metric("BESTE COMBO",""+player.bestCombo));content.add(metrics);content.add(Box.createVerticalStrut(14));JPanel gear=card();gear.add(label("DEINE AUSGERÜSTETE GITARRE",13,MUTED));gear.add(new GuitarArt(Gear.CATALOG[player.equipped]));gear.add(label(Gear.CATALOG[player.equipped].name()+"  |  +"+Gear.CATALOG[player.equipped].bonus()+" % Gage",19));content.add(gear);page.add(scroll(content));showPanel(page);}
    private void career(){clear();JPanel page=page("Karriere","Wähle deine Route: Clubszene oder Indie-Karriere. Nebenmissionen öffnen weitere Bühnen.");JPanel list=column();for(int i=0;i<Venue.ALL.length;i++){final int index=i;Venue v=Venue.ALL[i];boolean unlocked=player.unlocked(i)&&(player.wins[i]>0||Story.ready(player,i));JPanel row=new JPanel(new BorderLayout(16,8));row.setBackground(PANEL);row.setBorder(new EmptyBorder(15,16,15,16));JLabel number=label(String.format("%02d",i+1),30,unlocked?GOLD:MUTED);number.setPreferredSize(new Dimension(54,40));row.add(number,BorderLayout.WEST);JPanel detail=column();detail.add(label(v.name()+ (player.wins[i]>0?"  •  ABSOLVIERT":""),20));detail.add(label(Story.TITLES[i],15,GOLD));detail.add(label("<html><div style='width:420px'>"+Story.TEXT[i]+"</div></html>",13,MUTED));detail.add(label("Mission: "+Story.objective(i),13,Story.ready(player,i)?GREEN:GOLD));detail.add(label("CHF "+player.reward(v.pay())+" Basisgage  |  "+v.questions()+" Fragen  |  "+v.seconds()+" s  |  "+v.minimum()+" Treffer nötig",13));detail.add(label("Voraussetzungen: "+v.xp()+" XP, "+v.fans()+" Fans"+(i>0?", passende Vorgängerbühne absolviert":""),12,MUTED));row.add(detail);JButton b=unlocked?primary(player.wins[i]>0?"Erneut spielen":"Konzert starten",()->intro(index)):button("Gesperrt",null);b.setEnabled(unlocked);row.add(b,BorderLayout.EAST);list.add(row);list.add(Box.createVerticalStrut(10));}page.add(scroll(list));showPanel(page);}
    private void shop(boolean inventory){clear();JPanel page=page(inventory?"Dein Inventar":"Gitarrenshop",inventory?"Wähle deine Gitarre für den nächsten Auftritt.":"20 individuelle Gitarren • bessere Ausrüstung erhöht deine Konzertgage.");JPanel grid=new JPanel(new GridLayout(0,3,12,12));grid.setOpaque(false);for(int i=0;i<Gear.CATALOG.length;i++){final int index=i;Gear g=Gear.CATALOG[i];if(inventory&&!player.owned[i])continue;JPanel p=card();p.add(new GuitarArt(g));p.add(Box.createVerticalStrut(7));p.add(label(g.name(),19));JLabel desc=label("<html>"+g.description()+"</html>",12,MUTED);p.add(desc);p.add(Box.createVerticalStrut(9));p.add(label("+"+g.bonus()+" % Konzertgage",14,GREEN));p.add(label(player.owned[i]?"In deinem Besitz":"CHF "+g.price(),15,GOLD));p.add(Box.createVerticalStrut(10));JButton b=primary(player.equipped==i?"Ausgerüstet":player.owned[i]?"Ausrüsten":"Kaufen",()->{if(player.owned[index])player.equipped=index;else if(!player.buy(index)){JOptionPane.showMessageDialog(this,"Du hast nicht genug Geld.");return;}save();shop(inventory);});b.setEnabled(player.equipped!=i);p.add(b);grid.add(p);}JPanel wrapper=new JPanel(new BorderLayout());wrapper.setOpaque(false);wrapper.add(grid,BorderLayout.NORTH);page.add(scroll(wrapper));showPanel(page);}
    private void start(int gig,boolean recognition,boolean practice){
        clear();GuitarSound.scene(gig>=0?3+gig:1);
        venue=gig;identify=recognition;free=practice;active=true;round=hits=combo=0;trainingRewards=0;question=null;
        maxFret=venue>=0?Venue.ALL[venue].maxFret():12;
        seconds=venue>=0?Venue.ALL[venue].seconds()+player.pedal*5+player.bonusSeconds():0;
        hype=new Hype(player.band[0],0);
        JPanel page=page(free?"Freies Griffbrett":venue>=0?Venue.ALL[venue].name():identify?"Note erkennen":"Note finden",
            free?"Erkunde alle Töne. Klicke auf eine Position, um den Sound zu hören.":venue>=0?"Treffer und Combos heizen das Publikum an. Fehler und Zögern kühlen es ab.":"Internationale Notennamen: B entspricht H. # bezeichnet einen Halbton höher.");
        JPanel game=column();
        stage=venue>=0?new StageArt(venue):null;if(stage!=null)game.add(stage);
        prompt.setFont(new Font("SansSerif",Font.BOLD,26));prompt.setForeground(GOLD);score.setForeground(MUTED);feedback.setForeground(TEXT);feedback.setText(" ");
        game.add(prompt);game.add(Box.createVerticalStrut(8));game.add(score);game.add(feedback);game.add(Box.createVerticalStrut(10));
        hypeMeter=new HypeMeter();hypeMeter.setVisible(venue>=0);game.add(hypeMeter);game.add(Box.createVerticalStrut(8));
        progress.setMaximum(venue>=0?Venue.ALL[venue].questions():100);progress.setValue(0);progress.setForeground(GOLD);progress.setBackground(CARD);progress.setBorderPainted(false);progress.setVisible(venue>=0);game.add(progress);
        board=new BoardView(this::clicked);board.setMaximumSize(new Dimension(Integer.MAX_VALUE,230));game.add(board);
        answers=new JPanel(new GridLayout(2,6,6,6));answers.setOpaque(false);for(String note:Fretboard.NOTES)answers.add(button(note,()->answer(note,-1,-1)));answers.setVisible(false);game.add(answers);
        if(free){
            JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT));controls.setOpaque(false);
            for(int f:new int[]{12,24})controls.add(button(f+" Bünde",()->{maxFret=f;board.configure(f,true,-1,-1);}));
            game.add(controls);board.configure(maxFret,true,-1,-1);prompt.setText("Spiele eine Note");score.setText("Standardstimmung E A D G B E");
        }else next();
        page.add(game);showPanel(page);
        if(venue>=0){timer=new Timer(1000,e->{if(--seconds<=0)finish();else{hype.tick();syncHype();updatePrompt();}});timer.start();}
    }
    private void clicked(int s,int f){
        if(!active||waiting)return;
        if(player.sound)GuitarSound.play(Fretboard.midi(s,f));
        if(free){board.select(s,f,true);prompt.setText(Fretboard.note(s,f)+"  •  Saite "+Fretboard.STRINGS[s]+"  •  Bund "+f);feedback.setText(String.format(java.util.Locale.ROOT,"%.2f Hz",440*Math.pow(2,(Fretboard.midi(s,f)-69)/12.0)));}
        else if(question!=null&&!question.needsButtons())answer(Fretboard.note(s,f),s,f);
    }
    private void syncHype(){if(hype==null)return;if(hypeMeter!=null)hypeMeter.setValue(hype.value());if(stage!=null)stage.setHype(hype.value());}
    private void next(){
        question=venue>=0?Question.forRound(random,venue,round,maxFret):Question.make(random,identify?Question.Kind.IDENTIFY:Question.Kind.FIND,0,maxFret);
        boolean mark=question.marksBoard();
        board.configure(maxFret,false,mark?question.string:-1,mark?question.fret:-1);
        answers.setVisible(question.needsButtons());waiting=false;updatePrompt();
    }
    private void updatePrompt(){
        prompt.setText(question==null?" ":question.prompt);
        String head=venue>=0?"Frage "+Math.min(round+1,Venue.ALL[venue].questions())+" / "+Venue.ALL[venue].questions()+"   •   "+seconds+" s":"Training"+(free?"":"   •   Übungsbonus "+trainingRewards+"/"+TRAINING_CAP);
        score.setText(head+"   •   Treffer "+hits+" / "+round+"   •   Combo "+combo);
    }
    private void answer(String note,int s,int f){
        if(!active||waiting||free||question==null)return;
        waiting=true;
        boolean ok=question.accepts(note,s);
        player.attempts++;round++;
        String extra="";
        if(ok){
            hits++;player.correct++;combo++;player.bestCombo=Math.max(player.bestCombo,combo);
            if(venue>=0)hype.correct(combo);
            else if(trainingRewards<TRAINING_CAP){player.xp+=5;player.money+=5;if(++trainingRewards==TRAINING_CAP)extra="  •  Übungsbonus dieser Runde aufgebraucht";}
        }else{combo=0;if(venue>=0)hype.wrong();}
        if(s>=0)board.select(s,f,ok);else if(player.sound)GuitarSound.play(Fretboard.midi(question.string,question.fret));
        feedback.setForeground(ok?GREEN:new Color(250,128,128));
        feedback.setText(ok?"Richtig!  •  Combo "+combo+extra:"Falsch – "+question.solution(maxFret));
        syncHype();progress.setValue(round);refresh();if(venue<0)save();
        if(venue>=0&&round>=Venue.ALL[venue].questions()){if(timer!=null)timer.stop();transition=new Timer(350,e->finish());transition.setRepeats(false);transition.start();return;}
        transition=new Timer(650,e->{if(active)next();});transition.setRepeats(false);transition.start();
    }
    private void finish(){
        if(!active||venue<0)return;
        active=false;if(timer!=null)timer.stop();if(transition!=null)transition.stop();
        Venue v=Venue.ALL[venue];boolean success=hits>=v.minimum();
        int peak=hype.peak(),bonus=Hype.bonusPercent(peak),pay=0,xp=0,fans=0;boolean perfect=false;
        if(success){
            int mates=(int)java.util.stream.IntStream.range(0,3).filter(i->player.band[i]).count();
            pay=player.reward(v.pay()+hits*10+20*mates)*(100+bonus)/100;
            xp=hits*10;
            fans=hits*(venue+2)*player.fanPercent()/100*(100+bonus)/100;
            player.money+=pay;player.xp+=xp;player.fans+=fans;player.concerts++;player.wins[venue]++;
            if(player.wins[venue]==1)player.events++;
            perfect=hits==v.questions();if(perfect)player.perfect++;
        }
        player.bestHype=Math.max(player.bestHype,peak);
        save();clear();
        JPanel page=page(success?"Konzert erfolgreich!":"Konzert nicht bestanden",v.name());
        JPanel result=card();
        result.add(label(hits+" / "+v.questions()+" Treffer",36,success?GREEN:TEXT));
        result.add(label("Höchste Stimmung: "+Hype.tierName(peak)+(success&&bonus>0?"  (+"+bonus+" % Gage und Fans)":""),17,GOLD));
        if(perfect)result.add(label("PERFEKTER ABEND: kein einziger Fehler!",17,GREEN));
        result.add(Box.createVerticalStrut(12));
        result.add(label("Gage: CHF "+pay,23));result.add(label("Erfahrung: +"+xp+" XP",20));result.add(label("Neue Fans: +"+fans,20));
        result.add(Box.createVerticalStrut(15));
        StageArt art=new StageArt(venue);art.setHype(peak);result.add(art);
        Press.Review rv=Press.review(player.bandName,v,hits,v.questions(),peak);
        result.add(Box.createVerticalStrut(10));result.add(label(rv.headline(),18,GOLD));
        result.add(label("<html><div style='width:640px'>"+rv.quote()+"</div></html>",14,MUTED));
        result.add(Box.createVerticalStrut(8));
        result.add(label(success?(venue==9?"Alex: Wir haben es geschafft!":"Alex: Das nächste Kapitel wartet auf uns."):"Du brauchst mindestens "+v.minimum()+" richtige Antworten.",16,MUTED));
        if(success&&player.wins[venue]==1)result.add(primary("Backstage: neue Entscheidung",()->event()));
        result.add(Box.createVerticalStrut(15));result.add(primary("Zur Karriere",this::career));
        page.add(result,BorderLayout.CENTER);showPanel(page);
    }
    private void intro(int i){clear();JPanel p=page("Kapitel "+(i+1)+" / "+Story.TITLES[i],Venue.ALL[i].name());JPanel c=card();c.add(new StageArt(i));c.add(Box.createVerticalStrut(15));c.add(label("<html><div style='width:600px'>"+Story.TEXT[i]+"</div></html>",22));c.add(Box.createVerticalStrut(18));c.add(primary("Auf die Bühne",()->start(i,false,false)));p.add(c);showPanel(p);}
    private void event(){
        clear();lastEvent=Backstage.pick(random,lastEvent);Backstage.Event e=Backstage.ALL[lastEvent];
        JPanel p=page("Backstage: "+e.title(),"Eine Entscheidung nach dem Auftritt.");JPanel c=card();
        c.add(label(e.text(),20));c.add(Box.createVerticalStrut(15));
        for(Backstage.Choice ch:new Backstage.Choice[]{e.a(),e.b()}){
            JButton b=ch==e.a()?primary(ch.label(),null):button(ch.label(),null);
            b.setEnabled(player.money>=ch.minMoney());
            b.addActionListener(x->{String outcome=ch.apply().apply(player,random);save();eventResult(e.title(),outcome);});
            c.add(b);c.add(Box.createVerticalStrut(10));
        }
        p.add(c);showPanel(p);
    }
    private void eventResult(String title,String outcome){
        clear();JPanel p=page("Backstage: "+title,"So ist es ausgegangen.");JPanel c=card();
        c.add(label("<html><div style='width:560px'>"+outcome+"</div></html>",22,GREEN));c.add(Box.createVerticalStrut(18));
        c.add(primary("Zur Karriere",this::career));p.add(c);showPanel(p);
    }
    private void action(JPanel c,String title,String description,String btn,boolean enabled,Runnable r){JPanel row=card();row.add(label(title,20,GOLD));row.add(label("<html>"+description+"</html>",14));row.add(Box.createVerticalStrut(8));JButton b=primary(btn,r);b.setEnabled(enabled);row.add(b);c.add(row);c.add(Box.createVerticalStrut(10));}
    private boolean spend(int cost){if(player.money<cost){JOptionPane.showMessageDialog(this,"Nicht genug Geld.");return false;}player.money-=cost;return true;}
    private void studio(){
        clear();GuitarSound.scene(2);
        JPanel p=page("Band & Studio","Baue deine Crew auf und veröffentliche eigene Musik.");JPanel c=column();
        String[] names={"Mia / Bass","Sam / Schlagzeug","Jules / Gesang"};
        String[] perks={"Perk Groove-Fundament: Fehler kosten nur halb so viel Publikumsstimmung.","Perk Taktgeber: 8 Sekunden mehr Zeit in jedem Konzert.","Perk Stimme: 25 % mehr Fans pro Konzert."};
        int[] costs={100,250,700};
        for(int i=0;i<3;i++){final int k=i;action(c,names[i],"Bringt CHF 20 zusätzliche Basisgage pro Konzert. "+perks[i],player.band[i]?"In der Band":"Einstellen • CHF "+costs[i],!player.band[i],()->{if(spend(costs[k])){player.band[k]=true;player.fans+=10;save();studio();}});}
        action(c,"Songwriting / "+player.songs+" Songs","Spiele eine Rhythmus-Session mit mindestens sechs Treffern, um einen Song aufzunehmen. Er bekommt einen Titel und Sterne in der Diskografie.","Ins Studio",true,()->rhythm(true));
        action(c,"Albumproduktion / "+player.albums+" Alben","Benötigt drei noch nicht verwendete Songs und CHF 200. Belohnung: 100 Fans und 100 XP, dazu Bonusfans für gute Songs und einen Chartplatz.","Album veröffentlichen",player.songs>=3*(player.albums+1),()->{
            if(spend(200)){
                double avg=player.albumAverageStars(player.albums);String title=Songbook.albumTitle(random);int chart=Songbook.chartPosition(avg,player.fans);
                int gain=100+(int)Math.round(avg*10);
                player.addAlbum(title,chart);player.fans+=gain;player.xp+=100;save();studio();
                JOptionPane.showMessageDialog(this,"„"+title+"“ erscheint und steigt auf Platz "+chart+" der Charts. +"+gain+" Fans.");
            }});
        p.add(scroll(c));showPanel(p);
    }
    private void discography(){
        clear();GuitarSound.scene(2);player.syncDisco();
        JPanel p=page("Diskografie","Deine Songs und Alben. Die Sterne kommen aus deiner Studio-Wertung.");JPanel c=column();
        if(player.songs==0)c.add(label("Noch keine Songs. Nimm im Studio deinen ersten auf.",16,MUTED));
        for(int a=0;a<player.albums;a++){
            JPanel row=new JPanel(new BorderLayout(16,0));row.setBackground(PANEL);row.setBorder(new EmptyBorder(14,14,14,14));
            JPanel coverBox=new JPanel(new BorderLayout());coverBox.setOpaque(false);coverBox.add(new CoverArt(player.albumTitles.get(a),120),BorderLayout.NORTH);row.add(coverBox,BorderLayout.WEST);
            JPanel info=column();info.add(label(player.albumTitles.get(a),22));
            info.add(label("Chartplatz "+player.albumCharts.get(a),14,GOLD));info.add(Box.createVerticalStrut(6));
            for(int i=a*3;i<a*3+3&&i<player.songs;i++)info.add(label((i-a*3+1)+".  "+player.songTitles.get(i)+"   "+Songbook.starText(player.songScores.get(i)),14,TEXT));
            row.add(info);row.setMaximumSize(new Dimension(Integer.MAX_VALUE,row.getPreferredSize().height));c.add(row);c.add(Box.createVerticalStrut(10));
        }
        int open=player.songs-player.albums*3;
        if(open>0){
            JPanel box=card();box.add(label("Unveröffentlicht ("+open+" / 3 für das nächste Album)",18,GOLD));box.add(Box.createVerticalStrut(6));
            for(int i=player.albums*3;i<player.songs;i++)box.add(label(player.songTitles.get(i)+"   "+Songbook.starText(player.songScores.get(i)),14,TEXT));
            c.add(box);
        }
        p.add(scroll(c));showPanel(p);
    }
    private void branches(){clear();JPanel p=page("Band-Geschichte","Deine Entscheidungen verändern den Weg zur grossen Bühne.");JPanel c=column();c.add(new StageArt(Math.min(9,nextVenue())));c.add(label("Nora: Wohin soll eure Musik euch führen?",22,GOLD));if(player.route==0){action(c,"Underground / Clubszene","Mia kennt einen Clubbesitzer. Nehmt den direkten Weg über die Clubs; die Open-Mic-Bühne kann später nachgeholt werden.","Clubszene wählen",player.wins[0]>0,()->{player.route=1;player.money+=100;save();branches();});action(c,"Indie / eigene Musik","Alex will eine unabhängige Band. Mit einem eigenen Song könnt ihr direkt ins Open Mic; die Street Stage bleibt freiwillig.","Indie wählen",player.wins[0]>0,()->{player.route=2;player.fans+=20;save();branches();});}else{c.add(label(player.route==1?"Dein Weg: Underground":"Dein Weg: Indie",20,GREEN));}
        action(c,"Rivalen: Neon Wolves","Die Rivalen fordern euch zu einem Rhythmus-Duell heraus. 75 % Treffer bringen CHF 180 und 35 Fans.",player.duel?"Duell gewonnen":"Duell annehmen",!player.duel&&player.wins[0]>0,()->sideRhythm(false));
        action(c,"Radio-Session","Nora hat einen Termin organisiert. Bestehe eine Rhythmus-Session für 60 Fans und 80 XP.",player.radio?"Ausgestrahlt":"Live ins Radio",!player.radio&&player.songs>0,()->sideRhythm(true));
        action(c,"Die kaputte Tour-Van","Sam braucht Hilfe. Reparatur kostet CHF 120, bringt 45 Fans und öffnet eine alternative Tourroute.",player.van?"Van repariert":"Reparieren",!player.van&&player.wins[3]>0,()->{if(spend(120)){player.van=true;player.fans+=45;save();branches();}});
        c.add(primary("Zur Bühnenkarte",this::career));p.add(scroll(c));showPanel(p);}
    private void sideRhythm(boolean radio){clear();GuitarSound.scene(-1);JPanel p=page(radio?"Radio live":"Battle: Neon Wolves","Wähle einen Rhythmus und erreiche mindestens 75 %.");RhythmView r=new RhythmView(false,player.sound,result->{if(result>player.rhythmBest)player.rhythmBest=result;if(result>=6){if(radio&&!player.radio){player.radio=true;player.fans+=60;player.xp+=80;}else if(!radio&&!player.duel){player.duel=true;player.money+=180;player.fans+=35;}}save();refresh();});p.add(r);showPanel(p);}
    private void management(){clear();JPanel p=page("Management","Verträge, Technik und Tourneen");JPanel c=column();action(c,"Plattenvertrag","Sponsor: +10 % Gage. Unabhängig: einmalig +75 Fans.",player.contract==0?"Vertrag wählen":"Vertrag abgeschlossen",player.contract==0,()->{Object[] options={"Sponsor","Unabhängig"};int n=JOptionPane.showOptionDialog(this,"Welchen Weg wählt deine Band?","Vertrag",0,1,null,options,options[0]);if(n>=0){player.contract=n+1;if(n==1)player.fans+=75;save();management();}});action(c,"Verstärker / Stufe "+player.amp,"Jede Stufe erhöht die Gage um 10 %. Preis CHF "+(250*(player.amp+1)),"Upgrade kaufen",player.amp<3,()->{if(spend(250*(player.amp+1))){player.amp++;save();management();}});action(c,"Effektpedal / Stufe "+player.pedal,"Jede Stufe bringt fünf zusätzliche Sekunden pro Konzert. Preis CHF "+(150*(player.pedal+1)),"Upgrade kaufen",player.pedal<3,()->{if(spend(150*(player.pedal+1))){player.pedal++;save();management();}});action(c,"Tournee / "+player.tours+" organisiert","Reisekosten CHF 400. Ticketvorverkauf CHF 550, +60 Fans, +60 XP.","Tournee buchen",player.wins[5]>0&&player.tours==0,()->{if(spend(400)){player.tours++;player.money+=550;player.fans+=60;player.xp+=60;save();management();}});p.add(scroll(c));showPanel(p);}
    private void profile(){
        clear();JPanel p=page("Profil & Erfolge","Deine Geschichte in Zahlen");JPanel c=column();
        action(c,player.name+" / "+player.bandName,"Level "+player.level()+" • "+player.fans+" Fans • "+player.songs+" Songs","Namen ändern",true,()->{
            String n=JOptionPane.showInputDialog(this,"Spielername",player.name);if(n==null)return;
            String b=JOptionPane.showInputDialog(this,"Bandname",player.bandName);
            if(!n.isBlank())player.name=n.strip().substring(0,Math.min(30,n.strip().length()));
            if(b!=null&&!b.isBlank())player.bandName=b.strip().substring(0,Math.min(30,b.strip().length()));
            save();profile();});
        Object[][] ach={
            {"Erster Gig",player.concerts>0,"Spiele ein Konzert."},
            {"Combo King",player.bestCombo>=10,"Beste Combo: "+player.bestCombo+" / 10"},
            {"Studio Artist",player.songs>0,"Nimm einen Song auf."},
            {"Gold Album",player.albums>0,"Veröffentliche ein Album."},
            {"Perfekter Abend",player.perfect>0,"Spiele ein Konzert ohne Fehler. Bisher: "+player.perfect},
            {"Ekstase",player.bestHype>=90,"Bringe das Publikum auf Stimmung 90. Bestwert: "+player.bestHype},
            {"Volle Besetzung",player.fullBand(),"Stelle Mia, Sam und Jules ein."},
            {"Plattensammler",player.songs>=6,"Nimm sechs Songs auf: "+player.songs+" / 6"},
            {"Gitarrensammler",player.ownedCount()>=10,"Besitze zehn Gitarren: "+player.ownedCount()+" / 10"},
            {"Taktgefühl",player.rhythmBest>=8,"Erreiche 8 / 8 im Rhythmus. Bestwert: "+player.rhythmBest},
            {"World Star",player.wins[8]>0,"Gewinne die World Tour."},
            {"Empire Legend",player.wins[9]>0,"Gewinne im Empire Stadium."}};
        int got=0;for(Object[] a:ach)if((boolean)a[1])got++;
        c.add(label(got+" von "+ach.length+" Erfolgen",16,GOLD));c.add(Box.createVerticalStrut(8));
        for(Object[] a:ach){boolean e=(boolean)a[1];JPanel card=card();card.add(label((e?"★  ":"◇  ")+a[0],20,e?GOLD:MUTED));card.add(label((String)a[2],12,MUTED));c.add(card);c.add(Box.createVerticalStrut(8));}
        c.add(label("Rhythmus-Highscore: "+player.rhythmBest+" / 8",18));c.add(label(GuitarSound.status(),13,MUTED));
        p.add(scroll(c));showPanel(p);
    }
    private void rhythm(boolean recording){
        clear();GuitarSound.scene(recording?2:1);
        JPanel p=page(recording?"Studio / Aufnahme":"Rhythmus-Challenge","Wähle Tempo und Notenwert. Nach vier Metronomschlägen beginnt die Session.");
        RhythmView[] holder=new RhythmView[1];
        holder[0]=new RhythmView(recording,player.sound,result->{
            if(result>player.rhythmBest)player.rhythmBest=result;
            if(recording&&result>=6){String title=Songbook.songTitle(random);player.addSong(title,result);player.xp+=30;player.fans+=5;holder[0].announce("„"+title+"“ "+Songbook.starText(result));}
            save();refresh();});
        p.add(holder[0]);showPanel(p);
    }
    private void theory(){
        clear();GuitarSound.scene(1);
        JPanel p=page("Akkorde & Tonleitern","Wähle alle richtigen Töne. Danach leuchten sie auf dem Griffbrett. Klicke aufs Griffbrett zum Anhören.");JPanel c=card();
        String[] names={"C-Dur Akkord","A-Moll Akkord","G-Dur Akkord","C-Dur Tonleiter","A-Moll Pentatonik","E-Moll Pentatonik"};
        String[][] notes={{"C","E","G"},{"A","C","E"},{"G","B","D"},{"C","D","E","F","G","A","B"},{"A","C","D","E","G"},{"E","G","A","B","D"}};
        JComboBox<String> select=new JComboBox<>(names);select.setMaximumSize(new Dimension(360,34));c.add(select);c.add(Box.createVerticalStrut(8));
        JPanel grid=new JPanel(new GridLayout(2,6,6,6));JToggleButton[] buttons=new JToggleButton[12];
        grid.setOpaque(false);grid.setMaximumSize(new Dimension(Integer.MAX_VALUE,96));
        for(int i=0;i<12;i++){JToggleButton b=new JToggleButton(Fretboard.NOTES[i]);b.setContentAreaFilled(false);b.setOpaque(true);b.setBackground(CARD);b.setForeground(TEXT);b.setFocusPainted(false);b.setFont(new Font("SansSerif",Font.BOLD,13));b.setBorder(new EmptyBorder(8,0,8,0));b.addItemListener(e->{boolean on=b.isSelected();b.setBackground(on?GOLD:CARD);b.setForeground(on?BG:TEXT);});buttons[i]=b;grid.add(b);}
        c.add(grid);c.add(Box.createVerticalStrut(8));
        JLabel result=label(" ",16);
        BoardView tb=new BoardView((a,b)->{if(player.sound)GuitarSound.play(Fretboard.midi(a,b));});tb.configure(12,false,-1,-1);
        select.addActionListener(e->{for(JToggleButton b:buttons)b.setSelected(false);result.setText(" ");tb.highlight(java.util.Set.of());});
        c.add(primary("Antwort prüfen",()->{
            java.util.Set<String> chosen=new java.util.HashSet<>();for(JToggleButton b:buttons)if(b.isSelected())chosen.add(b.getText());
            java.util.Set<String> expected=java.util.Set.of(notes[select.getSelectedIndex()]);
            boolean ok=chosen.equals(expected);result.setForeground(ok?GREEN:GOLD);
            result.setText(ok?"Richtig! Die Töne leuchten auf dem Griffbrett.":"Lösung: "+String.join(" • ",notes[select.getSelectedIndex()]));
            tb.highlight(expected);}));
        c.add(result);c.add(tb);p.add(c);showPanel(p);
    }
}
