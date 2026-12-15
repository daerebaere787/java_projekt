import javax.swing.*;
import java.awt.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;

/** GUI regression: the visible button uses exactly the same criteria as the model. */
public class CareerUiTest {
    static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    static java.util.List<JButton> buttons(Container c,String text){java.util.List<JButton> found=new ArrayList<>();for(Component x:c.getComponents()){if(x instanceof JButton b&&b.getText().equals(text))found.add(b);if(x instanceof Container a)found.addAll(buttons(a,text));}return found;}
    public static void main(String[] args)throws Exception{
        Path tmp=Files.createTempDirectory("ge8-career"),file=tmp.resolve("save.properties");SaveManager.useFile(file);
        try{SwingUtilities.invokeAndWait(()->{Game g=null;try{Theme.install();g=new Game();g.setVisible(true);Field f=Game.class.getDeclaredField("player");f.setAccessible(true);Player p=(Player)f.get(g);Method m=Game.class.getDeclaredMethod("career");m.setAccessible(true);
            p.wins[0]=1;p.xp=40;p.fans=8;m.invoke(g);check(buttons(g,"Mission erledigen").size()==1,"Mia mission visible");check(buttons(g,"Konzert starten").isEmpty(),"street still locked without bassist");
            p.band[0]=true;m.invoke(g);var start=buttons(g,"Konzert starten");check(start.size()==1&&start.get(0).isEnabled(),"Street opens despite fewer than 60 XP");start.get(0).doClick();check(buttons(g,"Auf die Bühne").size()==1,"click enters Street Stage soundcheck");
            p.wins[1]=1;p.songs=1;SaveManager.save(p);check(SaveManager.load().unlocked(2),"Open Mic survives save/load");m.invoke(g);check(buttons(g,"Konzert starten").size()==1,"next actual button visible");
            System.out.println("Career GUI test passed: missing mission shown, actual unlock, click through, save/load.");
        }catch(Exception e){throw new RuntimeException(e);}finally{if(g!=null)g.dispose();}});}finally{Files.deleteIfExists(file);Files.deleteIfExists(tmp);}
    }
}
