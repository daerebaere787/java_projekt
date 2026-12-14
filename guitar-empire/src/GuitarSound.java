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
    private static final java.util.concurrent.atomic.AtomicReferenceArray<byte[]> loops=new java.util.concurrent.atomic.AtomicReferenceArray<>(14);
    private static final byte[][] clicks={tick(false),tick(true)};
    public static void enable(boolean value){enabled=value;if(!value)stop();}
    public static void scene(int value){scene=value;}
    static byte[] tick(boolean accent){byte[] a=new byte[2200*2];for(int i=0;i<a.length/2;i++){double t=i/(double)RATE;short v=(short)(Math.sin(2*Math.PI*(accent?1700:1100)*t)*Math.exp(-t*100)*11000);a[2*i]=(byte)v;a[2*i+1]=(byte)(v>>8);}return a;}
    public static void click(boolean accent){if(enabled)add(clicks[accent?1:0]);}
    private static void add(byte[] data){synchronized(voices){if(voices.size()>=12)voices.remove(0);voices.add(new Voice(data));}}
    static byte[] music(int mode){int bpm=mode==0?94:mode==1?76:mode==2?68:95+(mode-3)*4;int step=RATE*60/bpm/2;byte[] out=new byte[step*32*2];int[] roots={40,43,45,38};int[] riff={0,7,12,7,3,7,10,7};for(int i=0;i<out.length/2;i++){int n=i/step, pos=i%step;double t=pos/(double)RATE;int root=roots[(n/8+mode)%4];double f=440*Math.pow(2,(root-69)/12.);double lead=440*Math.pow(2,(root+12+riff[(n+mode)%8]-69)/12.);double bass=Math.sin(2*Math.PI*f*t)*Math.exp(-t*5);double guitar=Math.tanh(1.8*(Math.sin(2*Math.PI*lead*t)+.4*Math.sin(4*Math.PI*lead*t)))*Math.exp(-t*8);double drum=(n%4==0?Math.sin(2*Math.PI*(65*t+4*(1-Math.exp(-40*t))))*Math.exp(-t*24):n%4==2?Math.sin(i*12.9898)*Math.exp(-t*35):0);double hat=Math.sin(i*78.233)*Math.exp(-t*65);double fade=Math.min(1,pos/100.0)*Math.min(1,(step-pos)/200.0);short v=(short)((bass*1000+guitar*(mode==1?400:850)+drum*1300+hat*240)*fade);out[i*2]=(byte)v;out[i*2+1]=(byte)(v>>8);}return out;}

    private static class Voice { final byte[] data; int pos; Voice(byte[] data){this.data=data;} }
    static byte[] synthesize(int midi){
        int count=RATE*3/4; double hz=440*Math.pow(2,(midi-69)/12.0); byte[] out=new byte[count*2];
        for(int i=0;i<count;i++){double t=i/(double)RATE, phase=2*Math.PI*hz*t;
            double v=(Math.sin(phase)+.48*Math.sin(2*phase)*Math.exp(-5*t)+.28*Math.sin(3*phase)*Math.exp(-9*t)+.13*Math.sin(5*phase)*Math.exp(-12*t))*Math.exp(-5*t)*Math.min(1,i/70.0)*Math.min(1,(count-i)/800.0);
            short s=(short)(Math.tanh(v)*11000);out[i*2]=(byte)s;out[i*2+1]=(byte)(s>>8);
        }return out;
    }
    public static synchronized void warmup(){if(started)return;started=true;Thread t=new Thread(GuitarSound::run,"guitar-mixer");t.setDaemon(true);t.start();}
    private static void run(){
        try{for(int i=40;i<=88;i++)BANK.set(i,synthesize(i));
            AudioFormat format=new AudioFormat(RATE,16,1,true,false);
            try(SourceDataLine line=AudioSystem.getSourceDataLine(format)){line.open(format,1024);line.start();Thread musicBuilder=new Thread(()->{for(int i=0;i<loops.length();i++)loops.set(i,music(i));},"music-preload");musicBuilder.setDaemon(true);musicBuilder.start();status="Audio aktiv (Puffer "+line.getBufferSize()+" Bytes)";byte[] block=new byte[BLOCK*2];int[] mix=new int[BLOCK]; int lastScene=-99, musicPos=0;
                while(true){Arrays.fill(mix,0);synchronized(voices){Iterator<Voice> it=voices.iterator();while(it.hasNext()){Voice v=it.next();for(int i=0;i<BLOCK&&v.pos<v.data.length;i++){mix[i]+=(short)((v.data[v.pos]&255)|(v.data[v.pos+1]<<8));v.pos+=2;}if(v.pos>=v.data.length)it.remove();}}
                    int current=scene;if(current!=lastScene){musicPos=0;lastScene=current;}if(enabled&&current>=0&&current<loops.length()&&loops.get(current)!=null){byte[] m=loops.get(current);for(int i=0;i<BLOCK;i++){mix[i]+=(short)((m[musicPos]&255)|(m[musicPos+1]<<8));musicPos=(musicPos+2)%m.length;}} 
                    for(int i=0;i<BLOCK;i++){int s=Math.max(-32768,Math.min(32767,mix[i]));block[2*i]=(byte)s;block[2*i+1]=(byte)(s>>8);}line.write(block,0,block.length);
                }
            }
        }catch(Exception e){status="Kein Audioausgang verfügbar";}
    }
    public static String status(){return status;}
    public static void play(int midi){warmup();if(!enabled||midi<40||midi>88)return;byte[] data=BANK.get(midi);if(data==null)return;synchronized(voices){if(voices.size()>=8)voices.remove(0);voices.add(new Voice(data));}}
    public static void stop(){synchronized(voices){voices.clear();}}
}
