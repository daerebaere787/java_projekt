import java.util.*;
import java.nio.file.*;
import javax.sound.sampled.*;
import java.awt.event.*;
public class Version7Test {
 static int n; static void check(boolean b,String msg){n++;if(!b)throw new AssertionError(msg);}
 public static void main(String[] args)throws Exception{
  Random r=new Random(7);
  for(int v=0;v<10;v++){int count=Curriculum.strings(v);check(count==Math.min(6,2+v/2),"string progression");for(int q=0;q<100;q++){Question x=Question.forRound(r,v,q,Venue.ALL[v].maxFret());check(x.string>=6-count,"question stays within current strings");if(v==0)check(!x.expected.contains("#"),"first stage natural notes");}}
  int[] clicks={0};BoardView b=new BoardView((s,f)->clicks[0]++);b.setSize(900,280);b.restrictStrings(2);b.configure(4,false,-1,-1);check(!b.stringActive(3)&&b.stringActive(4)&&b.stringActive(5),"locked strings");b.dispatchEvent(new MouseEvent(b,MouseEvent.MOUSE_PRESSED,0,0,100,56,1,false));check(clicks[0]==0,"locked click ignored");b.dispatchEvent(new MouseEvent(b,MouseEvent.MOUSE_PRESSED,0,0,100,172,1,false));check(clicks[0]==1,"low string click accepted");
  for(int i=0;i<3;i++)for(int midi=40;midi<=88;midi++){byte[] pcm=GuitarSound.sample(midi,i);check(pcm.length==66150,"sample size");int peak=0;long power=0;for(int j=0;j<pcm.length;j+=2){int v=GuitarSound.value(pcm,j);peak=Math.max(peak,Math.abs(v));power+=(long)v*v;}check(peak>=1000&&peak<=32767&&power>1_000_000,"audible sample");check(!Arrays.equals(pcm,GuitarSound.synthesize(midi)),"real soundfont sample not fallback");}
  byte[] mixed=new byte[4];GuitarSound.mixFrame(mixed,0,12000,2000,-2000,.5,true);check(GuitarSound.value(mixed,0)==13000&&GuitarSound.value(mixed,2)==11000,"stereo mix preserves note");GuitarSound.mixFrame(mixed,0,-12000,0,0,.5,true);check(GuitarSound.value(mixed,0)==-12000,"signed PCM");
  for(int channels=1;channels<=2;channels++){Path p=Files.createTempFile("ge7-test", ".wav");try{int rate=48000;byte[] raw=new byte[rate*channels*2];for(int j=0;j<rate;j++)for(int c=0;c<channels;c++)GuitarSound.put(raw,(j*channels+c)*2,(int)(10000*Math.sin(j*.05)));AudioFormat fmt=new AudioFormat(rate,16,channels,true,false);try(AudioInputStream in=new AudioInputStream(new java.io.ByteArrayInputStream(raw),fmt,rate)){AudioSystem.write(in,AudioFileFormat.Type.WAVE,p.toFile());}byte[] stereo=MusicLibrary.decode(p);check(stereo.length>=44100*4-32&&stereo.length<=44100*4+32,"resample music to stereo");}finally{Files.deleteIfExists(p);}}
  check(MusicLibrary.forScene(-1)==-1&&MusicLibrary.forScene(0)!=MusicLibrary.forScene(1)&&MusicLibrary.forScene(2)!=MusicLibrary.forScene(10),"music scene change");
  Player p=new Player();p.correct=10;p.attempts=10;check(p.plan.select(p,0),"choose goal");check(!p.plan.select(p,1)&&!p.plan.claim(p),"no goal replacement or early reward");p.correct+=6;p.attempts+=6;int money=p.money;check(p.plan.claim(p)&&p.money==money+45&&!p.plan.claim(p),"reward exactly once");Player saved=Player.from(p.data());check(saved.plan.claimed&&saved.plan.choice==0&&saved.plan.progress(saved)==6,"goal persistence");saved.world.nextDay(saved);check(saved.plan.select(saved,2),"new day goal");
  System.out.println(n+" v7 checks passed");
 }
}
