import java.util.Properties;
/** Optional endgame business. It never blocks the main career. */
final class SignatureWorkshop {
    static final int START_COST=2500, BATCH_COST=600, BATCH_SIZE=4;
    static final int[] COLORS={0x326d9e,0x9d2029,0x212127,0xe0bd73,0x197b55,0x763eb2};
    static final int[] SHAPES={0,1,3,4,5,6};
    static final String[] FINISHES={"Midnight Blue","Cherry Red","Onyx Black","Vintage Gold","Emerald","Violet Burst"};
    static final String[] FORMS={"S-Type","T-Type","Singlecut","Doublecut","Superstrat","Modern 24"};
    boolean founded; int color,shape,stock,sold,revenue;String name="Empire Signature";
    boolean eligible(Player p){return p.wins[5]>0||p.world.reputation>=30;}
    boolean found(Player p){if(founded||!eligible(p)||p.money<START_COST)return false;p.money-=START_COST;founded=true;return true;}
    Gear model(){return new Gear(name,350,0,"Dein eigenes Signature-Modell",COLORS[color],SHAPES[shape]);}
    boolean design(String name,int color,int shape){if(!founded||stock!=0||name==null||name.isBlank()||color<0||color>=COLORS.length||shape<0||shape>=SHAPES.length)return false;this.name=Songbook.clean(name,35);this.color=color;this.shape=shape;return true;}
    boolean produce(Player p){if(!founded||p.money<BATCH_COST||stock>16)return false;p.money-=BATCH_COST;stock+=BATCH_SIZE;return true;}
    int sell(Player p){if(!founded)return 0;int count=Math.min(stock,Math.min(4,1+p.fans/400));stock-=count;sold+=count;int income=count*350;p.money+=income;revenue+=income;return income;}
    void write(Properties p){p.setProperty("workshop",founded+","+color+","+shape+","+stock+","+sold+","+revenue);p.setProperty("workshop.name",name);}
    void read(Properties p){try{String[] v=p.getProperty("workshop","false,0,0,0,0,0").split(",");founded=Boolean.parseBoolean(v[0]);color=Player.clamp(Integer.parseInt(v[1]),0,COLORS.length-1);shape=Player.clamp(Integer.parseInt(v[2]),0,SHAPES.length-1);stock=Player.clamp(Integer.parseInt(v[3]),0,20);sold=Math.max(0,Integer.parseInt(v[4]));revenue=Math.max(0,Integer.parseInt(v[5]));name=Songbook.clean(p.getProperty("workshop.name","Empire Signature"),35);}catch(RuntimeException ignored){}}
}
