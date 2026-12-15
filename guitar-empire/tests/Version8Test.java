import java.util.*;
public class Version8Test {
    static int n;static void check(boolean b,String msg){n++;if(!b)throw new AssertionError(msg);}
    static void meetStory(Player p,int i){switch(i){case 1->p.band[0]=true;case 2->p.songs=1;case 3->p.band[1]=true;case 4->p.contract=2;case 5->p.albums=1;case 6->p.tours=1;case 7->p.band[2]=true;case 8->p.albums=2;}}
    public static void main(String[] args)throws Exception{
        Player p=new Player();check(p.unlocked(0)&&CareerAccess.level(p)==1,"Garage ready");
        for(int i=1;i<10;i++){
            check(!p.unlocked(i),"cannot skip locked predecessor "+i);p.wins[i-1]=1;
            if(i<9){check(!p.unlocked(i)&&!CareerAccess.status(p,i).equals("SPIELBEREIT"),"mission required "+i);meetStory(p,i);}
            check(p.unlocked(i)&&CareerAccess.status(p,i).equals("SPIELBEREIT"),"opens immediately on last actual requirement "+i);
            check(CareerAccess.level(p)==i+1&&CareerAccess.next(p)==i,"dashboard matches actual stage "+i);
            check(Player.from(p.data()).unlocked(i),"old and new save state re-evaluated "+i);
            check(p.xp==0&&p.fans==0,"no invisible XP or fans gate "+i);
        }
        p.wins[9]=1;check(CareerAccess.next(p)==9&&p.unlocked(9),"finished");
        Player old=new Player();old.wins[4]=1;check(old.unlocked(4),"previously cleared stage always replayable even without its old prerequisites");
        Player indie=new Player();indie.route=2;indie.wins[0]=1;indie.songs=1;check(indie.unlocked(2)&&CareerAccess.next(indie)==2,"indie shortcut visible");
        Player city=new Player();city.wins[0]=1;city.world.reputation=15;city.band[1]=true;check(city.unlocked(3),"city shortcut");city.wins[4]=1;city.van=true;check(city.unlocked(6),"van shortcut");
        Set<GuitarArt.Family> families=new HashSet<>();for(Gear g:Gear.CATALOG){GuitarArt.Family f=GuitarArt.family(g);families.add(f);var image=GuitarArt.render(g);check(image.getWidth()==1240&&image.getHeight()==520,"instrument render "+g.name());}check(families.size()==17,"17 distinct construction families");
        for(int i=0;i<MusicLibrary.TRACKS.length;i++){byte[] pcm=MusicLibrary.readBundled(i);check(pcm.length>44100*4*8&&pcm.length%4==0,"bundled music length "+i);long sum=0;int peak=0;for(int j=0;j<pcm.length;j+=2){int s=GuitarSound.value(pcm,j);sum+=(long)s*s;peak=Math.max(peak,Math.abs(s));}check(peak>1000&&peak<30000&&Math.sqrt(sum/(pcm.length/2.0))>500,"audible nonclipping soundtrack "+i);}
        MusicLibrary.load();for(int i=0;i<100&&MusicLibrary.audio(12)==null;i++)Thread.sleep(50);for(int i=0;i<=12;i++)check(MusicLibrary.audio(i)!=null,"all normal scenes have music "+i);check(MusicLibrary.audio(-1)==null,"no competing track during timed play");check(MusicLibrary.audio(1)!=MusicLibrary.audio(3)&&MusicLibrary.audio(3)!=MusicLibrary.audio(12),"distinct music scenes");
        System.out.println(n+" v8 checks passed");
    }
}
