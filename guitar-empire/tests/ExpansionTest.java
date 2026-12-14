import java.awt.image.BufferedImage;
public class ExpansionTest {
    static int checks;
    static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Expansion check "+checks);}
    public static void main(String[] args){Player p=new Player();check(Story.chapter(p)==0);check(Story.ready(p,0));check(!Story.ready(p,1));p.wins[0]=1;p.band[0]=true;check(Story.chapter(p)==1&&Story.ready(p,1));p.songs=6;p.albums=2;p.tours=1;p.contract=1;p.amp=2;p.pedal=1;p.band[1]=true;p.band[2]=true;p.rhythmBest=8;p.name="Test";p.bandName="Test Band";for(int i=0;i<10;i++)check(Story.ready(p,i));check(p.reward(100)==130);Player q=Player.from(p.data());check(q.songs==6&&q.albums==2&&q.tours==1&&q.contract==1&&q.amp==2&&q.pedal==1&&q.rhythmBest==8&&q.band[2]&&q.name.equals("Test")&&q.bandName.equals("Test Band"));for(int i=0;i<10;i++){StageArt art=new StageArt(i);art.setSize(900,200);BufferedImage image=new BufferedImage(900,200,2);var g=image.createGraphics();art.paint(g);g.dispose();check(image.getRGB(20,20)!=0);}for(int midi=40;midi<=88;midi++){byte[] sample=GuitarSound.synthesize(midi);check(sample.length==66150);}
        System.out.println(checks+" expansion checks passed");}
}
