import javax.swing.*;
import java.awt.GraphicsEnvironment;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.Arrays;

public class Main {
    private static final Path LOG=Path.of(System.getProperty("user.home"),"guitar-empire-startup.log");
    static synchronized void log(String message,Throwable error){
        System.err.println(message);
        if(error!=null)error.printStackTrace();
        try(PrintWriter out=new PrintWriter(Files.newBufferedWriter(LOG,StandardCharsets.UTF_8,StandardOpenOption.CREATE,StandardOpenOption.APPEND))){
            out.println(Instant.now()+" | "+message);if(error!=null)error.printStackTrace(out);
        }catch(Exception ignored){}
    }
    public static void main(String[] args){
        boolean safe=Arrays.asList(args).contains("--safe-mode");
        if(safe)System.setProperty("guitar.empire.safeMode","true");
        log("Guitar Empire 9.0 | Java "+System.getProperty("java.version")+" | "+System.getProperty("os.name")+" | safe mode: "+safe,null);
        Thread.setDefaultUncaughtExceptionHandler((t,e)->log("Unbehandelter Fehler: "+t.getName(),e));
        SwingUtilities.invokeLater(()->{
            try{
                Theme.install();
                Game game=new Game();
                game.setVisible(true);
                log("Spielfenster geöffnet",null);
                if(!safe){Thread audio=new Thread(()->{try{GuitarSound.warmup();}catch(Throwable e){log("Audio konnte nicht gestartet werden",e);}},"audio-startup");audio.setDaemon(true);audio.start();}
            }catch(Throwable e){
                log("Start fehlgeschlagen",e);
                if(!GraphicsEnvironment.isHeadless())JOptionPane.showMessageDialog(null,"Guitar Empire konnte nicht gestartet werden.\n"+e+"\nFehlerprotokoll: "+LOG,"Startfehler",JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
