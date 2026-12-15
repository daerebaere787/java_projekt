import java.util.*;
/** A playable, compact digital studio take. Times are measured from the first downbeat. */
record Take(int bpm,int pattern,int bars,List<Integer> times,List<Integer> notes,int root,boolean backing,int tone) {
    Take(int bpm,int pattern,int bars,List<Integer> times,List<Integer> notes){this(bpm,pattern,bars,times,notes,40,true,0);}
    Take {times=List.copyOf(times);notes=List.copyOf(notes);if(times.size()!=notes.size()||times.size()>256||bpm<40||bpm>200||pattern<0||pattern>5||bars<1||bars>8||root<40||root>64||tone<0||tone>2)throw new IllegalArgumentException();for(int i=0;i<times.size();i++)if(times.get(i)<0||times.get(i)>60000||notes.get(i)<40||notes.get(i)>88||(i>0&&times.get(i)<times.get(i-1)))throw new IllegalArgumentException();}
    String encode(){StringJoiner j=new StringJoiner(",");j.add("v2").add(""+bpm).add(""+pattern).add(""+bars).add(""+root).add(backing?"1":"0").add(""+tone);for(int i=0;i<times.size();i++)j.add(times.get(i)+":"+notes.get(i));return j.toString();}
    static Take decode(String s){try{String[] a=s.split(",");boolean v2=a[0].equals("v2");int b=v2?1:0;List<Integer> t=new ArrayList<>(),n=new ArrayList<>();for(int i=v2?7:3;i<a.length;i++){String[] v=a[i].split(":");t.add(Integer.parseInt(v[0]));n.add(Integer.parseInt(v[1]));}return new Take(Integer.parseInt(a[b]),Integer.parseInt(a[b+1]),Integer.parseInt(a[b+2]),t,n,v2?Integer.parseInt(a[4]):40,!v2||a[5].equals("1"),v2?Integer.parseInt(a[6]):0);}catch(RuntimeException e){return null;}}
}
