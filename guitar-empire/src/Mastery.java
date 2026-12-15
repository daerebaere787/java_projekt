import java.util.*;
/** Per-position learning history. Independent of XP, purchases and career gates. */
final class Mastery {
    private final int[][] seen=new int[6][25], correct=new int[6][25];
    int sessions, best;
    void record(Question q, boolean ok){record(q,ok,-1,-1);}
    void record(Question q,boolean ok,int clickedString,int clickedFret){if(q.kind==Question.Kind.INTERVAL||(!ok&&q.kind==Question.Kind.FIND))return;int s=ok&&clickedString>=0?clickedString:q.string,f=ok&&clickedFret>=0?clickedFret:q.fret;seen[s][f]=Math.min(10000,seen[s][f]+1);if(ok)correct[s][f]=Math.min(seen[s][f],correct[s][f]+1);}
    int seen(int s,int f){return seen[s][f];}
    int correct(int s,int f){return correct[s][f];}
    boolean mastered(int s,int f){return seen[s][f]>=3&&correct[s][f]*4>=seen[s][f]*3;}
    int masteredCount(int strings,int frets){int n=0;for(int s=6-strings;s<6;s++)for(int f=0;f<=frets;f++)if(mastered(s,f))n++;return n;}
    int accuracy(int s){int a=0,b=0;for(int f=0;f<25;f++){a+=correct[s][f];b+=seen[s][f];}return b==0?-1:100*a/b;}
    int weight(int s,int f){return Math.max(1,10-Math.min(8,correct[s][f]*2)+Math.min(12,(seen[s][f]-correct[s][f])*3));}
    Question choose(Random random,int strings,int frets,boolean natural,Question.Kind kind,Question previous){
        List<int[]> pool=new ArrayList<>();int total=0;
        for(int s=6-strings;s<6;s++)for(int f=0;f<=frets;f++){if(natural&&!Curriculum.natural(s,f))continue;if(previous!=null&&previous.string==s&&previous.fret==f)continue;int w=weight(s,f);pool.add(new int[]{s,f,w});total+=w;}
        if(total==0)return Question.make(random,kind,0,frets,strings,natural);
        int draw=random.nextInt(total);for(int[] item:pool){draw-=item[2];if(draw<0)return Question.at(kind,item[0],item[1]);}throw new AssertionError();
    }
    void finish(int hits){sessions++;best=Math.max(best,hits);}
    void write(Properties p){p.setProperty("mastery.sessions",sessions+","+best);StringJoiner j=new StringJoiner(";");for(int s=0;s<6;s++)for(int f=0;f<25;f++)if(seen[s][f]>0)j.add(s+","+f+","+seen[s][f]+","+correct[s][f]);p.setProperty("mastery.positions",j.toString());}
    void read(Properties p){try{String[] v=p.getProperty("mastery.sessions","0,0").split(",");sessions=Math.max(0,Integer.parseInt(v[0]));best=Player.clamp(Integer.parseInt(v[1]),0,12);}catch(RuntimeException ignored){}for(String entry:p.getProperty("mastery.positions","").split(";")){try{String[] v=entry.split(",");int s=Integer.parseInt(v[0]),f=Integer.parseInt(v[1]);if(s<0||s>=6||f<0||f>24)continue;seen[s][f]=Player.clamp(Integer.parseInt(v[2]),0,10000);correct[s][f]=Player.clamp(Integer.parseInt(v[3]),0,seen[s][f]);}catch(RuntimeException ignored){}}}
}
