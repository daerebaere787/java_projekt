import javax.sound.sampled.*;
import java.util.Random;
import java.util.concurrent.*;

/** A short plucked-string waveform; no external sound files required. */
public final class GuitarSound {
    private static final ExecutorService AUDIO = Executors.newSingleThreadExecutor(r -> { Thread t=new Thread(r,"guitar-audio");t.setDaemon(true);return t; });
    private static volatile Clip current;
    private static final java.util.concurrent.atomic.AtomicLong sequence = new java.util.concurrent.atomic.AtomicLong();
    static byte[] synthesize(int midi) {
        int rate=44100, count=rate*3/4;
        double frequency=440*Math.pow(2,(midi-69)/12.0);
        int period=Math.max(2,(int)Math.round(rate/frequency));
        double[] buffer=new double[period]; Random random=new Random(midi);
        for(int i=0;i<period;i++)buffer[i]=random.nextDouble()*2-1;
        byte[] pcm=new byte[count*2];
        for(int i=0;i<count;i++){
            int j=i%period; double v=buffer[j]; buffer[j]=.996*(v+buffer[(j+1)%period])/2;
            double envelope=Math.min(1,i/100.0)*Math.min(1,(count-i)/1200.0);
            short sample=(short)(Math.tanh(v*2.2)*12000*envelope);
            pcm[2*i]=(byte)sample; pcm[2*i+1]=(byte)(sample>>8);
        }
        return pcm;
    }
    public static void play(int midi) {
        long id=sequence.incrementAndGet();
        AUDIO.execute(()->{ if(id!=sequence.get())return; try {
            if(current!=null){current.stop();current.close();current=null;}
            byte[] data=synthesize(midi); Clip clip=AudioSystem.getClip();
            try { clip.open(new AudioFormat(44100,16,1,true,false),data,0,data.length); current=clip; clip.start(); }
            catch(Exception e){clip.close();}
        }catch(Exception ignored){ /* Game remains playable without an audio device. */ }});
    }
    public static void stop(){sequence.incrementAndGet();AUDIO.execute(()->{if(current!=null){current.stop();current.close();current=null;}});}
}
