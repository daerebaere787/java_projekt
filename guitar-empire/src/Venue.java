public record Venue(String name, String description, int xp, int fans, int pay, int questions, int seconds, int maxFret, int minimum) {
    public static final Venue[] ALL = {
        new Venue("Garage", "Dein erster Auftritt vor Freunden.",0,0,75,6,60,4,4),
        new Venue("Street Stage", "Gewinne die Aufmerksamkeit der Passanten.",60,8,160,8,65,5,5),
        new Venue("Open Mic", "Die ersten echten Fans warten.",150,25,300,8,60,7,6),
        new Venue("Underground Club", "Eine Nacht voller Rockmusik.",300,55,550,10,65,9,7),
        new Venue("Rock Hall", "Die erste ausverkaufte Halle.",500,110,900,10,60,12,7),
        new Venue("City Festival", "Spiele auf der grossen Open-Air-Bühne.",800,190,1500,12,65,12,9),
        new Venue("National Tour", "Dein Name steht auf jedem Plakat.",1150,300,2500,12,60,15,9),
        new Venue("Arena", "Tausende Fans singen mit.",1550,450,4000,14,65,17,11),
        new Venue("World Tour", "Von Zürich in die ganze Welt.",2050,650,6500,15,65,21,12),
        new Venue("Empire Stadium", "Der Höhepunkt deiner Rockkarriere.",2700,900,10000,16,65,24,13)
    };
}
