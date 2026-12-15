import java.util.ArrayList;
import java.util.List;

/** Single source of truth for the concert button, dashboard and progression. */
final class CareerAccess {
    record Requirement(String text, boolean met) {}
    static boolean previous(Player p,int i) {
        if(i==0||p.wins[i-1]>0)return true;
        return switch(i){
            case 2 -> p.route==2&&p.wins[0]>0;
            case 3 -> (p.route==1&&p.wins[1]>0)||(p.world.reputation>=15&&p.wins[0]>0);
            case 5 -> p.world.reputation>=30&&p.wins[3]>0;
            case 6 -> p.van&&p.wins[4]>0;
            case 7 -> p.world.reputation>=45&&p.wins[4]>0;
            case 8 -> p.world.reputation>=65&&p.wins[6]>0;
            default -> false;
        };
    }
    static String previousText(int i){return switch(i){
        case 0 -> "Startbühne";
        case 2 -> "Street Stage gewonnen oder Indie-Route + Garage";
        case 3 -> "Open Mic gewonnen oder Underground + Street Stage oder 15 Ruf + Garage";
        case 5 -> "Rock Hall gewonnen oder 30 Ruf + Underground Club";
        case 6 -> "City Festival gewonnen oder Van repariert + Rock Hall";
        case 7 -> "National Tour gewonnen oder 45 Ruf + Rock Hall";
        case 8 -> "Arena gewonnen oder 65 Ruf + National Tour";
        default -> Venue.ALL[i-1].name()+" gewonnen";
    };}
    static List<Requirement> requirements(Player p,int i){
        if(p.wins[i]>0)return List.of(new Requirement("Bereits erfolgreich gespielt – jederzeit wiederholbar",true));
        List<Requirement> list=new ArrayList<>();
        list.add(new Requirement(previousText(i),previous(p,i)));
        if(i>0&&i<9)list.add(new Requirement(Story.objective(i),Story.ready(p,i)));
        return List.copyOf(list);
    }
    static boolean open(Player p,int i){return requirements(p,i).stream().allMatch(Requirement::met);}
    static String status(Player p,int i){return open(p,i)?"SPIELBEREIT":requirements(p,i).stream().filter(r->!r.met()).map(Requirement::text).collect(java.util.stream.Collectors.joining(" / "));}
    /** Follow the furthest cleared stage, not a skipped predecessor or an XP-only rank. */
    static int next(Player p){
        int highest=-1;for(int i=0;i<p.wins.length;i++)if(p.wins[i]>0)highest=i;
        if(highest==p.wins.length-1)return highest;
        for(int i=p.wins.length-1;i>highest;i--)if(open(p,i))return i;
        return highest+1;
    }
    static int level(Player p){int highest=0;for(int i=0;i<p.wins.length;i++)if(p.wins[i]>0||open(p,i))highest=i;return highest+1;}
}
