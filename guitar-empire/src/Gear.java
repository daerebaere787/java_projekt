public record Gear(String name, int price, int bonus, String description, int color, int shape) {
    public static final Gear[] CATALOG = {
        new Gear("Skwier Bullet S",0,0,"Der Beginn deiner Geschichte.",0xb87342,0),
        new Gear("Fendor Strata",200,10,"Klassischer Rock und klarer Sound.",0x4db3b8,0),
        new Gear("Fendor Telecast",450,20,"Direkter Ton, zeitloses Design.",0xe9bf69,1),
        new Gear("Jacksen Rhoads",900,35,"Aggressive Form für grosse Bühnen.",0x9c6bea,2),
        new Gear("Libson Des Pablo",1800,50,"Edles Design mit zwei Humbuckern.",0xa93448,3),
        new Gear("Libson Flying V",3500,65,"Eine schwarze Metal-Ikone.",0x38465e,2),
        new Gear("Libson Goldtop",6000,80,"Goldene Hardware und Premium-Finish.",0xe8a537,3),
        new Gear("Fendor Custom S",10000,100,"Das Flaggschiff deiner Gitarrensammlung.",0x67d4ad,0),
        new Gear("Libson SG",1200,40,"Doppelcut mit zwei Humbuckern.",0x9d2029,4),
        new Gear("Ibanezzi RG",1450,45,"Superstrat mit spitzen Hörnern.",0x164d94,5),
        new Gear("P.R. Smith Custom 24",2800,60,"Flamed Maple und Doppelcut.",0x9f5426,6),
        new Gear("Gretschie Falcon",4200,70,"Hollowbody mit goldener Hardware.",0xf1e8ce,7),
        new Gear("Libson Explorer",2200,55,"Kantiger Klassiker.",0xe1d5b5,8),
        new Gear("Fendor Jazzmastr",1600,48,"Offset-Korpus und breite Pickups.",0x82b7af,9),
        new Gear("Eppiphone Casino",900,32,"Hohlkorpus und P90 Pickups.",0xc8873a,7),
        new Gear("Jacksen Soloist",3800,68,"Schnelle Metal-Gitarre.",0x292b37,5),
        new Gear("Fendor Strata Sunburst",2300,58,"Klassisches Sunburst-Finish.",0xc76a25,0),
        new Gear("Libson Des Pablo Black",5000,75,"Schwarzer Lack und Goldhardware.",0x212127,3),
        new Gear("P.R. Smith Emerald",6500,85,"Grüne Decke mit Holzmaserung.",0x197b55,6),
        new Gear("Empire Doublecut",15000,120,"Exklusives Signature-Modell.",0x733b94,4)
    };
}
