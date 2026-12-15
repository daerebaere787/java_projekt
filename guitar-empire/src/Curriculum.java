/** Progressive fretboard curriculum. String indices follow Fretboard (high e = 0). */
final class Curriculum {
    static int strings(int stage) { return stage<2?2:stage<4?3:stage<6?4:stage<8?5:6; }
    static int first(int stage) { return 6-strings(stage); }
    static String description(int count) { return String.join(" · ", java.util.stream.IntStream.range(0,count).mapToObj(i->Fretboard.STRINGS[5-i]).toList()); }
    static String stage(int stage) { return description(strings(stage))+"  /  Bund 0–"+Venue.ALL[stage].maxFret(); }
    static boolean natural(int s,int f) {return !Fretboard.note(s,f).contains("#");}
}
