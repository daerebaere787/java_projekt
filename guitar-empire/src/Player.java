import java.util.Properties;
public class Player {
    int money = 100, xp = 0, fans = 0, correct = 0, attempts = 0, concerts = 0, equipped = 0;
    final int[] wins = new int[Venue.ALL.length];
    boolean sound = true;
    int bestCombo = 0;
    String name="Alex", bandName="Guitar Empire";
    final boolean[] band=new boolean[3];
    int songs, albums, tours, contract, amp, pedal, rhythmBest;
    int events;
    int route; boolean duel,radio,van;
    final boolean[] owned = new boolean[Gear.CATALOG.length];
    public Player() { owned[0] = true; }
    int level() { return java.util.stream.IntStream.range(0, Venue.ALL.length).filter(i -> xp >= Venue.ALL[i].xp()).max().orElse(0)+1; }
    String rank() { return new String[]{"Garagenmusiker", "Strassenmusiker", "Nachwuchsband", "Clubmusiker", "Rockband", "Festivalband", "Tourmusiker", "Arena-Star", "Weltstar", "Gitarrenlegende"}[level()-1]; }
    boolean unlocked(int i) { return xp >= Venue.ALL[i].xp() && fans >= Venue.ALL[i].fans() && (i==0 || wins[i-1]>0 || (i==2&&route==2&&wins[0]>0) || (i==3&&route==1&&wins[1]>0) || (i==6&&van&&wins[4]>0)); }
    int reward(int base) { return base * (100 + Gear.CATALOG[equipped].bonus() + amp*10 + (contract==1?10:0)) / 100; }
    boolean buy(int i) {
        if (owned[i] || money < Gear.CATALOG[i].price()) return false;
        money -= Gear.CATALOG[i].price(); owned[i] = true; return true;
    }
    Properties data() {
        Properties p = new Properties();
        p.setProperty("stats", money+","+xp+","+fans+","+correct+","+attempts+","+concerts+","+equipped);
        for(int i=0;i<owned.length;i++) p.setProperty("owned"+i, Boolean.toString(owned[i]));
        for(int i=0;i<wins.length;i++) p.setProperty("wins"+i, Integer.toString(wins[i]));
        p.setProperty("sound",Boolean.toString(sound)); p.setProperty("bestCombo",Integer.toString(bestCombo));
        p.setProperty("name",name);p.setProperty("bandName",bandName);
        for(int i=0;i<band.length;i++)p.setProperty("band"+i,Boolean.toString(band[i]));
        p.setProperty("branch",route+","+duel+","+radio+","+van);
        p.setProperty("career",songs+","+albums+","+tours+","+contract+","+amp+","+pedal+","+rhythmBest+","+events);
        return p;
    }
    static Player from(Properties p) {
        Player a = new Player(); String[] s = p.getProperty("stats").split(",");
        a.money=Integer.parseInt(s[0]); a.xp=Integer.parseInt(s[1]); a.fans=Integer.parseInt(s[2]);
        a.correct=Integer.parseInt(s[3]); a.attempts=Integer.parseInt(s[4]); a.concerts=Integer.parseInt(s[5]); a.equipped=Integer.parseInt(s[6]);
        for(int i=1;i<a.owned.length;i++) a.owned[i]=Boolean.parseBoolean(p.getProperty("owned"+i));
        if(a.money<0 || a.xp<0 || a.fans<0 || a.correct<0 || a.attempts<a.correct || a.concerts<0 || a.equipped<0 || a.equipped>=a.owned.length || !a.owned[a.equipped]) throw new IllegalArgumentException("Ungültiger Spielstand");
        for(int i=0;i<a.wins.length;i++) a.wins[i]=Math.max(0,Integer.parseInt(p.getProperty("wins"+i,"0")));
        a.sound=Boolean.parseBoolean(p.getProperty("sound","true")); a.bestCombo=Math.max(0,Integer.parseInt(p.getProperty("bestCombo","0")));
        a.name=p.getProperty("name","Alex");a.bandName=p.getProperty("bandName","Guitar Empire");
        for(int i=0;i<a.band.length;i++)a.band[i]=Boolean.parseBoolean(p.getProperty("band"+i,"false"));
        String[] c=p.getProperty("career","0,0,0,0,0,0,0,0").split(",");
        a.songs=Integer.parseInt(c[0]);a.albums=Integer.parseInt(c[1]);a.tours=Integer.parseInt(c[2]);a.contract=Integer.parseInt(c[3]);a.amp=Integer.parseInt(c[4]);a.pedal=Integer.parseInt(c[5]);a.rhythmBest=Integer.parseInt(c[6]);a.events=Integer.parseInt(c[7]);
        String[] b=p.getProperty("branch","0,false,false,false").split(",");a.route=Integer.parseInt(b[0]);a.duel=Boolean.parseBoolean(b[1]);a.radio=Boolean.parseBoolean(b[2]);a.van=Boolean.parseBoolean(b[3]);
        return a;
    }
}
