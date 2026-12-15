import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** GUI regression for the new learning session, workshop and rhythm concert. */
public class Version9UiTest {
    static Game game;
    static Object field(Object obj,String name)throws Exception{Field f=obj.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(obj);}
    static void call(Object obj,String name,Class<?>[] types,Object... args)throws Exception{Method m=obj.getClass().getDeclaredMethod(name,types);m.setAccessible(true);m.invoke(obj,args);}
    static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    static void shot(String name)throws Exception{String path=System.getProperty("ge.preview");if(path==null)return;game.validate();BufferedImage image=new BufferedImage(game.getWidth(),game.getHeight(),BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();game.printAll(g);g.dispose();ImageIO.write(image,"png",Path.of(path,name+".png").toFile());}
    static void ui(Throwing r)throws Exception{SwingUtilities.invokeAndWait(()->{try{r.run();}catch(Exception e){throw new RuntimeException(e);}});}
    interface Throwing{void run()throws Exception;}
    public static void main(String[] args)throws Exception{
        Path dir=Files.createTempDirectory("ge9-ui"),save=dir.resolve("save.properties");SaveManager.useFile(save);
        try{ui(()->{Theme.install();game=new Game();game.setVisible(true);game.toFront();game.requestFocus();shot("01-home");call(game,"trainingHub",new Class<?>[]{});shot("02-training");call(game,"adaptiveTraining",new Class<?>[]{});shot("03-practice");Player p=(Player)field(game,"player");for(int i=0;i<12;i++){Question q=(Question)field(game,"question");check(q.string>=4&&q.fret<=4,"beginner restricted to E/A");call(game,"answer",new Class<?>[]{String.class,int.class,int.class},i==4?"wrong":q.expected,-1,-1);Timer t=(Timer)field(game,"transition");t.stop();if(i<11)call(game,"next",new Class<?>[]{});else call(game,"finishPractice",new Class<?>[]{});}check(p.mastery.sessions==1&&p.mastery.best==11&&p.money==155,"practice summary and rewards");check(SaveManager.load().mastery.sessions==1,"practice saved");shot("04-results");
            p.money=10000;p.world.reputation=30;call(game,"workshop",new Class<?>[]{});var b=CareerUiTest.buttons(game,"Manufaktur gründen");check(b.size()==1&&b.get(0).isEnabled(),"workshop accessible");b.get(0).doClick();check(p.workshop.founded,"found through button");check(p.workshop.design("Darian Signature",4,2),"design");call(game,"workshop",new Class<?>[]{});shot("05-workshop");CareerUiTest.buttons(game,"Serie produzieren").get(0).doClick();check(p.workshop.stock==4,"produce button");CareerUiTest.buttons(game,"Tag beenden").get(0).doClick();check(p.workshop.sold==1,"real daily sale");
            call(game,"shop",new Class<?>[]{boolean.class},false);shot("06-shop");p.wins[0]=1;p.wins[1]=1;p.band[0]=true;p.songs=1;call(game,"intro",new Class<?>[]{int.class},2);check(CareerUiTest.buttons(game,"Rhythmus-Set spielen").size()==1,"alternative set available");CareerUiTest.buttons(game,"Rhythmus-Set spielen").get(0).doClick();shot("07-rhythm");});
            final RhythmView[] view={null};ui(()->{view[0]=UiSmokeTest.find(game,RhythmView.class);check(view[0]!=null,"rhythm view");view[0].begin();});
            Thread.sleep(100); // Drive the clock via the same monotonic timing reference, no audio device required.
            ui(()->{RhythmView rv=view[0];double[] targets=(double[])field(rv,"targets");Field origin=RhythmView.class.getDeclaredField("origin");origin.setAccessible(true);for(double t:targets){origin.setLong(rv,System.nanoTime()-(long)(t*1e6));call(rv,"hit",new Class<?>[]{long.class},0L);}origin.setLong(rv,System.nanoTime()-30_000_000_000L);call(rv,"update",new Class<?>[]{});Player p=(Player)field(game,"player");check(p.wins[2]==1&&p.concerts==1,"rhythm concert advances career once");check(p.rhythmBest==8,"rhythm rating");check(SaveManager.load().wins[2]==1&&SaveManager.load().bestPerformance[2]==100,"concert and best performance saved");shot("08-concert-result");call(game,"home",new Class<?>[]{});game.dispose();});
            System.out.println("Version 9 GUI test passed: 12-question practice, save, workshop buttons, rhythm-concert scoring and career advance.");
        }finally{if(game!=null)SwingUtilities.invokeAndWait(()->game.dispose());Files.deleteIfExists(save);Files.deleteIfExists(dir);}
    }
}
