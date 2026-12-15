import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicReference;

/** Optional GUI integration test. Run on a desktop or with xvfb-run. */
public class UiSmokeTest {
    static Game game;
    static Object field(Object obj,String name)throws Exception{Field f=obj.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(obj);}
    static void call(String name,Class<?>[] types,Object... args)throws Exception{Method m=Game.class.getDeclaredMethod(name,types);m.setAccessible(true);m.invoke(game,args);}
    static <T> T find(Container c,Class<T> type){for(Component a:c.getComponents()){if(type.isInstance(a))return type.cast(a);if(a instanceof Container child){T b=find(child,type);if(b!=null)return b;}}return null;}
    static void edt(Runnable r)throws Exception{SwingUtilities.invokeAndWait(r);}
    static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    static void waitFor(long when)throws Exception{while(System.nanoTime()<when){long ms=(when-System.nanoTime())/1000000;if(ms>3)Thread.sleep(Math.min(10,ms-2));else Thread.onSpinWait();}}
    public static void main(String[] args)throws Exception{
        if(GraphicsEnvironment.isHeadless())throw new IllegalStateException("Desktop / Xvfb erforderlich");
        Path save=Files.createTempDirectory("guitar-ui").resolve("save.properties");SaveManager.useFile(save);AtomicReference<RhythmView> rhythm=new AtomicReference<>();AtomicReference<Throwable> error=new AtomicReference<>();
        try {
            edt(()->{try{Theme.install();game=new Game();game.setVisible(true);game.toFront();game.requestFocus();Player p=(Player)field(game,"player");p.sound=false;GuitarSound.enable(false);
                for(String view:new String[]{"home","city","career","studio","discography","management","branches","theory","profile","settings","riff","composer"}){call(view,new Class<?>[]{});game.validate();}
                call("shop",new Class<?>[]{boolean.class},false);game.validate();call("shop",new Class<?>[]{boolean.class},true);game.validate();
                call("start",new Class<?>[]{int.class,boolean.class,boolean.class},-1,false,true);game.validate();
                call("rhythm",new Class<?>[]{boolean.class},true);game.validate();RhythmView view=find(game,RhythmView.class);check(view!=null,"recording view");rhythm.set(view);view.configure(1,140,2,false,0,2);
            }catch(Throwable ex){error.set(ex);}});if(error.get()!=null)throw new AssertionError(error.get());
            Robot robot=new Robot();robot.setAutoDelay(0);Thread.sleep(400);
            edt(()->{try{check(game.isActive(),"active window");JButton start=(JButton)field(rhythm.get(),"start");start.requestFocusInWindow();start.doClick();}catch(Throwable ex){error.set(ex);}});if(error.get()!=null)throw new AssertionError(error.get());
            long origin=(long)field(rhythm.get(),"origin");double beat=(double)field(rhythm.get(),"beat");
            for(double t:RhythmView.targets(beat,0,2)){waitFor(origin+(long)(t*1e6));robot.keyPress(KeyEvent.VK_SPACE);Thread.sleep(25);robot.keyRelease(KeyEvent.VK_SPACE);}
            waitFor(origin+(long)((12*beat+450)*1e6));robot.waitForIdle();
            edt(()->{try{Player p=(Player)field(game,"player");check(find(game,RhythmView.class)==rhythm.get(),"space did not switch menu");check(p.songs==1,"song created using real SPACE key events");check(p.takes.get(0)!=null&&p.takes.get(0).notes().size()==8,"8 recorded notes");check(p.songScores.get(0)==8,"all hits");call("discography",new Class<?>[]{});check(SaveManager.load().takes.get(0).notes().size()==8,"take persisted");call("playTake",new Class<?>[]{Take.class},p.takes.get(0));call("home",new Class<?>[]{});Timer playback=(Timer)field(game,"playback");check(!playback.isRunning(),"navigation stops playback");
                call("job",new Class<?>[]{int.class},0);check(p.world.energy==88,"job booking through UI");call("city",new Class<?>[]{});check(p.world.last[0]==1,"job reservation persisted");game.dispose();}catch(Throwable ex){error.set(ex);}});if(error.get()!=null)throw new AssertionError(error.get());
            System.out.println("GUI smoke test passed: all main views, real SPACE recording, persistence, playback cancellation, job booking.");
        }finally{if(game!=null)edt(()->game.dispose());Files.deleteIfExists(save);Files.deleteIfExists(save.getParent());}
    }
}
