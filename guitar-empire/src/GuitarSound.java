import javax.sound.sampled.*;
import java.util.*;

/** One persistent, low-buffer audio stream. Notes are synthesised before gameplay. */
public final class GuitarSound {
    private static final int RATE=44100, BLOCK=128;
    private static final java.util.concurrent.atomic.AtomicReferenceArray<byte[]> BANK=new java.util.concurrent.atomic.AtomicReferenceArray<>(89);
    private static final List<Voice> voices=new ArrayList<>();
    private static volatile String status="Audio wird vorbereitet";
    private static boolean started;
    private static volatile boolean enabled=true;
    private static volatile int scene=0;
    private static volatile double musicGain=.45, guitarGain=.85;
    private static volatile int tone=0;
    private static final java.util.concurrent.atomic.AtomicReferenceArray<byte[]> CRUNCH=new java.util.concurrent.atomic.AtomicReferenceArray<>(89), LEAD=new java.util.concurrent.atomic.AtomicReferenceArray<>(89);
    static void tone(int t){tone=Math.max(0,Math.min(2,t));}
    static int tone(){return tone;}
    static int gearTone(Gear g){return switch(g.shape()){case 2,5,8->2;case 3,4,6,7->1;default->0;};}
    static void bass(int midi){if(!enabled)return;byte[] sample=BANK.get(Math.max(40,Math.min(88,midi)));if(sample!=null)add(sample,.30);}
    public static void volume(int music,int guitar){musicGain=music/100.0;guitarGain=guitar/100.0;}
    private static final byte[][] drums={drumSample(false),drumSample(true)};
    static void drum(boolean kick){if(enabled)add(drums[kick?1:0]);}
    static byte[] drumSample(boolean kick){byte[] a=new byte[RATE/5*2];Random r=new Random(kick?19:23);for(int i=0;i<a.length/2;i++){double t=i/(double)RATE;double v=kick?Math.sin(2*Math.PI*(50*t+3*(1-Math.exp(-45*t))))*Math.exp(-t*23):(.8*r.nextDouble()-.4+Math.sin(2*Math.PI*180*t)*.2)*Math.exp(-t*30);short q=(short)(v*7000);a[2*i]=(byte)q;a[2*i+1]=(byte)(q>>8);}return a;}
    private static final java.util.concurrent.atomic.AtomicReferenceArray<byte[]> loops=new java.util.concurrent.atomic.AtomicReferenceArray<>(14);
    private static final byte[][] clicks={tick(false),tick(true)};
    public static void enable(boolean value){enabled=value;if(!value)stop();}
    public static void scene(int value){scene=value;}
    static byte[] tick(boolean accent){byte[] a=new byte[2200*2];for(int i=0;i<a.length/2;i++){double t=i/(double)RATE;short v=(short)(Math.sin(2*Math.PI*(accent?1700:1100)*t)*Math.exp(-t*100)*11000);a[2*i]=(byte)v;a[2*i+1]=(byte)(v>>8);}return a;}
    public static void click(boolean accent){if(enabled)add(clicks[accent?1:0]);}
    private static void add(byte[] data){add(data,1);}
    private static void add(byte[] data,double gain){synchronized(voices){if(voices.size()>=16)voices.remove(0);voices.add(new Voice(data,gain));}}
    static byte[] music(int mode){
        int[] bpms={96,72,82,92,106,88,120,115,124,112,136,128,144,104};int bpm=bpms[Math.floorMod(mode,bpms.length)];int step=RATE*60/bpm/4;int[] roots=mode%3==0?new int[]{40,43,45,38}:mode%3==1?new int[]{45,48,43,40}:new int[]{38,41,43,45};int[] riff=mode%2==0?new int[]{0,7,12,7,3,5,10,7}:new int[]{0,0,7,3,0,5,7,10};
        int[] mix=new int[step*64];Map<Integer,byte[]> cache=new HashMap<>();Random random=new Random(777+mode);
        for(int n=0;n<64;n++){int root=roots[n/16];int bass=root<40?root+12:root;int pos=n*step;if(n%4==0||mode>=6&&n%4==2){overlay(mix,pos,cache.computeIfAbsent(bass,GuitarSound::synthesize),.36,step*4);if(n%8==0)overlay(mix,pos,drums[1],.53,step*4);else if(n%8==4)overlay(mix,pos,drums[0],.64,step*4);}if(n%2==0){int pitch=root+12+riff[(n/2+mode)%8];overlay(mix,pos,cache.computeIfAbsent(pitch,GuitarSound::synthesize),mode==1?.21:.31,step*3);if(n%8==0)overlay(mix,pos,cache.computeIfAbsent(pitch+7,GuitarSound::synthesize),.16,step*4);for(int k=0;k<Math.min(step,2200);k++)mix[pos+k]+=(int)((random.nextDouble()*2-1)*480*Math.exp(-k/420.));}}
        byte[] out=new byte[mix.length*2];for(int i=0;i<mix.length;i++){short v=(short)(Math.tanh(mix[i]/18000.0)*15500*Math.min(1,i/300.)*Math.min(1,(mix.length-i)/500.));out[2*i]=(byte)v;out[2*i+1]=(byte)(v>>8);}return out;
    }
    private static void overlay(int[] mix,int at,byte[] sample,double gain,int length){int n=Math.min(length,Math.min(sample.length/2,mix.length-at));for(int i=0;i<n;i++)mix[at+i]+=(int)((short)((sample[2*i]&255)|(sample[2*i+1]<<8))*gain*Math.min(1,(n-i)/300.));}

    private static class Voice { final byte[] data; final double gain; int pos; Voice(byte[] data,double gain){this.data=data;this.gain=gain;} }
    static byte[] synthesize(int midi){
        int count=RATE*3/4;double hz=440*Math.pow(2,(midi-69)/12.0), period=RATE/hz;
        int delay=Math.max(2,(int)Math.round(period-.5));double[] ring=new double[delay];Random rand=new Random(999+midi);for(int i=0;i<delay;i++)ring[i]=rand.nextDouble()*2-1;
        byte[] out=new byte[count*2];double low=0;int idx=0;
        for(int i=0;i<count;i++){double raw=ring[idx];int next=(idx+1)%delay;ring[idx]=(.5*raw+.5*ring[next])*(.9985-.001*(midi-40)/48.);idx=next;low=.89*low+.11*raw;double tone=Math.tanh((raw*.75+low*.9)*2.1)*Math.exp(-i/(RATE*1.8));short q=(short)(tone*14500*Math.min(1,i/24.)*Math.min(1,(count-i)/1100.));out[2*i]=(byte)q;out[2*i+1]=(byte)(q>>8);}
        return out;
    }
    static byte[] drive(byte[] src,int mode){byte[] a=new byte[src.length];double prev=0;for(int i=0;i<a.length/2;i++){double x=(short)((src[i*2]&255)|(src[i*2+1]<<8))/14500.0;double val=Math.tanh(x*(mode==1?2.2:4.0));prev=.62*prev+.38*val;short q=(short)((val*(mode==1?.50:.72)+prev*(mode==1?.50:.28))*13000*Math.min(1,(a.length/2-i)/800.));a[i*2]=(byte)q;a[i*2+1]=(byte)(q>>8);}return a;}
    /** Render a digital take independently of the installed audio driver. */
    static byte[] renderTake(Take take){int count=(int)Math.ceil(take.bars()*4*60.0/take.bpm()*RATE)+RATE;int[] mix=new int[count];Map<Integer,byte[]> cache=new HashMap<>();for(int i=0;i<take.notes().size();i++){int note=take.notes().get(i),at=(int)(take.times().get(i)*RATE/1000L);if(at>=count)continue;byte[] sample=cache.computeIfAbsent(note,n->{byte[] clean=synthesize(n);return take.tone()==0?clean:drive(clean,take.tone());});overlay(mix,at,sample,.7,sample.length/2);}if(take.backing()){int[] chords={0,3,5,7};for(int b=0;b<take.bars()*4;b++){int at=(int)(b*60.0/take.bpm()*RATE);overlay(mix,at,drums[b%2==0?1:0],.6,RATE/5);byte[] bass=synthesize(take.root()+chords[(b/4)%4]);overlay(mix,at,bass,.3,RATE/2);}}
        byte[] pcm=new byte[count*2];for(int i=0;i<count;i++){short val=(short)(Math.tanh(mix[i]/24000.0)*26000);pcm[2*i]=(byte)val;pcm[2*i+1]=(byte)(val>>8);}return pcm;}
    static void exportTake(Take take,java.io.File file)throws java.io.IOException{byte[] pcm=renderTake(take);AudioFormat format=new AudioFormat(RATE,16,1,true,false);try(AudioInputStream stream=new AudioInputStream(new java.io.ByteArrayInputStream(pcm),format,pcm.length/2)){AudioSystem.write(stream,AudioFileFormat.Type.WAVE,file);}}
    public static synchronized void warmup(){if(started)return;started=true;Thread t=new Thread(GuitarSound::run,"guitar-mixer");t.setDaemon(true);t.setPriority(Thread.MAX_PRIORITY-1);t.start();}
    private static void run(){
        try{for(int i=40;i<=88;i++){byte[] sample=synthesize(i);BANK.set(i,sample);CRUNCH.set(i,drive(sample,1));LEAD.set(i,drive(sample,2));}
            AudioFormat format=new AudioFormat(RATE,16,1,true,false);
            try(SourceDataLine line=AudioSystem.getSourceDataLine(format)){line.open(format,1024);line.start();Thread musicBuilder=new Thread(()->{for(int i=0;i<loops.length();i++)loops.set(i,music(i));},"music-preload");musicBuilder.setDaemon(true);musicBuilder.start();status="Audio aktiv (Puffer "+line.getBufferSize()+" Bytes)";byte[] block=new byte[BLOCK*2];int[] mix=new int[BLOCK]; int lastScene=-99, musicPos=0;
                while(true){Arrays.fill(mix,0);synchronized(voices){Iterator<Voice> it=voices.iterator();while(it.hasNext()){Voice v=it.next();for(int i=0;i<BLOCK&&v.pos<v.data.length;i++){mix[i]+=(int)(guitarGain*v.gain*(short)((v.data[v.pos]&255)|(v.data[v.pos+1]<<8)));v.pos+=2;}if(v.pos>=v.data.length)it.remove();}}
                    int current=scene;if(current!=lastScene){musicPos=0;lastScene=current;}if(enabled&&current>=0&&current<loops.length()&&loops.get(current)!=null){byte[] m=loops.get(current);for(int i=0;i<BLOCK;i++){mix[i]+=(int)(musicGain*(short)((m[musicPos]&255)|(m[musicPos+1]<<8)));musicPos=(musicPos+2)%m.length;}} 
                    for(int i=0;i<BLOCK;i++){int s=Math.max(-32768,Math.min(32767,mix[i]));block[2*i]=(byte)s;block[2*i+1]=(byte)(s>>8);}// Some drivers allocate more than the requested buffer. Keep the queue small.
                    int limit=Math.min(line.getBufferSize(),2048);while(line.getBufferSize()-line.available()>Math.max(0,limit-block.length)){java.util.concurrent.locks.LockSupport.parkNanos(500_000);}
                    line.write(block,0,block.length);
                }
            }
        }catch(Exception e){status="Kein Audioausgang verfügbar";}
    }
    public static String status(){return status;}
    public static void play(int midi){warmup();if(!enabled||midi<40||midi>88)return;byte[] data=(tone==1?CRUNCH:tone==2?LEAD:BANK).get(midi);if(data==null)data=BANK.get(midi);if(data==null)return;add(data);}
    public static void stop(){synchronized(voices){voices.clear();}}
}
