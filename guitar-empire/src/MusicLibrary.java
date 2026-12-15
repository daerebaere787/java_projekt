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
    private static volatile boolean loading;
    static Path directory(){return Path.of(System.getProperty("user.home"),".guitar-empire-music");}
    static int forScene(int scene){return scene<0?-1:scene==0?0:scene==1?1:scene==2?2:scene<=5?3:scene<=8?0:4;}
    static byte[] audio(int scene){int i=forScene(scene);return i<0?null:tracks.get(i);}
    static boolean available(){for(int i=0;i<TRACKS.length;i++)if(tracks.get(i)!=null||Files.isRegularFile(directory().resolve(TRACKS[i].file())))return true;return false;}
    static String summary(){int n=0;for(int i=0;i<TRACKS.length;i++)if(tracks.get(i)!=null)n++;return "Soundtrack: "+n+" / "+TRACKS.length+" Titel geladen";}
    static synchronized void load(){if(loading)return;loading=true;Thread t=new Thread(()->{try{for(int i=0;i<TRACKS.length;i++)try{Path p=directory().resolve(TRACKS[i].file());if(Files.isRegularFile(p))tracks.set(i,decode(p));}catch(Exception e){tracks.set(i,null);}}finally{loading=false;}},"music-library");t.setDaemon(true);t.start();}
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
    static synchronized String install(){int success=0;try{Files.createDirectories(directory());HttpClient client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).followRedirects(HttpClient.Redirect.NORMAL).build();for(int i=0;i<TRACKS.length;i++){Track tr=TRACKS[i];Path target=directory().resolve(tr.file()),temp=directory().resolve(tr.file()+".part");try{if(Files.exists(target)){try{tracks.set(i,decode(target));success++;continue;}catch(Exception ignored){}}HttpRequest req=HttpRequest.newBuilder(URI.create("https://opengameart.org/sites/default/files/"+tr.remote())).timeout(Duration.ofSeconds(60)).header("User-Agent","GuitarEmpire/7.0 (CC0 music installer)").build();HttpResponse<InputStream> response=client.send(req,HttpResponse.BodyHandlers.ofInputStream());try(InputStream stream=response.body()){if(response.statusCode()!=200)throw new IOException("HTTP "+response.statusCode());try(OutputStream out=Files.newOutputStream(temp)){byte[] b=new byte[16384];int n,total=0;while((n=stream.read(b))!=-1){total+=n;if(total>80_000_000)throw new IOException("Datei zu gross");out.write(b,0,n);}}}byte[] pcm=decode(temp);Files.move(temp,target,StandardCopyOption.REPLACE_EXISTING);tracks.set(i,pcm);success++;}catch(Exception ex){Files.deleteIfExists(temp);System.err.println(tr.title()+": "+ex.getMessage());}}}catch(Exception ex){return "Download nicht möglich: "+ex.getMessage();}return success+" / "+TRACKS.length+" Musiktitel bereit"+(success<TRACKS.length?" – bei Bedarf erneut versuchen.":" – jetzt hörbar.");}
    public static void main(String[] args){System.out.println(install());}
}
