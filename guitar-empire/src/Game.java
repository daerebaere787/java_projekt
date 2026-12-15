import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Random;

public class Game extends JFrame {
    static final Color BG=new Color(12,16,26), PANEL=new Color(24,33,48), CARD=new Color(39,53,72), GOLD=new Color(255,192,91), TEXT=new Color(237,239,246), MUTED=new Color(166,177,196), GREEN=new Color(91,211,151);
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
    private Timer timer, transition, playback;
    private String shopFilter="Alle"; private boolean affordableOnly; private int trainingFret=12; private int lastVenue=-1;
    public Game(){super("Guitar Empire | Road to Rockstar");
        try{player=SaveManager.load();}catch(Exception e){player=new Player();String hint="";try{hint="\nDie alte Datei wurde gesichert als: "+SaveManager.backupCorrupt().getFileName();}catch(Exception ignored){}JOptionPane.showMessageDialog(this,"Spielstand konnte nicht geladen werden."+hint);}
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);addWindowListener(new java.awt.event.WindowAdapter(){public void windowClosing(java.awt.event.WindowEvent e){if(save()||JOptionPane.showConfirmDialog(Game.this,"Der Spielstand konnte nicht gespeichert werden. Trotzdem beenden?","Beenden",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){GuitarSound.stop();dispose();}}});
        setMinimumSize(new Dimension(1000,720));setSize(1320,850);setLocationRelativeTo(null);
        JPanel root=new Theme.Shell(new BorderLayout(18,14));root.setBackground(BG);root.setBorder(new EmptyBorder(20,20,20,20));setContentPane(root);
        JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);JPanel brand=column();JLabel title=label("GUITAR EMPIRE",32);title.setForeground(GOLD);brand.add(title);brand.add(label("BACKSTAGE CITY  /  SEASON 06",12,MUTED));top.add(brand,BorderLayout.WEST);stats.setForeground(TEXT);stats.setFont(new Font("SansSerif",Font.BOLD,15));top.add(stats,BorderLayout.EAST);root.add(top,BorderLayout.NORTH);
        JPanel nav=column();nav.setPreferredSize(new Dimension(192,600));nav.add(label("DEIN STUDIO",12,MUTED));nav.add(Box.createVerticalStrut(14));nav(nav,"Übersicht",this::home);nav(nav,"Stadt & Aufträge",this::city);nav(nav,"Karriere & Konzerte",this::career);nav(nav,"Note finden",()->start(-1,false,false));nav(nav,"Note erkennen",()->start(-1,true,false));nav(nav,"Freies Griffbrett",()->start(-1,false,true));nav(nav,"Gitarrenshop",()->shop(false));nav(nav,"Inventar",()->shop(true));nav(nav,"Band & Studio",this::studio);nav(nav,"Diskografie",this::discography);nav(nav,"Management",this::management);nav(nav,"Band-Geschichte",this::branches);nav(nav,"Rhythmus",()->rhythm(false));nav(nav,"Riff-Memory",this::riff);nav(nav,"Akkorde & Skalen",this::theory);nav(nav,"Erfolge & Profil",this::profile);nav(nav,"Audio & Timing",this::settings);nav.add(Box.createVerticalGlue());JButton sound=button(player.sound?"Sound: AN":"Sound: AUS",null);sound.setAlignmentX(Component.LEFT_ALIGNMENT);sound.setBorder(new EmptyBorder(8,13,8,13));sound.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));sound.setHorizontalAlignment(SwingConstants.LEFT);sound.addActionListener(e->{player.sound=!player.sound;sound.setText(player.sound?"Sound: AN":"Sound: AUS");GuitarSound.enable(player.sound);save();});nav.add(sound);nav.add(Box.createVerticalStrut(6));nav(nav,"Speichern",()->{if(save())JOptionPane.showMessageDialog(this,"Spielstand gespeichert.");});JScrollPane navScroll=new JScrollPane(nav);navScroll.setBorder(null);navScroll.setOpaque(false);navScroll.getViewport().setOpaque(false);navScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);navScroll.setPreferredSize(new Dimension(205,600));root.add(navScroll,BorderLayout.WEST);body.setOpaque(false);root.add(body,BorderLayout.CENTER);GuitarSound.enable(player.sound);GuitarSound.volume(player.musicVolume,player.guitarVolume);GuitarSound.tone(GuitarSound.gearTone(Gear.CATALOG[player.equipped]));GuitarSound.warmup();home();
    }
    private JLabel label(String t,int size){return label(t,size,TEXT);}
    private JLabel label(String t,int size,Color c){JLabel l=new JLabel(t);l.setForeground(c);l.setFont(new Font("SansSerif",Font.BOLD,size));return l;}
    private JButton button(String t,Runnable action){JButton b=new Theme.Button(t);b.setBackground(CARD);b.setForeground(TEXT);b.setFont(new Font("SansSerif",Font.BOLD,13));b.setFocusPainted(false);b.setBorder(new EmptyBorder(11,13,11,13));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));if(action!=null)b.addActionListener(e->action.run());return b;}
    private JButton primary(String t,Runnable r){JButton b=button(t,r);b.setBackground(GOLD);b.setForeground(BG);return b;}
    private void nav(JPanel p,String text,Runnable r){JButton b=button(text,r);b.setAlignmentX(Component.LEFT_ALIGNMENT);b.setBorder(new EmptyBorder(6,13,6,13));b.setMaximumSize(new Dimension(Integer.MAX_VALUE,34));b.setHorizontalAlignment(SwingConstants.LEFT);p.add(b);p.add(Box.createVerticalStrut(4));}
    private JPanel column(){JPanel p=new JPanel(){@Override public Component add(Component c){if(c instanceof JComponent j)j.setAlignmentX(Component.LEFT_ALIGNMENT);return super.add(c);}@Override public Dimension getMaximumSize(){return new Dimension(Integer.MAX_VALUE,super.getMaximumSize().height);}};p.setOpaque(false);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));return p;}
    private JPanel card(){JPanel p=column();p.setOpaque(true);p.setBackground(PANEL);p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(56,71,92)),new EmptyBorder(15,15,15,15)));return p;}
    private void refresh(){stats.setText("<html><span style='color:#ffc05b'>CHF "+player.money+"</span> &nbsp; | &nbsp; XP "+player.xp+" &nbsp; | &nbsp; LVL "+player.level()+" &nbsp; | &nbsp; FANS "+player.fans+"</html>");}
    private boolean save(){try{SaveManager.save(player);return true;}catch(Exception e){JOptionPane.showMessageDialog(this,"Speichern fehlgeschlagen: "+e.getMessage());return false;}}
    private void clear(){if(playback!=null)playback.stop();if(timer!=null)timer.stop();if(transition!=null)transition.stop();active=false;waiting=false;GuitarSound.stop();GuitarSound.scene(0);body.removeAll();GuitarSound.tone(GuitarSound.gearTone(Gear.CATALOG[player.equipped]));refresh();}
    private void showPanel(JPanel p){body.add(p,BorderLayout.CENTER);body.revalidate();body.repaint();}
    private JPanel page(String title,String subtitle){JPanel p=new JPanel(new BorderLayout(12,12));p.setOpaque(false);JPanel header=column();header.add(label(title,32));header.add(Box.createVerticalStrut(5));JLabel sub=label(subtitle,14,MUTED);sub.setToolTipText(subtitle);header.add(sub);p.add(header,BorderLayout.NORTH);return p;}
    private JScrollPane scroll(JPanel p){Theme.ScrollContent content=new Theme.ScrollContent();content.add(p,BorderLayout.CENTER);JScrollPane s=new JScrollPane(content);s.setBorder(null);s.getViewport().setBackground(BG);s.getVerticalScrollBar().setUnitIncrement(25);s.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);return s;}
    private JProgressBar bar(int value,int max){JProgressBar b=new JProgressBar(0,Math.max(1,max));b.setValue(value);b.setStringPainted(true);b.setForeground(GOLD);b.setBackground(CARD);return b;}
    private JPanel metric(String name,String value){JPanel p=card();p.add(label(name,13,MUTED));p.add(Box.createVerticalStrut(8));p.add(label(value,25));return p;}
    private int nextVenue(){for(int i=0;i<Venue.ALL.length;i++)if(player.wins[i]==0&&player.unlocked(i)&&Story.ready(player,i))return i;for(int i=0;i<Venue.ALL.length;i++)if(player.wins[i]==0&&!(i==1&&player.route==2)&&!(i==2&&player.route==1)&&!(i==5&&player.van))return i;return Venue.ALL.length-1;}
    private void home(){clear();JPanel page=page("Dein Imperium", "DAY "+player.world.day+"   /   "+player.world.identityName()+"   /   "+player.rank());JPanel content=column();JPanel hero=card();hero.add(label("LIVE FROM BACKSTAGE CITY   •   SEASON 06",13,GOLD));hero.add(label(player.bandName,31));hero.add(new StageArt(nextVenue()));int n=nextVenue();Venue v=Venue.ALL[n];hero.add(label(player.wins[9]>0?"LEGENDENSTATUS / Deine Geschichte geht weiter":"Nächstes Hauptziel: "+v.name(),19));hero.add(label("XP "+player.xp+" / "+v.xp()+"   •   Fans "+player.fans+" / "+v.fans()+"   •   "+Story.objective(n),13,MUTED));JProgressBar target=bar(v.xp()==0?1:player.xp,v.xp());target.setString(player.xp>=v.xp()?"XP-ZIEL ERREICHT":player.xp+" / "+v.xp()+" XP");hero.add(target);JPanel links=new JPanel(new GridLayout(1,3,8,0));links.setOpaque(false);links.add(primary("In die Stadt",this::city));links.add(button("Hauptgeschichte",this::career));links.add(button("Ins Studio",this::studio));hero.add(Box.createVerticalStrut(10));hero.add(links);content.add(hero);content.add(Box.createVerticalStrut(12));JPanel metrics=new JPanel(new GridLayout(1,4,8,0));metrics.setOpaque(false);metrics.add(metric("ENERGIE",player.world.energy+" %"));metrics.add(metric("BANDKLIMA",player.world.trust+" %"));metrics.add(metric("RUFMETER",""+player.world.reputation));metrics.add(metric("KONZERTE",""+player.concerts));content.add(metrics);content.add(Box.createVerticalStrut(12));JPanel lower=new JPanel(new GridLayout(1,2,10,0));lower.setOpaque(false);JPanel gear=card();gear.add(label("DEIN INSTRUMENT",13,GOLD));gear.add(new GuitarArt(Gear.CATALOG[player.equipped]));gear.add(label(Gear.CATALOG[player.equipped].name(),17));gear.add(button("Inventar",()->shop(true)));lower.add(gear);JPanel news=card();news.add(label("NACHRICHTEN / BAND",13,GOLD));news.add(label(player.world.pending>0?"Neue Crew-Entscheidung!":"Nora: Es gibt neue Aufträge.",19));news.add(label("<html><div style='width:300px'>Entdecke Stadt-Aufträge, investiere in deine Band oder nimm eigene Musik auf. Deine Entscheidungen verändern euren Weg.</div></html>",14,MUTED));news.add(Box.createVerticalStrut(12));news.add(button(player.pendingBackstage>0?"Offene Backstage-Szene ("+player.pendingBackstage+")":"Band-Geschichte",player.pendingBackstage>0?this::event:this::branches));lower.add(news);content.add(lower);page.add(scroll(content));showPanel(page);}
    private void city(){clear();JPanel p=page("Backstage City","Freie Karriere / Aufträge, Crew-Entscheidungen und eigene Wege ins Stadion");JPanel c=column();JPanel map=card();map.add(new CityArt(player.world));map.add(label("TAG "+player.world.day+"   •   ENERGIE "+player.world.energy+" %   •   VERTRAUEN "+player.world.trust+" %   •   RUF "+player.world.reputation,16,GOLD));JPanel controls=new JPanel(new GridLayout(1,2,8,0));controls.setOpaque(false);controls.add(button("Nächster Tag / +45 Energie",()->{player.world.nextDay(player);save();city();}));controls.add(button("Hauptgeschichte öffnen",this::career));map.add(controls);map.add(label(player.world.lastNews,13,MUTED));c.add(map);c.add(Box.createVerticalStrut(10));
        if(player.world.identity==0){JPanel identity=card();identity.add(label("Wähle euren Sound",22,GOLD));identity.add(label("Diese Wahl verändert die Belohnungen aller Stadt-Aufträge.",14,MUTED));String[] names={"Club-Rock / +15 % Gage","Independent / +25 % Fans","Metal Underground / +2 Ruf"};for(int i=0;i<3;i++){final int k=i+1;identity.add(button(names[i],()->{player.world.identity=k;save();city();}));}c.add(identity);c.add(Box.createVerticalStrut(10));}
        JPanel episode=card();episode.add(label(player.world.arcTitle(),20,GOLD));episode.add(label("<html><div style='width:580px'>"+player.world.arcText()+"</div></html>",15));episode.add(label(player.world.arcRequirement(),13,player.world.arcReady(player)?GREEN:MUTED));if(player.world.arcReady(player)){for(int i=0;i<2;i++){final boolean first=i==0;episode.add(Box.createVerticalStrut(6));episode.add(button(player.world.arcOptions()[i],()->{player.world.advanceArc(player,first);save();city();}));}}c.add(episode);c.add(Box.createVerticalStrut(10));
        if(player.world.pending>0){JPanel decision=card();decision.add(label("CREW CHAT / Neue Entscheidung",20,GOLD));decision.add(label("<html><div style='width:550px'>"+player.world.scene()+"</div></html>",15));String[] options=player.world.choices();for(int i=0;i<2;i++){final boolean first=i==0;decision.add(Box.createVerticalStrut(6));decision.add(button(options[i],()->{player.world.decide(player,first);save();city();}));}c.add(decision);c.add(Box.createVerticalStrut(10));}
        if(player.pendingBackstage>0)action(c,"Backstage-Nachrichten","Offene Szenen: "+player.pendingBackstage,"Lesen",true,this::event);
        c.add(label("AUFTRAGSBÖRSE   /   "+player.world.completed+" erfolgreiche Jobs",19,GOLD));c.add(Box.createVerticalStrut(8));JPanel jobs=new JPanel(new GridLayout(0,2,10,10));jobs.setOpaque(false);for(int i=0;i<World.JOBS.length;i++){int index=i;World.Job j=World.JOBS[i];JPanel job=card();job.add(label(j.district()+" / "+j.contact(),12,GOLD));job.add(label(j.title(),19));job.add(label("<html><div style='width:290px'>"+j.story()+"</div></html>",13,MUTED));job.add(Box.createVerticalStrut(6));job.add(label(RhythmView.PATTERNS[j.division()-1]+"  •  "+j.bpm()+" BPM",13));job.add(label("CHF "+j.pay()+"  /  +"+j.fans()+" Fans  /  +"+j.rep()+" Ruf",13,GREEN));job.add(label("Energie -"+j.energy()+"  |  Kosten CHF "+j.cost()+"  |  Ruf ab "+j.minRep(),12,MUTED));boolean can=player.world.can(j,i,player);JButton b=primary(player.world.last[i]==player.world.day?"Heute erledigt":player.world.reputation<j.minRep()?"Ruf zu niedrig":can?"Auftrag annehmen":"Energie / Geld fehlt",()->job(index));b.setEnabled(can);job.add(Box.createVerticalStrut(7));job.add(b);jobs.add(job);}JPanel wrap=new JPanel(new BorderLayout());wrap.setOpaque(false);wrap.add(jobs,BorderLayout.NORTH);c.add(wrap);p.add(scroll(c));showPanel(p);}
    private void job(int index){World.Job j=World.JOBS[index];if(!player.world.begin(index,player))return;save();clear();JPanel p=page(j.title(),j.contact()+" / "+j.story());RhythmView[] r=new RhythmView[1];r[0]=new RhythmView(false,player.sound,result->{String outcome=player.world.finish(index,player,result);player.rhythmBest=Math.max(player.rhythmBest,result);r[0].announce(outcome);save();refresh();});r[0].configure(j.division(),j.bpm(),4,true,player.timingOffset,3+index);GuitarSound.scene(3+index);JPanel center=new JPanel(new BorderLayout(8,8));center.setOpaque(false);center.add(new StageArt(index),BorderLayout.NORTH);center.add(r[0]);center.add(button("Zurück zur Stadt",this::city),BorderLayout.SOUTH);p.add(center);showPanel(p);}
    private void settings(){clear();JPanel p=page("Audio Lab","Stelle Lautstärke und Timing auf deinen Computer ein.");JPanel c=card();c.add(label("Hintergrundmusik",19));JSlider m=new JSlider(0,100,player.musicVolume);m.setOpaque(false);c.add(m);c.add(label("Gitarre / Metronom / Drums",19));JSlider v=new JSlider(0,100,player.guitarVolume);v.setOpaque(false);c.add(v);JLabel off=label("Timing-Korrektur: "+player.timingOffset+" ms",19);c.add(off);JSlider t=new JSlider(-200,200,player.timingOffset);t.setOpaque(false);c.add(t);c.add(label("<html><div style='width:570px'>Wenn du konsequent zu spät bewertet wirst, erhöhe den Offset. Negative Werte helfen bei zu frühen Treffern. Teste danach im Rhythmustrainer.</div></html>",14,MUTED));m.addChangeListener(e->{player.musicVolume=m.getValue();GuitarSound.volume(player.musicVolume,player.guitarVolume);});v.addChangeListener(e->{player.guitarVolume=v.getValue();GuitarSound.volume(player.musicVolume,player.guitarVolume);});t.addChangeListener(e->{player.timingOffset=t.getValue();off.setText("Timing-Korrektur: "+player.timingOffset+" ms");});c.add(button("Gitarrenton testen",()->GuitarSound.play(52)));c.add(primary("Speichern & Rhythmus testen",()->{save();rhythm(false);}));c.add(label(GuitarSound.status(),13,MUTED));p.add(c);showPanel(p);}
    private void career(){clear();JPanel page=page("Karriere","Wähle deine Route: Clubszene oder Indie-Karriere. Nebenmissionen öffnen weitere Bühnen.");JPanel list=column();action(list,"Deine freie Route", "Mit Ruf aus Stadt-Aufträgen kannst du alternative Bühnen freischalten. Crew-Vertrauen ab 85 % gibt +10 % Gage.","Zur Stadt",true,this::city);for(int i=0;i<Venue.ALL.length;i++){final int index=i;Venue v=Venue.ALL[i];boolean unlocked=player.unlocked(i)&&(player.wins[i]>0||Story.ready(player,i));JPanel row=new JPanel(new BorderLayout(16,8));row.setBackground(PANEL);row.setBorder(new EmptyBorder(15,16,15,16));JLabel number=label(String.format("%02d",i+1),30,unlocked?GOLD:MUTED);number.setPreferredSize(new Dimension(54,40));JPanel thumb=column();thumb.add(number);StageArt small=new StageArt(i);small.setPreferredSize(new Dimension(145,77));small.setMaximumSize(new Dimension(145,77));small.staticPreview();thumb.add(small);row.add(thumb,BorderLayout.WEST);JPanel detail=column();detail.add(label(v.name()+ (player.wins[i]>0?"  •  ABSOLVIERT":""),20));detail.add(label(Story.TITLES[i],15,GOLD));detail.add(label("<html><div style='width:420px'>"+Story.TEXT[i]+"</div></html>",13,MUTED));detail.add(label("Mission: "+Story.objective(i),13,Story.ready(player,i)?GREEN:GOLD));detail.add(label("CHF "+player.reward(v.pay())+" Basisgage  |  "+v.questions()+" Fragen  |  "+v.seconds()+" s  |  "+v.minimum()+" Treffer nötig",13));detail.add(label("Voraussetzungen: "+v.xp()+" XP, "+v.fans()+" Fans"+(i>0?", passende Vorgängerbühne absolviert":""),12,MUTED));if(i==3||i==5||i==7||i==8){int need=i==3?15:i==5?30:i==7?45:65;detail.add(label("Alternative Route: "+need+" Ruf aus der Stadt",12,GOLD));}row.add(detail);JButton b=unlocked?primary(player.wins[i]>0?"Erneut spielen":"Konzert starten",()->intro(index)):button("Gesperrt",null);b.setEnabled(unlocked);row.add(b,BorderLayout.EAST);list.add(row);list.add(Box.createVerticalStrut(10));}page.add(scroll(list));showPanel(page);}
    private void shop(boolean inventory){clear();JPanel page=page(inventory?"Dein Inventar":"The Guitar Vault",inventory?"Deine Sammlung / "+player.ownedCount()+" von "+Gear.CATALOG.length:Gear.CATALOG.length+" Modelle  /  fiktive Marken, echte Bauformen");JPanel content=new JPanel(new BorderLayout(0,10));content.setOpaque(false);JPanel tools=new JPanel(new FlowLayout(FlowLayout.LEFT));tools.setOpaque(false);JComboBox<String> filter=new JComboBox<>(new String[]{"Alle","Single-Coil","Humbucker","Metal","Hollowbody","Premium ab CHF 3000"});filter.setSelectedItem(shopFilter);filter.addActionListener(e->{shopFilter=(String)filter.getSelectedItem();shop(inventory);});JCheckBox affordable=new JCheckBox("Nur bezahlbare",affordableOnly);affordable.setOpaque(false);affordable.addActionListener(e->{affordableOnly=affordable.isSelected();shop(inventory);});tools.add(label("FILTER",13,GOLD));tools.add(filter);if(!inventory)tools.add(affordable);JButton reset=button("Zurücksetzen",()->{shopFilter="Alle";affordableOnly=false;shop(inventory);});tools.add(reset);content.add(tools,BorderLayout.NORTH);
        JPanel grid=new JPanel(new GridLayout(0,3,12,12));grid.setOpaque(false);for(int i=0;i<Gear.CATALOG.length;i++){final int index=i;Gear g=Gear.CATALOG[i];if(inventory&&!player.owned[i]||!inventory&&affordableOnly&&!player.owned[i]&&player.money<g.price())continue;boolean pass=switch(shopFilter){case "Single-Coil"->g.shape()==0||g.shape()==1||g.shape()==9;case "Humbucker"->g.shape()==3||g.shape()==4||g.shape()==6;case "Metal"->g.shape()==2||g.shape()==5||g.shape()==8;case "Hollowbody"->g.shape()==7;case "Premium ab CHF 3000"->g.price()>=3000;default->true;};if(!pass)continue;JPanel item=card();item.add(label(player.equipped==i?"●  AUSGERÜSTET":player.owned[i]?"✓  IN SAMMLUNG":g.price()>=3000?"PREMIUM COLLECTION":"STUDIO COLLECTION",11,player.owned[i]?GREEN:GOLD));item.add(new GuitarArt(g));item.add(label("<html><div style='width:190px'>"+g.name()+"</div></html>",17));item.add(label("<html><div style='width:190px'>"+g.description()+"</div></html>",12,MUTED));item.add(Box.createVerticalStrut(7));item.add(label("+"+g.bonus()+" % Konzertgage",14,GREEN));JProgressBar boost=bar(g.bonus(),150);boost.setString("BONUS +"+g.bonus()+" %");item.add(boost);item.add(label(player.owned[i]?"Im Inventar":"CHF "+g.price(),16,GOLD));JButton b=primary(player.equipped==i?"Ausgerüstet":player.owned[i]?"Ausrüsten":"Kaufen & ausrüsten",()->{if(!player.owned[index]&&!player.buy(index))return;player.equipped=index;save();shop(inventory);});b.setEnabled(player.equipped!=i&&(player.owned[i]||player.money>=g.price()));item.add(b);item.add(Box.createVerticalStrut(5));item.add(button("Details / Tonprobe",()->guitarDetail(index,inventory)));grid.add(item);}if(grid.getComponentCount()==0)grid.add(label("Keine Gitarren mit diesem Filter.",16,MUTED));JPanel wrap=new JPanel(new BorderLayout());wrap.setOpaque(false);wrap.add(grid,BorderLayout.NORTH);content.add(scroll(wrap));page.add(content);showPanel(page);}
    private void guitarDetail(int i,boolean inventory){clear();Gear g=Gear.CATALOG[i];JPanel p=page(g.name(),"GUITAR VAULT  /  "+g.description());JPanel c=card();GuitarArt art=new GuitarArt(g);art.setPreferredSize(new Dimension(800,320));art.setMaximumSize(new Dimension(Integer.MAX_VALUE,350));c.add(art);c.add(label("CHF "+g.price()+"  /  +"+g.bonus()+" % Gage",23,GOLD));c.add(label("Toncharakter: "+new String[]{"Clean","Crunch","High Gain"}[GuitarSound.gearTone(g)]+" / synthetische Demo.",13,MUTED));c.add(button("Riff anhören",()->{if(playback!=null)playback.stop();GuitarSound.scene(-1);GuitarSound.tone(GuitarSound.gearTone(g));int[] notes={40,40,43,45,47,43,40};final int[] pos={0};playback=new Timer(190,e->{GuitarSound.play(notes[pos[0]++]);if(pos[0]==notes.length)playback.stop();});playback.setInitialDelay(0);playback.start();}));c.add(primary("Zur Sammlung",()->shop(inventory)));p.add(c);showPanel(p);}
    private void start(int gig,boolean recognition,boolean practice){
        clear();GuitarSound.scene(gig>=0?3+gig:1);
        venue=gig;identify=recognition;free=practice;active=true;round=hits=combo=0;trainingRewards=0;question=null;
        maxFret=venue>=0?Venue.ALL[venue].maxFret():trainingFret;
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
        }else {if(venue<0){JPanel settings=new JPanel(new FlowLayout(FlowLayout.LEFT));settings.setOpaque(false);settings.add(label("Trainingsbereich:",13,MUTED));for(int f:new int[]{4,7,12,24})settings.add(button(f+" Bünde",()->{trainingFret=f;start(-1,identify,false);}));game.add(settings);}next();}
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
        if(s>=0)board.select(s,f,ok);if(!ok)board.reveal(question.expected,question.kind==Question.Kind.STRING?question.string:-1);if(s<0&&player.sound)GuitarSound.play(Fretboard.midi(question.string,question.fret));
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
        int peak=hype.peak(),bonus=Hype.bonusPercent(peak),pay=0,xp=0,fans=0,merch=0;boolean perfect=false;
        if(success){
            int mates=(int)java.util.stream.IntStream.range(0,3).filter(i->player.band[i]).count();
            pay=player.reward(v.pay()+hits*10+20*mates)*(100+bonus)/100;
            xp=hits*10;
            fans=hits*(venue+2)*player.fanPercent()/100*(100+bonus)/100;
            player.money+=pay;player.xp+=xp;player.fans+=fans;merch=player.world.sellMerch(player,Math.max(1,fans/8));player.concerts++;player.wins[venue]++;
            if(player.wins[venue]==1){player.events++;player.pendingBackstage++;player.world.reputation+=3;}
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
        result.add(label("Gage: CHF "+pay,23));if(merch>0)result.add(label("Merch-Einnahmen: CHF "+merch,16,GREEN));result.add(label("Erfahrung: +"+xp+" XP",20));result.add(label("Neue Fans: +"+fans,20));
        result.add(Box.createVerticalStrut(15));
        StageArt art=new StageArt(venue);art.setHype(peak);result.add(art);
        Press.Review rv=Press.review(player.bandName,v,hits,v.questions(),peak);
        result.add(Box.createVerticalStrut(10));result.add(label(rv.headline(),18,GOLD));
        result.add(label("<html><div style='width:640px'>"+rv.quote()+"</div></html>",14,MUTED));
        result.add(Box.createVerticalStrut(8));
        result.add(label(success?(venue==9?"Alex: Wir haben es geschafft!":"Alex: Das nächste Kapitel wartet auf uns."):"Du brauchst mindestens "+v.minimum()+" richtige Antworten.",16,MUTED));
        if(player.pendingBackstage>0)result.add(primary("Backstage: offene Entscheidung",()->event()));
        result.add(Box.createVerticalStrut(15));result.add(primary("Zur Karriere",this::career));
        page.add(scroll(result),BorderLayout.CENTER);showPanel(page);
    }
    private void intro(int i){clear();JPanel p=page("Kapitel "+(i+1)+" / "+Story.TITLES[i],Venue.ALL[i].name());JPanel c=card();c.add(new StageArt(i));c.add(Box.createVerticalStrut(15));c.add(label("<html><div style='width:600px'>"+Story.TEXT[i]+"</div></html>",22));c.add(Box.createVerticalStrut(18));c.add(primary("Auf die Bühne",()->start(i,false,false)));p.add(c);showPanel(p);}
    private void event(){
        if(player.pendingBackstage<=0){city();return;}clear();lastEvent=Backstage.pick(random,lastEvent);Backstage.Event e=Backstage.ALL[lastEvent];
        JPanel p=page("Backstage: "+e.title(),"Eine Entscheidung nach dem Auftritt.");JPanel c=card();
        c.add(label(e.text(),20));c.add(Box.createVerticalStrut(15));
        for(Backstage.Choice ch:new Backstage.Choice[]{e.a(),e.b()}){
            JButton b=ch==e.a()?primary(ch.label(),null):button(ch.label(),null);
            b.setEnabled(player.money>=ch.minMoney());
            b.addActionListener(x->{String outcome=ch.apply().apply(player,random);player.pendingBackstage--;save();eventResult(e.title(),outcome);});
            c.add(b);c.add(Box.createVerticalStrut(10));
        }
        p.add(c);showPanel(p);
    }
    private void eventResult(String title,String outcome){
        clear();JPanel p=page("Backstage: "+title,"So ist es ausgegangen.");JPanel c=card();
        c.add(label("<html><div style='width:560px'>"+outcome+"</div></html>",22,GREEN));c.add(Box.createVerticalStrut(18));
        c.add(primary("Zur Stadt",this::city));p.add(c);showPanel(p);
    }
    private void action(JPanel c,String title,String description,String btn,boolean enabled,Runnable r){JPanel row=card();row.add(label(title,20,GOLD));row.add(label("<html><div style='width:580px'>"+description+"</div></html>",14));row.add(Box.createVerticalStrut(8));JButton b=primary(btn,r);b.setEnabled(enabled);row.add(b);c.add(row);c.add(Box.createVerticalStrut(10));}
    private boolean spend(int cost){if(player.money<cost){JOptionPane.showMessageDialog(this,"Nicht genug Geld.");return false;}player.money-=cost;return true;}
    private void studio(){
        clear();GuitarSound.scene(2);
        JPanel p=page("Band & Studio","Baue deine Crew auf und veröffentliche eigene Musik.");JPanel c=column();
        String[] names={"Mia / Bass","Sam / Schlagzeug","Jules / Gesang"};
        String[] perks={"Perk Groove-Fundament: Fehler kosten nur halb so viel Publikumsstimmung.","Perk Taktgeber: 8 Sekunden mehr Zeit in jedem Konzert.","Perk Stimme: 25 % mehr Fans pro Konzert."};
        int[] costs={100,250,700};
        JPanel members=new JPanel(new GridLayout(1,3,10,0));members.setOpaque(false);for(int i=0;i<3;i++){final int k=i;JPanel member=card();member.add(new CrewArt(i,player.band[i]));member.add(label(names[i],19,GOLD));member.add(label("<html><div style='width:175px'>"+perks[i]+"</div></html>",13,MUTED));member.add(Box.createVerticalStrut(8));JButton hire=primary(player.band[i]?"In der Band":"Einstellen • CHF "+costs[i],()->{if(spend(costs[k])){player.band[k]=true;player.fans+=10;save();studio();}});hire.setEnabled(!player.band[i]);member.add(hire);members.add(member);}c.add(members);c.add(Box.createVerticalStrut(10));
        action(c,"Songwriting / "+player.songs+" Songs","Spiele eine Rhythmus-Session mit mindestens 75 % Wertung. Dein digitaler Take wird gespeichert und ist in der Diskografie abspielbar.","Ins Studio",true,()->rhythm(true));
        action(c,"Riff-Labor / eigene Melodie","Setze eigene Noten auf 16 Steps, höre sie in einer Schleife an und speichere eine Demo. Demos zählen für Alben, bringen aber keine Rhythmus-XP.","Komponieren",true,this::composer);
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
        JPanel p=page("Diskografie","Deine Songs und Alben / echte digitale Takes / Streaming-Einnahmen pro Spieltag.");JPanel c=column();
        if(player.songs==0)c.add(label("Noch keine Songs. Nimm im Studio deinen ersten auf.",16,MUTED));
        for(int a=0;a<player.albums;a++){
            JPanel row=new JPanel(new BorderLayout(16,0));row.setBackground(PANEL);row.setBorder(new EmptyBorder(14,14,14,14));
            JPanel coverBox=new JPanel(new BorderLayout());coverBox.setOpaque(false);coverBox.add(new CoverArt(player.albumTitles.get(a),120),BorderLayout.NORTH);row.add(coverBox,BorderLayout.WEST);
            JPanel info=column();info.add(label(player.albumTitles.get(a),22));
            info.add(label("Chartplatz "+player.albumCharts.get(a),14,GOLD));info.add(Box.createVerticalStrut(6));
            for(int i=a*3;i<a*3+3&&i<player.songs;i++)info.add(songRow(i));
            row.add(info);row.setMaximumSize(new Dimension(Integer.MAX_VALUE,row.getPreferredSize().height));c.add(row);c.add(Box.createVerticalStrut(10));
        }
        int open=player.songs-player.albums*3;
        if(open>0){
            JPanel box=card();box.add(label("Unveröffentlicht ("+open+" / 3 für das nächste Album)",18,GOLD));box.add(Box.createVerticalStrut(6));
            for(int i=player.albums*3;i<player.songs;i++)box.add(songRow(i));
            c.add(box);
        }
        p.add(scroll(c));showPanel(p);
    }
    private void composer(){clear();GuitarSound.scene(2);JPanel p=page("Riff-Labor","Komponiere eine eigene Melodie auf dem virtuellen Griffbrett. Kein vorgegebenes Riff.");ComposerView view=new ComposerView(take->{player.addSong(Songbook.songTitle(random),6);player.takes.put(player.songs-1,take);save();refresh();});p.add(view);showPanel(p);}
    private void exportSong(int i,Take take){if(take==null)return;JFileChooser chooser=new JFileChooser();chooser.setDialogTitle("Song als WAV speichern");chooser.setSelectedFile(new java.io.File(player.songTitles.get(i).replaceAll("[^a-zA-Z0-9 _-]","_")+".wav"));if(chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;java.io.File file=chooser.getSelectedFile();if(!file.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".wav"))file=new java.io.File(file.getParentFile(),file.getName()+".wav");if(file.exists()&&JOptionPane.showConfirmDialog(this,"Vorhandene WAV-Datei ersetzen?","Export",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;java.io.File dest=file;new SwingWorker<Void,Void>(){protected Void doInBackground()throws Exception{GuitarSound.exportTake(take,dest);return null;}protected void done(){try{get();JOptionPane.showMessageDialog(Game.this,"WAV gespeichert: "+dest.getName());}catch(Exception ex){JOptionPane.showMessageDialog(Game.this,"Export fehlgeschlagen: "+ex.getMessage());}}}.execute();}
    private JPanel songRow(int i){JPanel row=new JPanel(new FlowLayout(FlowLayout.LEFT,8,4));row.setOpaque(false);row.add(label(player.songTitles.get(i)+"  "+Songbook.starText(player.songScores.get(i)),14));Take take=player.takes.get(i);JButton play=button(take==null?"Kein alter Take":"▶ Anhören",()->playTake(take));play.setEnabled(take!=null);row.add(play);JButton wav=button("WAV",()->exportSong(i,take));wav.setEnabled(take!=null);row.add(wav);row.add(button("Umbenennen",()->{String name=JOptionPane.showInputDialog(this,"Songtitel",player.songTitles.get(i));if(name!=null&&!name.isBlank()){player.songTitles.set(i,Songbook.clean(name,40));save();discography();}}));row.add(button("Stop",()->{if(playback!=null)playback.stop();GuitarSound.stop();GuitarSound.scene(2);}));return row;}
    private void playTake(Take take){if(take==null)return;if(playback!=null)playback.stop();GuitarSound.stop();GuitarSound.scene(-1);GuitarSound.tone(take.tone());long origin=System.nanoTime();int[] n={0},last={-1};playback=new Timer(5,e->{double elapsed=(System.nanoTime()-origin)/1e6;int b=(int)(elapsed*take.bpm()/60000);if(b!=last[0]&&b<take.bars()*4){if(take.backing()){GuitarSound.drum(b%2==0);GuitarSound.bass(take.root()+new int[]{0,3,5,7}[(b/4)%4]);}last[0]=b;}while(n[0]<take.times().size()&&take.times().get(n[0])<=elapsed){GuitarSound.play(take.notes().get(n[0]));n[0]++;}if(elapsed>take.bars()*4*60000.0/take.bpm()+500){playback.stop();GuitarSound.scene(2);}});playback.start();}
    private void branches(){clear();JPanel p=page("Band-Geschichte","Deine Entscheidungen verändern den Weg zur grossen Bühne. Für weitere Storys: Backstage City.");JPanel c=column();c.add(new StageArt(Math.min(9,nextVenue())));c.add(label("Nora: Wohin soll eure Musik euch führen?",22,GOLD));if(player.route==0){action(c,"Underground / Clubszene","Mia kennt einen Clubbesitzer. Nehmt den direkten Weg über die Clubs; die Open-Mic-Bühne kann später nachgeholt werden.","Clubszene wählen",player.wins[0]>0,()->{player.route=1;player.money+=100;save();branches();});action(c,"Indie / eigene Musik","Alex will eine unabhängige Band. Mit einem eigenen Song könnt ihr direkt ins Open Mic; die Street Stage bleibt freiwillig.","Indie wählen",player.wins[0]>0,()->{player.route=2;player.fans+=20;save();branches();});}else{c.add(label(player.route==1?"Dein Weg: Underground":"Dein Weg: Indie",20,GREEN));}
        action(c,"Rivalen: Neon Wolves","Die Rivalen fordern euch zu einem Rhythmus-Duell heraus. 75 % Treffer bringen CHF 180 und 35 Fans.",player.duel?"Duell gewonnen":"Duell annehmen",!player.duel&&player.wins[0]>0,()->sideRhythm(false));
        action(c,"Radio-Session","Nora hat einen Termin organisiert. Bestehe eine Rhythmus-Session für 60 Fans und 80 XP.",player.radio?"Ausgestrahlt":"Live ins Radio",!player.radio&&player.songs>0,()->sideRhythm(true));
        action(c,"Die kaputte Tour-Van","Sam braucht Hilfe. Reparatur kostet CHF 120, bringt 45 Fans und öffnet eine alternative Tourroute.",player.van?"Van repariert":"Reparieren",!player.van&&player.wins[3]>0,()->{if(spend(120)){player.van=true;player.fans+=45;save();branches();}});
        c.add(primary("Neue Crew-Storys / Stadt",this::city));c.add(primary("Zur Bühnenkarte",this::career));p.add(scroll(c));showPanel(p);}
    private void sideRhythm(boolean radio){clear();GuitarSound.scene(-1);JPanel p=page(radio?"Radio live":"Battle: Neon Wolves","Wähle einen Rhythmus und erreiche mindestens 75 %.");RhythmView r=new RhythmView(false,player.sound,result->{if(result>player.rhythmBest)player.rhythmBest=result;if(result>=6){if(radio&&!player.radio){player.radio=true;player.fans+=60;player.xp+=80;}else if(!radio&&!player.duel){player.duel=true;player.money+=180;player.fans+=35;}}save();refresh();});r.configure(radio?2:3,radio?92:90,2,true,player.timingOffset,1);p.add(r);showPanel(p);}
    private void management(){clear();JPanel p=page("Management","Verträge, Technik und Tourneen");JPanel c=column();JPanel finances=new JPanel(new GridLayout(1,3,10,0));finances.setOpaque(false);finances.add(metric("KONTO","CHF "+player.money));finances.add(metric("MERCH UMSATZ","CHF "+player.world.merchEarned));finances.add(metric("STREAMING","CHF "+player.world.royalties));c.add(finances);c.add(Box.createVerticalStrut(10));action(c,"Merch-Stand / "+player.world.merch+" Shirts auf Lager","Einkauf: 20 Shirts für CHF 100. Bei erfolgreichen Konzerten und Jobs verkaufen sich Shirts für je CHF 15.","20 Shirts bestellen",player.money>=100&&player.world.merch<=180,()->{if(player.world.stock(player)){save();management();}});action(c,"Band-Probe / Vertrauen "+player.world.trust+" %","Gemeinsam üben: kostet CHF 40 und 10 Energie, verbessert das Bandklima um 12 Punkte.","Probe buchen",player.world.energy>=10&&player.world.trust<100,()->{if(spend(40)){player.world.energy-=10;player.world.trust=Math.min(100,player.world.trust+12);player.xp+=15;save();management();}});action(c,"Plattenvertrag","Sponsor: +10 % Gage. Unabhängig: einmalig +75 Fans.",player.contract==0?"Vertrag wählen":"Vertrag abgeschlossen",player.contract==0,()->{Object[] options={"Sponsor","Unabhängig"};int n=JOptionPane.showOptionDialog(this,"Welchen Weg wählt deine Band?","Vertrag",0,1,null,options,options[0]);if(n>=0){player.contract=n+1;if(n==1)player.fans+=75;save();management();}});action(c,"Verstärker / Stufe "+player.amp,"Jede Stufe erhöht die Gage um 10 %. Preis CHF "+(250*(player.amp+1)),"Upgrade kaufen",player.amp<3,()->{if(spend(250*(player.amp+1))){player.amp++;save();management();}});action(c,"Effektpedal / Stufe "+player.pedal,"Jede Stufe bringt fünf zusätzliche Sekunden pro Konzert. Preis CHF "+(150*(player.pedal+1)),"Upgrade kaufen",player.pedal<3,()->{if(spend(150*(player.pedal+1))){player.pedal++;save();management();}});action(c,"Tournee / "+player.tours+" organisiert","Reisekosten CHF 400. Ticketvorverkauf CHF 550, +60 Fans, +60 XP.","Tournee buchen",player.wins[5]>0&&player.tours==0,()->{if(spend(400)){player.tours++;player.money+=550;player.fans+=60;player.xp+=60;save();management();}});p.add(scroll(c));showPanel(p);}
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
            {"Riffmeister",player.riffs>=5,"Löse fünf Riffs: "+player.riffs+" / 5"},
            {"Stadtlegende",player.world.reputation>=45,"Ruf in der Stadt: "+player.world.reputation+" / 45"},
            {"Story Artist",player.world.arc==4,"Schliesse die vier Stadt-Episoden ab."},
            {"Merch Mogul",player.world.merchEarned>=500,"Merch-Umsatz CHF "+player.world.merchEarned+" / 500"},
            {"Crew Captain",player.world.trust>=85,"Vertrauen: "+player.world.trust+" / 85"},
            {"World Star",player.wins[8]>0,"Gewinne die World Tour."},
            {"Empire Legend",player.wins[9]>0,"Gewinne im Empire Stadium."}};
        int got=0;for(Object[] a:ach)if((boolean)a[1])got++;
        c.add(label(got+" von "+ach.length+" Erfolgen",16,GOLD));c.add(Box.createVerticalStrut(8));
        for(Object[] a:ach){boolean e=(boolean)a[1];JPanel card=card();card.add(label((e?"★  ":"◇  ")+a[0],20,e?GOLD:MUTED));card.add(label((String)a[2],12,MUTED));c.add(card);c.add(Box.createVerticalStrut(8));}
        c.add(label("Riff-Memory: "+player.riffs+" gelöst",16,GOLD));c.add(label("Story-Episoden: "+player.world.arc+" / 4   •   "+player.world.arcTitle(),16,GOLD));c.add(label("Stadt-Aufträge: "+player.world.completed+"  /  Ruf: "+player.world.reputation+"  /  Crew-Entscheidungen: "+player.world.decisions,18));c.add(label("Rhythmus-Highscore: "+player.rhythmBest+" / 8",18));c.add(label(GuitarSound.status(),13,MUTED));
        p.add(scroll(c));showPanel(p);
    }
    private void riff(){clear();GuitarSound.scene(1);JPanel p=page("Riff-Memory","Hör dir eine kurze E-Moll-Phrase an und merke dir die gezeigten Positionen.");RiffView view=new RiffView(xp->{player.xp+=xp;player.money+=xp/2;player.riffs++;save();refresh();});p.add(view);showPanel(p);}
    private void rhythm(boolean recording){
        clear();GuitarSound.scene(recording?2:1);
        JPanel p=page(recording?"Studio / Aufnahme":"Rhythmus-Challenge","Wähle Tempo und Notenwert. Nach vier Metronomschlägen beginnt die Session.");
        RhythmView[] holder=new RhythmView[1];
        holder[0]=new RhythmView(recording,player.sound,result->{
            if(result>player.rhythmBest)player.rhythmBest=result;
            if(recording&&result>=6){String title=Songbook.songTitle(random);player.addSong(title,result);if(holder[0].take()!=null)player.takes.put(player.songs-1,holder[0].take());player.xp+=30;player.fans+=5;holder[0].announce("„"+title+"“ "+Songbook.starText(result));}
            save();refresh();});
        holder[0].configure(1,90,2,false,player.timingOffset,recording?2:1);p.add(holder[0]);showPanel(p);
    }
    private void theory(){
        clear();GuitarSound.scene(1);
        JPanel p=page("Akkorde & Tonleitern","Wähle alle richtigen Töne. Danach leuchten sie auf dem Griffbrett. Klicke aufs Griffbrett zum Anhören.");JPanel c=card();
        String[] names={"C-Dur Akkord","A-Moll Akkord","G-Dur Akkord","C-Dur Tonleiter","A-Moll Pentatonik","E-Moll Pentatonik","D-Moll Akkord","E-Dur Akkord","A7","G7","D-Dur Tonleiter","E-Blues Skala","G-Dur Tonleiter"};
        String[][] notes={{"C","E","G"},{"A","C","E"},{"G","B","D"},{"C","D","E","F","G","A","B"},{"A","C","D","E","G"},{"E","G","A","B","D"},{"D","F","A"},{"E","G#","B"},{"A","C#","E","G"},{"G","B","D","F"},{"D","E","F#","G","A","B","C#"},{"E","G","A","A#","B","D"},{"G","A","B","C","D","E","F#"}};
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
