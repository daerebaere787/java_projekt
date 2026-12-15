import javax.sound.sampled.*;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReferenceArray;

/** Optional CC0 recordings. The mixer never substitutes generated noise for a missing track. */
final class MusicLibrary {
    record Track(String file,String title,String author,String source,String remote) {}
    static final Track[] TRACKS={
        new Track("menu.wav","Rock Theme 3","Umplix","https://opengameart.org/content/rock-theme-3","rock_theme_3_loop_.wav"),
        new Track("training.wav","Space Ranger","Nostromo","https://opengameart.org/content/music-loop-strong-downtempo-seamless","space_ranger_seamless_loop.wav"),
        new Track("studio.wav","First Level","Umplix","https://opengameart.org/content/first-level","training_stage.wav"),
        new Track("club.wav","Rock Music","Umplix","https://opengameart.org/content/rock-music-0","umplixs_rock.wav"),
        new Track("stadium.wav","Unchained Destiny","nene","https://opengameart.org/content/unchained-destiny-rock","unchained_destiny_loop.wav")
    };
    private static final AtomicReferenceArray<byte[]> tracks=new AtomicReferenceArray<>(TRACKS.length);
    private static final AtomicReferenceArray<byte[]> bundled=new AtomicReferenceArray<>(TRACKS.length);
    private static volatile boolean loading;
    static Path directory(){return Path.of(System.getProperty("user.home"),".guitar-empire-music");}
    static int forScene(int scene){return scene<0?-1:scene==0?0:scene==1?1:scene==2?2:scene<=8?3:4;}
    static byte[] audio(int scene){int i=forScene(scene);if(i<0)return null; // Only the menu can use an optional imported track; exercises always use calm music.
        byte[] local=i==0?tracks.get(i):null;return local!=null?local:bundled.get(i);}
    static boolean available(){return !Boolean.getBoolean("guitar.empire.safeMode")&&(bundled.get(0)!=null||MusicLibrary.class.getResource("/music/menu.wav")!=null||Files.isRegularFile(Path.of("assets/music/menu.wav")));}
    static String summary(){int n=0;for(int i=0;i<TRACKS.length;i++)if(bundled.get(i)!=null)n++;return "Mitgelieferter Soundtrack: "+n+" / "+TRACKS.length+" Titel geladen";}
    static synchronized void load(){if(Boolean.getBoolean("guitar.empire.safeMode")||loading)return;loading=true;Thread t=new Thread(()->{try{for(int i=0;i<TRACKS.length;i++){
        try{if(bundled.get(i)==null)bundled.set(i,readBundled(i));}catch(Exception e){Main.log("Mitgelieferte Musik fehlt: "+TRACKS[i].file(),e);}
        if(i==0)try{Path p=directory().resolve(TRACKS[i].file());if(Files.isRegularFile(p))tracks.set(i,decode(p));}catch(Exception e){tracks.set(i,null);}
    }}finally{loading=false;}},"music-library");t.setDaemon(true);t.start();}
    static byte[] readBundled(int i)throws IOException,UnsupportedAudioFileException{
        String file=TRACKS[i].file();InputStream raw=MusicLibrary.class.getResourceAsStream("/music/"+file);
        if(raw==null)raw=Files.newInputStream(Path.of("assets","music",file));
        try(InputStream data=raw;BufferedInputStream buf=new BufferedInputStream(data);AudioInputStream in=AudioSystem.getAudioInputStream(buf)){
            AudioFormat f=in.getFormat();if(f.getChannels()!=2||f.getSampleRate()!=44100||f.getSampleSizeInBits()!=16||f.isBigEndian()||!f.getEncoding().equals(AudioFormat.Encoding.PCM_SIGNED))throw new IOException("Ungültiges Musikformat");
            byte[] pcm=in.readAllBytes();if(pcm.length<176400||pcm.length%4!=0)throw new IOException("Musikdatei unvollständig");return pcm;
        }
    }
    /** Convert source WAV to 44.1 kHz signed little endian stereo, using bounded input. */
    static byte[] decode(Path p)throws IOException,UnsupportedAudioFileException{
        if(Files.size(p)>80_000_000)throw new IOException("WAV zu gross");
        try(AudioInputStream in=AudioSystem.getAudioInputStream(p.toFile())){
            AudioFormat f=in.getFormat();int channels=f.getChannels();if(channels<1||channels>2)throw new IOException("Mono/Stereo erforderlich");
            AudioFormat pcm=new AudioFormat(AudioFormat.Encoding.PCM_SIGNED,44100,16,channels,channels*2,44100,false);
            try(AudioInputStream converted=AudioSystem.getAudioInputStream(pcm,in)){
                byte[] raw=converted.readNBytes(44100*4*240);int frames=raw.length/(channels*2);if(frames<4410)throw new IOException("Datei zu kurz");
                byte[] stereo=new byte[frames*4];int peak=0;for(int j=0;j<frames;j++)for(int c=0;c<2;c++){int idx=(j*channels+Math.min(c,channels-1))*2;int v=(short)((raw[idx]&255)|(raw[idx+1]<<8));peak=Math.max(peak,Math.abs(v));int pos=j*4+c*2;stereo[pos]=(byte)v;stereo[pos+1]=(byte)(v>>8);}
                if(peak<64)throw new IOException("WAV ohne hörbaren Inhalt");return stereo;
            }
        }
    }
    private static final java.util.concurrent.atomic.AtomicBoolean installing=new java.util.concurrent.atomic.AtomicBoolean();
    static String install(){if(!installing.compareAndSet(false,true))return "Musikdownload läuft bereits.";try{return download();}finally{installing.set(false);}}
    private static String download(){int success=0;try{Files.createDirectories(directory());HttpClient client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).followRedirects(HttpClient.Redirect.NORMAL).build();for(int i=0;i<1;i++){Track tr=TRACKS[i];Path target=directory().resolve(tr.file()),temp=directory().resolve(tr.file()+".part");try{if(Files.exists(target)){try{tracks.set(i,decode(target));success++;continue;}catch(Exception ignored){}}HttpRequest req=HttpRequest.newBuilder(URI.create("https://opengameart.org/sites/default/files/"+tr.remote())).timeout(Duration.ofSeconds(60)).header("User-Agent","GuitarEmpire/9.0 (CC0 music installer)").build();HttpResponse<InputStream> response=client.send(req,HttpResponse.BodyHandlers.ofInputStream());try(InputStream stream=response.body()){if(response.statusCode()!=200)throw new IOException("HTTP "+response.statusCode());try(OutputStream out=Files.newOutputStream(temp)){byte[] b=new byte[16384];int n,total=0;while((n=stream.read(b))!=-1){total+=n;if(total>80_000_000)throw new IOException("Datei zu gross");out.write(b,0,n);}}}byte[] pcm=decode(temp);Files.move(temp,target,StandardCopyOption.REPLACE_EXISTING);tracks.set(i,pcm);success++;}catch(Exception ex){Files.deleteIfExists(temp);System.err.println(tr.title()+": "+ex.getMessage());}}}catch(Exception ex){return "Download nicht möglich: "+ex.getMessage();}return success==1?"Externe Menümusik bereit.":"Download nicht verfügbar – mitgelieferte Musik bleibt aktiv.";}
    public static void main(String[] args){System.out.println(install());}
}
