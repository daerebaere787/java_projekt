public class GameTest {
    private static int checks;
    private static void check(boolean result) { checks++; if(!result) throw new AssertionError("Check "+checks); }
    public static void main(String[] args) {
        check(Fretboard.note(5,0).equals("E")); check(Fretboard.note(5,3).equals("G"));
        check(Fretboard.note(1,1).equals("C")); check(Fretboard.note(0,24).equals("E"));
        check(Fretboard.midi(5,0)==40); check(Fretboard.midi(0,24)==88);
        for(int s=0;s<6;s++)for(int f=0;f<=24;f++)check(Fretboard.note(s,f).equals(Fretboard.NOTES[Fretboard.midi(s,f)%12]));
        Player p=new Player(); check(!p.buy(1)); p.money=300; check(p.buy(1)); check(p.money==100); check(!p.buy(1));
        p.equipped=1; check(p.reward(100)==110); p.xp=100; check(p.level()==2);
        check(p.unlocked(0));check(!p.unlocked(1));p.wins[0]=1;check(!p.unlocked(1));p.fans=8;check(!p.unlocked(1));p.band[0]=true;check(p.unlocked(1));
        p.sound=false;p.bestCombo=7;
        Player q=Player.from(p.data()); check(q.money==100 && q.equipped==1 && q.owned[1] && q.level()==2);check(q.wins[0]==1&&!q.sound&&q.bestCombo==7);
        java.util.Properties old=new java.util.Properties();old.setProperty("stats","100,0,0,0,0,0,0");check(Player.from(old).sound);
        byte[] pcm=GuitarSound.synthesize(40);check(pcm.length==66150);boolean audible=false;for(byte b:pcm)if(b!=0){audible=true;break;}check(audible);
        for(Venue v:Venue.ALL)check(v.minimum()<=v.questions()&&v.maxFret()<=24);
        for(Gear g:Gear.CATALOG){GuitarArt art=new GuitarArt(g);art.setSize(300,150);java.awt.image.BufferedImage img=new java.awt.image.BufferedImage(300,150,2);java.awt.Graphics2D gfx=img.createGraphics();art.paint(gfx);gfx.dispose();check(img.getRGB(150,75)!=0);}
        BoardView board=new BoardView((s,f)->{});board.setSize(900,280);board.configure(24,true,-1,-1);java.awt.image.BufferedImage img=new java.awt.image.BufferedImage(900,280,2);java.awt.Graphics2D gfx=img.createGraphics();board.paint(gfx);gfx.dispose();check(img.getRGB(300,100)!=0);
        System.out.println(checks+" Prüfungen bestanden.");
    }
}
