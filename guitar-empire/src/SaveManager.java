import java.io.*;
import java.nio.file.*;
import java.util.Properties;
public final class SaveManager {
    private static final Path FILE = Path.of(System.getProperty("user.home"), ".guitar-empire.properties");
    static void save(Player p) throws IOException {
        try(OutputStream out=Files.newOutputStream(FILE)) { p.data().store(out,"Guitar Empire"); }
    }
    static Player load() throws IOException {
        if(!Files.exists(FILE)) return new Player();
        Properties p=new Properties();
        try(InputStream in=Files.newInputStream(FILE)) { p.load(in); }
        return Player.from(p);
    }
}
