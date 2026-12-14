public class GameTest {
    private static void check(boolean result) { if(!result) throw new AssertionError(); }
    public static void main(String[] args) {
        check(Fretboard.note(5,0).equals("E")); check(Fretboard.note(5,3).equals("G"));
        check(Fretboard.note(1,1).equals("C")); check(Fretboard.note(0,12).equals("E"));
        Player p=new Player(); check(!p.buy(1)); p.money=300; check(p.buy(1)); check(p.money==100); check(!p.buy(1));
        p.equipped=1; check(p.reward(100)==110); p.xp=100; check(p.level()==2);
        Player q=Player.from(p.data()); check(q.money==100 && q.equipped==1 && q.owned[1] && q.level()==2);
        System.out.println("Alle Logiktests bestanden.");
    }
}
