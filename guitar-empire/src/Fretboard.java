public final class Fretboard {
    public static final String[] NOTES = {"C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"};
    public static final String[] STRINGS = {"e", "B", "G", "D", "A", "E"};
    private static final int[] OPEN = {4, 11, 7, 2, 9, 4};
    public static int midi(int string,int fret) { return new int[]{64,59,55,50,45,40}[string]+fret; }
    public static String note(int string, int fret) {
        return NOTES[(OPEN[string] + fret) % 12];
    }
}
