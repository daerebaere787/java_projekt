import java.util.Properties;

/** A voluntary daily goal, separate from the main story. Only one can be selected per day. */
final class BandPlan {
    record Goal(String title,String description,int target,int money,int xp,int fans) {}
    static final Goal[] GOALS={
        new Goal("Probe im Keller","Beantworte sechs Griffbrettfragen richtig.",6,45,20,0),
        new Goal("Auf die Bühne","Gewinne ein Konzert oder einen Stadt-Auftrag.",1,80,15,15),
        new Goal("Ein neuer Song","Speichere eine neue Studioaufnahme oder Demo.",1,70,20,25)
    };
    int day=0, choice=-1, baseline=0;boolean claimed;
    static int value(Player p,int type){return switch(type){case 0->p.correct;case 1->p.concerts+p.world.completed;case 2->p.songs;default->0;};}
    boolean chosen(Player p){return day==p.world.day&&choice>=0&&choice<GOALS.length;}
    boolean select(Player p,int i){if(chosen(p)||i<0||i>=GOALS.length)return false;day=p.world.day;choice=i;baseline=value(p,i);claimed=false;return true;}
    int progress(Player p){return chosen(p)?Math.max(0,value(p,choice)-baseline):0;}
    boolean claim(Player p){if(!chosen(p)||claimed||progress(p)<GOALS[choice].target())return false;Goal g=GOALS[choice];p.money+=g.money();p.xp+=g.xp();p.fans+=g.fans();p.world.trust=Math.min(100,p.world.trust+4);claimed=true;return true;}
    void write(Properties p){p.setProperty("bandplan",day+","+choice+","+baseline+","+claimed);}
    void read(Properties p){try{String[] x=p.getProperty("bandplan","0,-1,0,false").split(",");day=Math.max(0,Integer.parseInt(x[0]));choice=Player.clamp(Integer.parseInt(x[1]),-1,GOALS.length-1);baseline=Math.max(0,Integer.parseInt(x[2]));claimed=Boolean.parseBoolean(x[3]);}catch(RuntimeException e){day=0;choice=-1;baseline=0;claimed=false;}}
}
