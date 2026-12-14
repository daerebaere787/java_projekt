# Guitar Empire 3.0 – Road to Rockstar

Java-Schulprojekt: eine Karriere-Simulation mit Gitarren-Griffbrett- und Rhythmus-Training. Keine echte Gitarre nötig. Java 17+ (Swing, keine externen Bibliotheken).

## Start
`java -jar GuitarEmpire.jar`

## Selbst kompilieren (Git Bash)
```
mkdir -p out
javac -encoding UTF-8 -d out src/*.java tests/*.java
java -cp out GameTest
java -cp out ExpansionTest
jar --create --file GuitarEmpire.jar --main-class Main -C out .
java -jar GuitarEmpire.jar
```

## Spiel
- Karriere: zehn Kapitel mit Szenen, Missionen und Konzerten. Neben XP/Fans sind Bandmitglieder, Songs, Alben, Verträge und eine Tournee nötig. Nach erstmals gewonnenen Konzerten ist eine optionale Backstage-Entscheidung verfügbar.
- Band & Studio: drei Mitglieder, Rhythmus-Aufnahmen (6 von 8 Treffern), Alben (3 Songs pro Album).
- Management: Vertragswahl, Verstärker und Pedale, eine buchbare Tournee.
- Rhythmus: Leertaste oder HIT, wenn ein Block die goldene Linie erreicht (±180 ms).
- Akkorde & Skalen: Tonklassen auswählen, mit Griffbrett zum Anhören.
- Shop: acht gezeichnete Gitarren, Inventar und Gagenboni.
- Profil: Spieler- und Bandname, Erfolge, Rhythmus-Highscore.
- Audio: vorgenerierte Samples, ein dauerhafter Mixer mit kleinem Puffer, bis zu acht gleichzeitig klingende Noten. Tatsächliche Latenz hängt vom Betriebssystem und Audio-Treiber ab.
- Spielstand: `~/.guitar-empire.properties`, kompatibel mit v2. Alte Konzerterfolge bleiben erhalten. Neue Felder starten mit Standardwerten.

## Architektur
Game (Swing-UI), Player (Spielzustand), Story (Kapitel und Missionen), Venue (Bühnen), StageArt (animierte Vektorgrafiken), RhythmView (Timing-Spiel), Gear/GuitarArt (Shop), Fretboard/BoardView (Noten und Darstellung), GuitarSound (Audio-Mixer), SaveManager (Persistenz).

## Grenzen
Illustrationen sind programmierte Vektorgrafiken. Songs und Alben sind Spielfortschritt, keine exportierbaren Musikaufnahmen. Tournee und Verträge sind vereinfachte Simulationen. Audio auf Windows muss vor Ort getestet werden.

## Version 4 – Choose your path
- 20 Gitarren mit detaillierten, stilisierten Vektorzeichnungen und fiktiven Modellnamen. Alte Inventar-Indizes bleiben erhalten.
- Band-Geschichte: nach dem ersten Gig Club- oder Indie-Route wählen; optionale Rivalen-, Radio- und Van-Missionen.
- Rhythmus: 60–140 BPM, 4/4, ein Takt Einzählen, zwei Takte spielen. Viertel, Achtel, Triolen, Sechzehntel. SPACE wird während der sichtbaren Session abgefangen, auch wenn ein Menüknopf vorher den Fokus hatte. Halten zählt nicht mehrfach. Falsche Schläge reduzieren die Wertung. Ab 6/8 Wertung zählt eine Studioaufnahme als Song (keine echte Audiodatei).
- Hintergrundmusik: synthetisierte Instrumental-Loops je nach Szene. Während Rhythmusaufgaben nur Metronom und Anschläge, damit der Takt klar bleibt. Sound-Schalter deaktiviert alles.
- Windows-Audio und interaktives UI müssen auf dem Zielgerät getestet werden.
