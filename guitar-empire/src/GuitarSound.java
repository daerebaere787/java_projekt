import javax.sound.sampled.*;
import java.util.*;

/** One persistent, low-buffer audio stream. Notes are synthesised before gameplay. */
public final class GuitarSound {
    private static final int RATE=44100, BLOCK=128;
    private static final java.util.concurrent.atomic.AtomicReferenceArray<byte[]> BANK=new java.util.concurrent.atomic.AtomicReferenceArray<>(89);
    private static final List<Voice> voices=new ArrayList<>();
    private static volatile String status="Audio wird vorbereitet";
    private static boolean started;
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
            try(SourceDataLine line=AudioSystem.getSourceDataLine(format)){line.open(format,1024);line.start();status="Audio aktiv (Puffer "+line.getBufferSize()+" Bytes)";byte[] block=new byte[BLOCK*2];int[] mix=new int[BLOCK];
                while(true){Arrays.fill(mix,0);synchronized(voices){Iterator<Voice> it=voices.iterator();while(it.hasNext()){Voice v=it.next();for(int i=0;i<BLOCK&&v.pos<v.data.length;i++){mix[i]+=(short)((v.data[v.pos]&255)|(v.data[v.pos+1]<<8));v.pos+=2;}if(v.pos>=v.data.length)it.remove();}}
                    for(int i=0;i<BLOCK;i++){int s=Math.max(-32768,Math.min(32767,mix[i]));block[2*i]=(byte)s;block[2*i+1]=(byte)(s>>8);}line.write(block,0,block.length);
                }
            }
        }catch(Exception e){status="Kein Audioausgang verfügbar";}
    }
    public static String status(){return status;}
    public static void play(int midi){warmup();if(midi<40||midi>88)return;byte[] data=BANK.get(midi);if(data==null)return;synchronized(voices){if(voices.size()>=8)voices.remove(0);voices.add(new Voice(data));}}
    public static void stop(){synchronized(voices){voices.clear();}}
}
