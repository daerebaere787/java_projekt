import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
public class Player {
    int money = 100, xp = 0, fans = 0, correct = 0, attempts = 0, concerts = 0, equipped = 0;
    final int[] wins = new int[Venue.ALL.length];
    final int[] bestPerformance=new int[Venue.ALL.length];
    boolean sound = true;
    int bestCombo = 0;
    String name="Alex", bandName="Guitar Empire";
    final boolean[] band=new boolean[3];
    int songs, albums, tours, contract, amp, pedal, rhythmBest;
    int events, riffs;
    final World world=new World();
    final BandPlan plan=new BandPlan();
    final Mastery mastery=new Mastery();
    final SignatureWorkshop workshop=new SignatureWorkshop();
    final java.util.Map<Integer,Take> takes=new java.util.HashMap<>();
    int musicVolume=45, guitarVolume=85, timingOffset=0, pendingBackstage=0;
    int route; boolean duel,radio,van;
    int perfect, bestHype;                       // perfekte Konzerte, höchste Stimmung
    final List<String> songTitles=new ArrayList<>(); final List<Integer> songScores=new ArrayList<>();
    final List<String> albumTitles=new ArrayList<>(); final List<Integer> albumCharts=new ArrayList<>();
    final boolean[] owned = new boolean[Gear.CATALOG.length];
    public Player() { owned[0] = true; }
    int level() { return java.util.stream.IntStream.range(0, Venue.ALL.length).filter(i -> xp >= Venue.ALL[i].xp()).max().orElse(0)+1; }
    String rank() { return new String[]{"Garagenmusiker", "Strassenmusiker", "Nachwuchsband", "Clubmusiker", "Rockband", "Festivalband", "Tourmusiker", "Arena-Star", "Weltstar", "Gitarrenlegende"}[level()-1]; }
    boolean unlocked(int i) { return CareerAccess.open(this,i); }
    int reward(int base) { return base * (100 + Gear.CATALOG[equipped].bonus() + amp*10 + (contract==1?10:0) + (world.trust>=85?10:0)) / 100; }
    boolean buy(int i) {
        if (owned[i] || money < Gear.CATALOG[i].price()) return false;
        money -= Gear.CATALOG[i].price(); owned[i] = true; return true;
    }
    /** Hält Titellisten und Zähler zusammen (alte Spielstände kennen nur die Zähler). */
    void syncDisco(){
        while(songTitles.size()>songs){songTitles.remove(songTitles.size()-1);songScores.remove(songScores.size()-1);}
        while(songTitles.size()<songs){songTitles.add("Frühes Demo "+(songTitles.size()+1));songScores.add(6);}
        while(albumTitles.size()>albums){albumTitles.remove(albumTitles.size()-1);albumCharts.remove(albumCharts.size()-1);}
        while(albumTitles.size()<albums){albumTitles.add("Album "+(albumTitles.size()+1));albumCharts.add(50);}
    }
    void addSong(String title,int score){syncDisco();songs++;songTitles.add(Songbook.clean(title,40));songScores.add(score);}
    double albumAverageStars(int album){syncDisco();double sum=0;for(int i=album*3;i<album*3+3&&i<songScores.size();i++)sum+=Songbook.stars(songScores.get(i));return sum/3.0;}
    void addAlbum(String title,int chart){syncDisco();albums++;albumTitles.add(Songbook.clean(title,40));albumCharts.add(chart);}
    int ownedCount(){int n=0;for(boolean b:owned)if(b)n++;return n;}
    boolean fullBand(){return band[0]&&band[1]&&band[2];}
    /** Bonussekunden durch Bandmitglieder (Sam). */
    int bonusSeconds(){return band[1]?8:0;}
    /** Jules sorgt für mehr Fans. */
    int fanPercent(){return band[2]?125:100;}
    Properties data() {
        Properties p = new Properties();
        p.setProperty("stats", money+","+xp+","+fans+","+correct+","+attempts+","+concerts+","+equipped);
        for(int i=0;i<owned.length;i++) p.setProperty("owned"+i, Boolean.toString(owned[i]));
        for(int i=0;i<wins.length;i++){p.setProperty("wins"+i, Integer.toString(wins[i]));p.setProperty("performance"+i,Integer.toString(bestPerformance[i]));}
        p.setProperty("sound",Boolean.toString(sound)); p.setProperty("bestCombo",Integer.toString(bestCombo));
        p.setProperty("name",name);p.setProperty("bandName",bandName);
        for(int i=0;i<band.length;i++)p.setProperty("band"+i,Boolean.toString(band[i]));
        p.setProperty("branch",route+","+duel+","+radio+","+van);
        p.setProperty("career",songs+","+albums+","+tours+","+contract+","+amp+","+pedal+","+rhythmBest+","+events);
        p.setProperty("extra",perfect+","+bestHype);
        syncDisco();
        StringBuilder sb=new StringBuilder();for(int i=0;i<songTitles.size();i++){if(i>0)sb.append('|');sb.append(Songbook.clean(songTitles.get(i),40)).append('~').append(songScores.get(i));}
        p.setProperty("disco.songs",sb.toString());
        sb=new StringBuilder();for(int i=0;i<albumTitles.size();i++){if(i>0)sb.append('|');sb.append(Songbook.clean(albumTitles.get(i),40)).append('~').append(albumCharts.get(i));}
        p.setProperty("disco.albums",sb.toString());
        world.write(p);plan.write(p);mastery.write(p);workshop.write(p);p.setProperty("audio",musicVolume+","+guitarVolume+","+timingOffset);p.setProperty("pendingBackstage",""+pendingBackstage);p.setProperty("riffs",""+riffs);
        takes.forEach((i,t)->p.setProperty("take."+i,t.encode()));
        return p;
    }
    static int clamp(int v,int lo,int hi){return Math.max(lo,Math.min(hi,v));}
    static Player from(Properties p) {
        Player a = new Player(); String[] s = p.getProperty("stats").split(",");
        a.money=Integer.parseInt(s[0]); a.xp=Integer.parseInt(s[1]); a.fans=Integer.parseInt(s[2]);
        a.correct=Integer.parseInt(s[3]); a.attempts=Integer.parseInt(s[4]); a.concerts=Integer.parseInt(s[5]); a.equipped=Integer.parseInt(s[6]);
        for(int i=1;i<a.owned.length;i++) a.owned[i]=Boolean.parseBoolean(p.getProperty("owned"+i));
        if(a.money<0 || a.xp<0 || a.fans<0 || a.correct<0 || a.attempts<a.correct || a.concerts<0 || a.equipped<0 || a.equipped>=a.owned.length || !a.owned[a.equipped]) throw new IllegalArgumentException("Ungültiger Spielstand");
        for(int i=0;i<a.wins.length;i++) {a.wins[i]=Math.max(0,Integer.parseInt(p.getProperty("wins"+i,"0")));try{a.bestPerformance[i]=clamp(Integer.parseInt(p.getProperty("performance"+i,"0")),0,100);}catch(NumberFormatException ignored){}}
        a.sound=Boolean.parseBoolean(p.getProperty("sound","true")); a.bestCombo=Math.max(0,Integer.parseInt(p.getProperty("bestCombo","0")));
        a.name=p.getProperty("name","Alex");a.bandName=p.getProperty("bandName","Guitar Empire");
        for(int i=0;i<a.band.length;i++)a.band[i]=Boolean.parseBoolean(p.getProperty("band"+i,"false"));
        String[] c=p.getProperty("career","0,0,0,0,0,0,0,0").split(",");
        a.songs=Integer.parseInt(c[0]);a.albums=Integer.parseInt(c[1]);a.tours=Integer.parseInt(c[2]);a.contract=Integer.parseInt(c[3]);a.amp=Integer.parseInt(c[4]);a.pedal=Integer.parseInt(c[5]);a.rhythmBest=Integer.parseInt(c[6]);a.events=Integer.parseInt(c[7]);
        String[] b=p.getProperty("branch","0,false,false,false").split(",");a.route=Integer.parseInt(b[0]);a.duel=Boolean.parseBoolean(b[1]);a.radio=Boolean.parseBoolean(b[2]);a.van=Boolean.parseBoolean(b[3]);
        if(s.length<7||c.length<8)throw new IllegalArgumentException("Spielstand unvollständig");
        // Werte begrenzen: beschädigte oder manipulierte Dateien sollen das Spiel nicht aus dem Gleichgewicht bringen
        a.route=clamp(a.route,0,2);a.contract=clamp(a.contract,0,2);a.amp=clamp(a.amp,0,3);a.pedal=clamp(a.pedal,0,3);
        a.tours=clamp(a.tours,0,1);a.songs=Math.max(0,a.songs);a.albums=Math.max(0,a.albums);a.rhythmBest=clamp(a.rhythmBest,0,8);a.events=Math.max(0,a.events);
        try{String[] e=p.getProperty("extra","0,0").split(",");a.perfect=Math.max(0,Integer.parseInt(e[0].strip()));a.bestHype=clamp(Integer.parseInt(e[1].strip()),0,100);}catch(RuntimeException ex){a.perfect=0;a.bestHype=0;}
        readList(p.getProperty("disco.songs",""),a.songTitles,a.songScores,3,5+3);
        readList(p.getProperty("disco.albums",""),a.albumTitles,a.albumCharts,1,999);
        a.syncDisco();a.world.read(p);a.plan.read(p);a.mastery.read(p);a.workshop.read(p);
        try{String[] av=p.getProperty("audio","45,85,0").split(",");a.musicVolume=clamp(Integer.parseInt(av[0]),0,100);a.guitarVolume=clamp(Integer.parseInt(av[1]),0,100);a.timingOffset=clamp(Integer.parseInt(av[2]),-200,200);a.pendingBackstage=clamp(Integer.parseInt(p.getProperty("pendingBackstage","0")),0,100);a.riffs=Math.max(0,Integer.parseInt(p.getProperty("riffs","0")));}catch(RuntimeException ignored){}
        for(int i=0;i<a.songs;i++){Take t=Take.decode(p.getProperty("take."+i,""));if(t!=null)a.takes.put(i,t);}
        return a;
    }
    private static void readList(String raw,List<String> titles,List<Integer> values,int lo,int hi){
        if(raw.isBlank())return;
        for(String entry:raw.split("\\|")){int i=entry.lastIndexOf('~');if(i<1)continue;try{int v=clamp(Integer.parseInt(entry.substring(i+1).strip()),lo,hi);titles.add(Songbook.clean(entry.substring(0,i),40));values.add(v);}catch(NumberFormatException ignored){}}
    }
}
