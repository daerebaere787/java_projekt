import java.util.Properties;
public class Player {
    int money = 100, xp = 0, fans = 0, correct = 0, attempts = 0, concerts = 0, equipped = 0;
    final boolean[] owned = new boolean[Gear.CATALOG.length];
    public Player() { owned[0] = true; }
    int level() { return Math.min(5, 1 + xp / 100); }
    String rank() { return new String[]{"Garagenmusiker", "Nachwuchsband", "Clubmusiker", "Festivalband", "Rockstar"}[level()-1]; }
    int reward(int base) { return base * (100 + Gear.CATALOG[equipped].bonus()) / 100; }
    boolean buy(int i) {
        if (owned[i] || money < Gear.CATALOG[i].price()) return false;
        money -= Gear.CATALOG[i].price(); owned[i] = true; return true;
    }
    Properties data() {
        Properties p = new Properties();
        p.setProperty("stats", money+","+xp+","+fans+","+correct+","+attempts+","+concerts+","+equipped);
        for(int i=0;i<owned.length;i++) p.setProperty("owned"+i, Boolean.toString(owned[i]));
        return p;
    }
    static Player from(Properties p) {
        Player a = new Player(); String[] s = p.getProperty("stats").split(",");
        a.money=Integer.parseInt(s[0]); a.xp=Integer.parseInt(s[1]); a.fans=Integer.parseInt(s[2]);
        a.correct=Integer.parseInt(s[3]); a.attempts=Integer.parseInt(s[4]); a.concerts=Integer.parseInt(s[5]); a.equipped=Integer.parseInt(s[6]);
        for(int i=1;i<a.owned.length;i++) a.owned[i]=Boolean.parseBoolean(p.getProperty("owned"+i));
        if(a.money<0 || a.xp<0 || a.fans<0 || a.correct<0 || a.attempts<a.correct || a.concerts<0 || a.equipped<0 || a.equipped>=a.owned.length || !a.owned[a.equipped]) throw new IllegalArgumentException("Ungültiger Spielstand");
        return a;
    }
}
