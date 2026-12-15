import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public final class SaveManager {
    private static Path file = Path.of(System.getProperty("user.home"), ".guitar-empire.properties");
    /** Nur für Tests: anderer Speicherort. */
    static void useFile(Path path) { file = path; }
    static Path file() { return file; }

    /** Schreibt erst in eine Temp-Datei und tauscht sie dann aus, damit ein Absturz den Spielstand nicht zerstört. */
    static void save(Player p) throws IOException {
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        try (OutputStream out = Files.newOutputStream(tmp)) { p.data().store(out, "Guitar Empire"); }
        try { Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
        catch (AtomicMoveNotSupportedException e) { Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING); }
    }

    static Player load() throws IOException {
        if (!Files.exists(file)) return new Player();
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) { p.load(in); }
        try { return Player.from(p); }
        catch (RuntimeException e) { throw new CorruptSaveException(e.getMessage(), e); }
    }

    /** Beschädigte Datei beiseite legen, damit sie vom nächsten Speichern nicht überschrieben wird. */
    static Path backupCorrupt() throws IOException {
        Path bak = file.resolveSibling(file.getFileName() + ".defekt");
        Files.move(file, bak, StandardCopyOption.REPLACE_EXISTING);
        return bak;
    }

    static final class CorruptSaveException extends IOException {
        CorruptSaveException(String m, Throwable cause) { super(m, cause); }
    }
}
