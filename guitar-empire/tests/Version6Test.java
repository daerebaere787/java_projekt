import java.util.*;
import java.awt.image.BufferedImage;

/** Regression tests for the open career, new rhythm patterns, studio takes and audio. */
public class Version6Test {
    static int n;
    static void check(boolean ok,String name){n++;if(!ok)throw new AssertionError(name);}
    public static void main(String[] args)throws Exception{
        Player p=new Player();World w=p.world;
        check(Gear.CATALOG.length==32,"32 guitars");
        check(Gear.CATALOG[4].name().equals("Libson Des Pablo"),"existing ids preserved");
        check(w.can(World.JOBS[0],0,p),"starter job available");
        check(!w.can(World.JOBS[7],7,p),"high reputation jobs locked");
        check(w.begin(0,p)&&w.energy==88,"energy cost");
        check(!w.begin(0,p),"no repeated job same day");
        w.finish(0,p,8);check(p.money==195&&w.reputation==3&&w.completed==1,"rewards");
        check(w.begin(1,p),"rival unlocked");w.finish(1,p,8);check(w.pending==1,"crew choice unlocked");
        int rep=w.reputation;w.decide(p,true);check(w.reputation==rep+5&&w.pending==0&&w.decisions==1,"choice has consequences");
        w.rest();check(w.day==2&&w.energy==100&&w.can(World.JOBS[0],0,p),"rest and new offers");
        w.identity=2;check(w.begin(2,p),"coffee job");int before=p.fans;w.finish(2,p,8);check(p.fans-before==25,"indie style fan bonus");
        w.identity=1;w.rest();check(w.begin(0,p),"live job");before=p.money;w.finish(0,p,8);check(p.money-before==109,"live style money bonus");
        w.identity=3;w.rest();w.begin(0,p);before=w.reputation;w.finish(0,p,8);check(w.reputation-before==5,"metal style reputation bonus");
        int completed=w.completed;w.rest();w.begin(0,p);w.finish(0,p,2);check(w.completed==completed,"failure not rewarded as success");
        p.wins[0]=1;p.xp=1000;p.fans=300;w.reputation=15;p.band[1]=true;check(p.unlocked(3),"alternative unlock via reputation");
        Player arcPlayer=new Player();World arc=arcPlayer.world;arc.identity=2;arc.completed=2;arc.reputation=8;
        check(arc.arcReady(arcPlayer)&&arc.advanceArc(arcPlayer,true)&&arc.arcChoice==1&&arcPlayer.route==2,"indie episode choice");
        check(!arc.arcReady(arcPlayer),"indie episode requires recording");arcPlayer.addSong("Demo",8);check(arc.arcReady(arcPlayer)&&arc.advanceArc(arcPlayer,true),"indie episode with song");
        arc.reputation=28;check(arc.advanceArc(arcPlayer,false),"third episode alternative");arc.reputation=45;check(arc.advanceArc(arcPlayer,true)&&arc.arcEnding==1&&!arc.arcReady(arcPlayer),"independent ending");
        Player alternate=new Player();alternate.world.identity=1;alternate.world.completed=2;alternate.world.reputation=14;
        check(alternate.world.advanceArc(alternate,false)&&alternate.route==1&&alternate.world.arcChoice==2,"club episode route");check(alternate.world.advanceArc(alternate,false),"club episode condition");
        alternate.world.reputation=45;alternate.world.advanceArc(alternate,false);alternate.world.advanceArc(alternate,false);check(alternate.world.arcEnding==2,"tour ending");
        check(arc.stock(arcPlayer)&&arc.merch==20,"merch stock");int cash=arcPlayer.money;check(arc.sellMerch(arcPlayer,4)==60&&arc.merch==16&&arcPlayer.money==cash+60,"merch sale");cash=arcPlayer.money;arc.nextDay(arcPlayer);check(arc.royalties>0&&arcPlayer.money>cash,"streaming revenue");
        Player arcSave=Player.from(arcPlayer.data());check(arcSave.world.arc==4&&arcSave.world.arcChoice==1&&arcSave.world.arcEnding==1&&arcSave.world.merch==16&&arcSave.world.royalties==arc.royalties,"story and economy saved");
        check(RhythmView.targets(600,0,2).length==8,"quarters");check(RhythmView.targets(600,1,2).length==16,"eighths");check(RhythmView.targets(600,2,2).length==24,"triplets");check(RhythmView.targets(600,3,2).length==32,"sixteenths");check(RhythmView.targets(600,4,2).length==12,"syncopation rests");check(RhythmView.targets(600,5,2).length==16,"shuffle");
        check(RhythmView.targets(600,2,2)[1]==2600,"triplet time");check(RhythmView.targets(600,5,2)[1]==2800,"shuffle time");
        for(int pattern=0;pattern<6;pattern++)for(int bars:new int[]{2,4,8}){double[] a=RhythmView.targets(500,pattern,bars);check(a[0]==2000,"first beat");check(a[a.length-1]<(4+bars*4)*500,"end");for(int i=1;i<a.length;i++)check(a[i]>a[i-1],"strict target order");}
        check(RhythmView.rating(6,0,8)==6&&RhythmView.rating(5,0,8)==5&&RhythmView.rating(8,2,8)==6&&RhythmView.rating(2,5,8)==0,"score and extras");
        Take take=new Take(90,2,2,List.of(0,220,440),List.of(40,43,45));check(take.equals(Take.decode(take.encode())),"take roundtrip");check(Take.decode("garbage")==null,"bad take rejected");
        p.addSong("Test",8);p.takes.put(0,take);p.musicVolume=32;p.guitarVolume=90;p.timingOffset=45;p.pendingBackstage=2;p.riffs=4;
        Player q=Player.from(p.data());check(q.world.reputation==w.reputation&&q.world.day==w.day&&q.world.completed==w.completed&&q.world.identity==w.identity&&Arrays.equals(q.world.last,w.last),"world persistence");check(q.takes.get(0).equals(take)&&q.musicVolume==32&&q.guitarVolume==90&&q.timingOffset==45&&q.pendingBackstage==2&&q.riffs==4,"new save fields");
        Properties old=new Properties();old.setProperty("stats","100,0,0,0,0,0,0");Player legacy=Player.from(old);check(legacy.world.day==1&&legacy.world.energy==100&&legacy.takes.isEmpty()&&legacy.musicVolume==45,"legacy defaults");
        byte[] clean=GuitarSound.synthesize(52);check(clean.length==GuitarSound.drive(clean,1).length,"same duration");check(!Arrays.equals(clean,GuitarSound.drive(clean,1)),"crunch distinct");check(!Arrays.equals(GuitarSound.drive(clean,1),GuitarSound.drive(clean,2)),"lead distinct");check(!Arrays.equals(GuitarSound.drumSample(true),GuitarSound.drumSample(false)),"drum sounds");
        for(Gear gear:Gear.CATALOG){BufferedImage image=GuitarArt.render(gear);check(image.getWidth()==1240&&image.getHeight()==520,"HD render "+gear.name());}
        check(GuitarSound.gearTone(Gear.CATALOG[0])!=GuitarSound.gearTone(Gear.CATALOG[3]),"different guitar tones");
        int[] steps=new int[16];Arrays.fill(steps,-1);steps[0]=40;steps[2]=43;steps[4]=45;steps[7]=40;check(ComposerView.valid(steps),"valid original riff");Take composition=ComposerView.build(120,steps,40,false,2);check(composition.notes().equals(List.of(40,43,45,40))&&composition.times().equals(List.of(0,500,1000,1750)),"original composition timings");check(composition.equals(Take.decode(composition.encode()))&&!composition.backing()&&composition.tone()==2,"take sound metadata persisted");check(Take.decode("90,2,2,0:40,220:43")!=null,"older take format supported");
        byte[] rendered=GuitarSound.renderTake(composition);check(rendered.length>100000,"PCM take rendered");java.nio.file.Path wav=java.nio.file.Files.createTempFile("guitar-take", ".wav");try{GuitarSound.exportTake(composition,wav.toFile());try(javax.sound.sampled.AudioInputStream stream=javax.sound.sampled.AudioSystem.getAudioInputStream(wav.toFile())){check(stream.getFormat().getSampleRate()==44100&&stream.getFrameLength()>0,"real WAV file readable");}}finally{java.nio.file.Files.deleteIfExists(wav);}
        Random r=new Random(2);for(int i=0;i<30;i++){RiffView.Position[] a=RiffView.phrase(r,7);for(int j=0;j<a.length;j++){check(a[j].string()>=0&&a[j].string()<6&&a[j].fret()<=5,"riff position");if(j>0)check(!a[j].equals(a[j-1]),"riff repetition avoided");}}
        System.out.println(n+" v6 checks passed");
    }
}
