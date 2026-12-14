public record Gear(String name, int price, int bonus) {
    public static final Gear[] CATALOG = {
        new Gear("Einsteiger-Gitarre", 0, 0), new Gear("Vintage S", 200, 10),
        new Gear("Classic T", 450, 20), new Gear("Heavy Metal", 900, 35),
        new Gear("Custom Legend", 1800, 50)
    };
}
