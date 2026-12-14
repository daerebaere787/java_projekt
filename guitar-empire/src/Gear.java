public record Gear(String name, int price, int bonus, String description, int color, int shape) {
    public static final Gear[] CATALOG = {
        new Gear("Garage Junior",0,0,"Der Beginn deiner Geschichte.",0xb87342,0),
        new Gear("Vintage S",200,10,"Klassischer Rock und klarer Sound.",0x4db3b8,0),
        new Gear("Classic T",450,20,"Direkter Ton, zeitloses Design.",0xe9bf69,1),
        new Gear("Heavy Metal",900,35,"Aggressive Form für grosse Bühnen.",0x9c6bea,2),
        new Gear("Custom Legend",1800,50,"Edles Design mit zwei Humbuckern.",0xa93448,3),
        new Gear("Midnight V",3500,65,"Eine schwarze Metal-Ikone.",0x38465e,2),
        new Gear("Royal Gold",6000,80,"Goldene Hardware und Premium-Finish.",0xe8a537,3),
        new Gear("Empire Signature",10000,100,"Das Flaggschiff deiner Gitarrensammlung.",0x67d4ad,0)
    };
}
