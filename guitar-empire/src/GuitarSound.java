import javax.sound.sampled.*;
import java.util.*;

/** One persistent, low-buffer audio stream. Notes are synthesised before gameplay. */
public final class GuitarSound {
    private static final int RATE=44100, BLOCK=256;
    private static final java.util.concurrent.atomic.AtomicReferenceArray<byte[]> BANK=new java.util.concurrent.atomic.AtomicReferenceArray<>(89);
    private static final List<Voice> voices=new ArrayList<>();
    private static volatile String status="Audio wird vorbereitet";
    private static boolean started;
    private static final boolean SAFE=Boolean.getBoolean("guitar.empire.safeMode");
    private static volatile boolean running;
    private static volatile boolean enabled=true;
    private static volatile int scene=0;
    private static volatile double musicGain=.45, guitarGain=.85;
    private static volatile int tone=0;
    private static final java.util.concurrent.atomic.AtomicReferenceArray<byte[]> CRUNCH=new java.util.concurrent.atomic.AtomicReferenceArray<>(89), LEAD=new java.util.concurrent.atomic.AtomicReferenceArray<>(89);
    static void tone(int t){tone=Math.max(0,Math.min(2,t));}
    static int tone(){return tone;}
    static int gearTone(Gear g){return switch(g.shape()){case 2,5,8->2;case 3,4,6,7->1;default->0;};}
    static void backingChord(int root){if(!enabled)return;for(int n:new int[]{root+12,root+15,root+19})add(sample(Math.max(40,Math.min(88,n)),0),.09);}
    static void bass(int midi){if(!enabled)return;byte[] sample=sample(Math.max(40,Math.min(88,midi)),0);add(sample,.30);}
    public static void volume(int music,int guitar){musicGain=music/100.0;guitarGain=guitar/100.0;}
    private static final byte[][] drums={drumSample(false),drumSample(true)};
    static void drum(boolean kick){if(enabled)add(drums[kick?1:0],.5);}
    static byte[] drumSample(boolean kick){byte[] a=new byte[RATE/5*2];Random r=new Random(kick?19:23);for(int i=0;i<a.length/2;i++){double t=i/(double)RATE;double v=kick?Math.sin(2*Math.PI*(50*t+3*(1-Math.exp(-45*t))))*Math.exp(-t*23):(.3*r.nextDouble()-.15+Math.sin(2*Math.PI*180*t)*.45)*Math.exp(-t*30);short q=(short)(v*7000);a[2*i]=(byte)q;a[2*i+1]=(byte)(q>>8);}return a;}
    
    private static final byte[][] clicks={tick(false),tick(true)};
    public static void enable(boolean value){enabled=value;if(!value)stop();}
    public static void scene(int value){scene=value;}
    static byte[] tick(boolean accent){byte[] a=new byte[2200*2];for(int i=0;i<a.length/2;i++){double t=i/(double)RATE;short v=(short)(Math.sin(2*Math.PI*(accent?1700:1100)*t)*Math.exp(-t*100)*11000);a[2*i]=(byte)v;a[2*i+1]=(byte)(v>>8);}return a;}
    public static void click(boolean accent){if(enabled)add(clicks[accent?1:0],.7);}
    private static void add(byte[] data){add(data,1);}
    private static void add(byte[] data,double gain){if(SAFE)return;synchronized(voices){if(voices.size()>=16)voices.remove(0);voices.add(new Voice(data,gain));}}
    private static void overlay(int[] mix,int at,byte[] sample,double gain,int length){int n=Math.min(length,Math.min(sample.length/2,mix.length-at));for(int i=0;i<n;i++)mix[at+i]+=(int)((short)((sample[2*i]&255)|(sample[2*i+1]<<8))*gain*Math.min(1,(n-i)/300.));}

    private static class Voice { final byte[] data; final double gain; int pos; Voice(byte[] data,double gain){this.data=data;this.gain=gain;} }
    /** Stable pitched pluck: harmonics decay at different rates, without a noise excitation. */
    static byte[] synthesize(int midi){
        int count=RATE*3/4;double hz=440*Math.pow(2,(midi-69)/12.0), angle=2*Math.PI*hz/RATE;
        byte[] out=new byte[count*2];double[] amp={.78,.38,.24,.14,.09,.055,.032};double[] decay={2.3,4,6.5,9,12,16,21};
        for(int i=0;i<count;i++){double t=i/(double)RATE,sum=0;for(int k=0;k<amp.length;k++){if(hz*(k+1)>RATE*.45)break;sum+=amp[k]*Math.sin(angle*(k+1)*i+.19*k)*Math.exp(-t*decay[k]);}double env=Math.min(1,i/90.0)*Math.min(1,(count-i)/900.0);short q=(short)(Math.tanh(sum*.9)*23000*env);out[2*i]=(byte)q;out[2*i+1]=(byte)(q>>8);}
        return out;
    }
    static byte[] drive(byte[] src,int mode){byte[] a=new byte[src.length];double prev=0;for(int i=0;i<a.length/2;i++){double x=(short)((src[i*2]&255)|(src[i*2+1]<<8))/14500.0;double val=Math.tanh(x*(mode==1?2.2:4.0));prev=.62*prev+.38*val;short q=(short)((val*(mode==1?.50:.72)+prev*(mode==1?.50:.28))*13000*Math.min(1,(a.length/2-i)/800.));a[i*2]=(byte)q;a[i*2+1]=(byte)(q>>8);}return a;}
    /** Render a digital take independently of the installed audio driver. */
    static byte[] renderTake(Take take){int count=(int)Math.ceil(take.bars()*4*60.0/take.bpm()*RATE)+RATE;int[] mix=new int[count];Map<Integer,byte[]> cache=new HashMap<>();for(int i=0;i<take.notes().size();i++){int note=take.notes().get(i),at=(int)(take.times().get(i)*RATE/1000L);if(at>=count)continue;byte[] sample=cache.computeIfAbsent(note,n->{return sample(n,take.tone());});overlay(mix,at,sample,.7,sample.length/2);}if(take.backing()){int[] chords={0,3,5,7};for(int b=0;b<take.bars()*4;b++){int at=(int)(b*60.0/take.bpm()*RATE);overlay(mix,at,drums[b%2==0?1:0],.6,RATE/5);byte[] bass=sample(take.root()+chords[(b/4)%4],0);overlay(mix,at,bass,.3,RATE/2);}}
        byte[] pcm=new byte[count*2];for(int i=0;i<count;i++){short val=(short)(Math.tanh(mix[i]/24000.0)*26000);pcm[2*i]=(byte)val;pcm[2*i+1]=(byte)(val>>8);}return pcm;}
    static void exportTake(Take take,java.io.File file)throws java.io.IOException{byte[] pcm=renderTake(take);AudioFormat format=new AudioFormat(RATE,16,1,true,false);try(AudioInputStream stream=new AudioInputStream(new java.io.ByteArrayInputStream(pcm),format,pcm.length/2)){AudioSystem.write(stream,AudioFileFormat.Type.WAVE,file);}}
    public static synchronized void warmup(){if(SAFE){status="Abgesicherter Modus: Audio deaktiviert";return;}if(started)return;started=true;running=true;MusicLibrary.load();Thread t=new Thread(GuitarSound::run,"guitar-mixer");t.setDaemon(true);t.start();Thread bank=new Thread(()->{for(int i=40;i<=88;i++)for(int mode=0;mode<3;mode++)sample(i,mode);},"guitar-bank");bank.setDaemon(true);bank.start();}
    public static synchronized void retry(){if(SAFE)return;MusicLibrary.load();if(!running){started=false;warmup();}}
    static byte[] sample(int midi,int sound){var bank=sound==1?CRUNCH:sound==2?LEAD:BANK;byte[] a=bank.get(midi);if(a!=null)return a;try(var in=GuitarSound.class.getResourceAsStream("/guitar/"+sound+"-"+midi+".pcm")){if(in!=null){a=in.readAllBytes();if(a.length==66150){bank.set(midi,a);return a;}}}catch(java.io.IOException ignored){} // Standalone source builds can also locate the data directory.
        try{a=java.nio.file.Files.readAllBytes(java.nio.file.Path.of("assets","guitar",sound+"-"+midi+".pcm"));if(a.length==66150){bank.set(midi,a);return a;}}catch(java.io.IOException ignored){}
        byte[] clean=sound==0?synthesize(midi):sample(midi,0);a=sound==0?clean:drive(clean,sound);bank.set(midi,a);return a;}
    static int value(byte[] pcm,int pos){return (short)((pcm[pos]&255)|(pcm[pos+1]<<8));}
    static int clamp(double v){return (int)Math.max(-32767,Math.min(32767,Math.round(v)));}
    static void put(byte[] data,int pos,int val){data[pos]=(byte)val;data[pos+1]=(byte)(val>>8);}
    /** A testable stereo mixer. Music is ducked beneath note attacks, not allowed to drown them out. */
    static void mixFrame(byte[] out,int pos,int note,int left,int right,double gain,boolean stereo){
        int l=clamp(note+left*gain),r=clamp(note+right*gain);
        if(stereo){put(out,pos,l);put(out,pos+2,r);}else put(out,pos,(l+r)/2);
    }
    private static void run(){running=true;SourceDataLine line=null;
        try{AudioFormat format=new AudioFormat(RATE,16,2,true,false);try{line=AudioSystem.getSourceDataLine(format);line.open(format,4096);}catch(Exception e){if(line!=null)line.close();format=new AudioFormat(RATE,16,1,true,false);line=AudioSystem.getSourceDataLine(format);line.open(format,2048);}line.start();boolean stereo=format.getChannels()==2;int bytes=stereo?4:2;
            status="Audio aktiv · "+(stereo?"Stereo":"Mono")+" · Puffer "+line.getBufferSize()+" Bytes";byte[] block=new byte[BLOCK*bytes];int[] notes=new int[BLOCK];byte[] previous=null, fading=null;int musicPos=0,fadePos=0;double duckGain=1, ramp=1;
            while(true){Arrays.fill(notes,0);synchronized(voices){Iterator<Voice> it=voices.iterator();while(it.hasNext()){Voice v=it.next();for(int i=0;i<BLOCK&&v.pos<v.data.length;i++){notes[i]+=(int)(guitarGain*v.gain*value(v.data,v.pos));v.pos+=2;}if(v.pos>=v.data.length)it.remove();}}
                byte[] music=enabled?MusicLibrary.audio(scene):null;if(music!=previous){fading=enabled?previous:null;fadePos=musicPos;musicPos=0;ramp=0;previous=music;}double duckTarget=1.0;for(int note:notes)if(Math.abs(note)>600){duckTarget=.38;break;}
                for(int i=0;i<BLOCK;i++){int n=enabled?clamp(25000*Math.tanh(notes[i]/25000.0)):0,l=0,r=0;ramp=Math.min(1,ramp+1.0/(RATE*.10));if(music!=null){l=(int)(value(music,musicPos)*ramp);r=(int)(value(music,musicPos+2)*ramp);musicPos=(musicPos+4)%music.length;}if(fading!=null&&ramp<1){l+=(int)(value(fading,fadePos)*(1-ramp));r+=(int)(value(fading,fadePos+2)*(1-ramp));fadePos=(fadePos+4)%fading.length;}else fading=null;duckGain+=(duckTarget-duckGain)*(duckTarget<duckGain?.010:.00012);mixFrame(block,i*bytes,n,l,r,enabled?musicGain*.85*duckGain:0,stereo);}
                // Blocking write is the clock. No polling available() or busy-waiting on driver-specific buffers.
                int sent=0;while(sent<block.length){int n=line.write(block,sent,block.length-sent);if(n<=0)throw new IllegalStateException("Audioausgabe unterbrochen");sent+=n;}
            }
        }catch(Exception e){status="Kein Audioausgang: "+e.getClass().getSimpleName();Main.log(status,e);}finally{if(line!=null)line.close();running=false;}
    }
    public static String status(){return status;}
    public static void play(int midi){if(SAFE)return;warmup();if(!enabled||midi<40||midi>88)return;add(sample(midi,tone));}
    public static void stop(){synchronized(voices){voices.clear();}}
}
