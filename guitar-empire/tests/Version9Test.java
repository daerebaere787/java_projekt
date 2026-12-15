import java.util.*;
import java.nio.file.*;
public class Version9Test {
    static int checks;static void check(boolean ok,String msg){checks++;if(!ok)throw new AssertionError(msg);}
    public static void main(String[] args)throws Exception{
        Player p=new Player();Mastery m=p.mastery;Question e=Question.at(Question.Kind.IDENTIFY,5,0);check(e.expected.equals("E"),"correct note");for(int i=0;i<3;i++)m.record(e,true);check(m.mastered(5,0)&&m.masteredCount(2,4)==1,"mastered after three successes");Question a=Question.at(Question.Kind.IDENTIFY,4,0);for(int i=0;i<3;i++)m.record(a,false);check(m.weight(4,0)>m.weight(5,0),"weak positions weighted higher");m.record(Question.at(Question.Kind.FIND,5,5),true,4,0);check(m.seen(4,0)==4&&m.correct(4,0)==1,"correct alternate position credited");
        Random r=new Random(11);Question last=null;for(int i=0;i<300;i++){Question q=m.choose(r,2,4,false,Question.Kind.IDENTIFY,last);check(q.string>=4&&q.fret<=4,"only lower two strings");check(last==null||q.string!=last.string||q.fret!=last.fret,"no immediate repeat");last=q;}m.finish(10);Player copy=Player.from(p.data());check(copy.mastery.sessions==1&&copy.mastery.best==10&&copy.mastery.mastered(5,0)&&copy.mastery.seen(4,0)==4,"mastery persistence");
        Properties old=p.data();old.remove("mastery.positions");old.remove("mastery.sessions");old.remove("workshop");old.remove("workshop.name");check(Player.from(old).mastery.sessions==0&&!Player.from(old).workshop.founded,"old saves load cleanly");
        p.money=10000;check(!p.workshop.found(p),"factory not early");p.world.reputation=30;check(p.workshop.found(p)&&p.money==7500,"factory founding costs");check(!p.workshop.found(p),"no duplicate founding");check(p.workshop.design("Darian Signature",3,2),"design selected");check(GuitarArt.family(p.workshop.model())==GuitarArt.Family.LES,"selected shape rendered");check(p.workshop.produce(p)&&p.workshop.stock==4&&p.money==6900,"four-unit batch");check(!p.workshop.design("other",0,0),"existing inventory protects product design");p.fans=1200;int money=p.money;p.world.nextDay(p);check(p.workshop.stock==0&&p.workshop.sold==4&&p.money==money+1400,"daily sale");p.world.nextDay(p);check(p.money==money+1400,"stock cannot sell twice");copy=Player.from(p.data());check(copy.workshop.founded&&copy.workshop.name.equals("Darian Signature")&&copy.workshop.revenue==1400,"factory persistence");
        check(CalibrationView.median(List.of(-30,20,25,40,250))==25,"median calibration resists outlier");check(CalibrationView.median(List.of(210,250,270))==200,"offset clamp");
        for(int i=0;i<5;i++){byte[] pcm=MusicLibrary.readBundled(i);check(pcm.length>=44100*4*20,"longer soundtrack");}
        System.out.println(checks+" v9 checks passed");
    }
}
