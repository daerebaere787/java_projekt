# Guitar Empire 5.0 – Road to Rockstar

Java-Schulprojekt: eine Karriere-Simulation mit Gitarren-Griffbrett- und Rhythmus-Training. Keine echte Gitarre nötig. Java 17+ (Swing, keine externen Bibliotheken).

## Start
`java -jar GuitarEmpire.jar`

## Selbst kompilieren (Git Bash)
```
mkdir -p out
javac -encoding UTF-8 -d out src/*.java tests/*.java
java -cp out GameTest
java -cp out ExpansionTest
java -cp out Version4Test
java -cp out Version5Test
mkdir -p build && javac -encoding UTF-8 -d build src/*.java
jar --create --file GuitarEmpire.jar --main-class Main -C build .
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

## Version 5 – Encore
Gleiche Idee (Karriere von der Garage ins Stadion, Griffbrett und Rhythmus trainieren), aber mit mehr Spielgefühl:

- **Publikumsstimmung:** Im Konzert füllt sich eine Stimmungsanzeige (Kühl, Warm, Heiss, Euphorie, Ekstase). Treffer und Combos heizen an, Fehler und Zögern kühlen ab. Die höchste erreichte Stufe gibt bis zu +40 % Gage und Fans. Bühne und Publikum reagieren sichtbar (stärkeres Licht, Arme in der Luft, Funken).
- **Vier Fragetypen:** Note finden, Note auf einer bestimmten Saite finden, Note erkennen und Intervalle (z. B. „Welche Note liegt eine Quinte über C?"). Spätere Bühnen mischen mehr Typen und schwierigere Intervalle.
- **Bandperks:** Mia halbiert den Stimmungsverlust bei Fehlern, Sam gibt 8 Sekunden mehr Zeit, Jules bringt 25 % mehr Fans.
- **Diskografie:** Jeder aufgenommene Song bekommt einen Titel und Sterne aus der Studio-Wertung. Alben haben einen Titel, ein aus dem Titel erzeugtes Cover und einen Chartplatz. Gute Songs bringen Bonusfans.
- **Presse:** Nach jedem Konzert erscheint eine Kritik, abhängig von Trefferquote und Stimmung.
- **Backstage:** Sechs Ereignisse mit je zwei Entscheidungen, teils mit Risiko. Jede Wahl hat eigene Folgen und einen Ergebnistext.
- **Erfolge:** Zwölf statt sechs, mit Fortschrittsanzeige (Perfekter Abend, Ekstase, Volle Besetzung, Plattensammler, Gitarrensammler, Taktgefühl).
- **Akkorde & Skalen:** Nach dem Prüfen leuchten die richtigen Töne auf dem Griffbrett.

### Behobene Fehler
- Das Fenster liess sich nicht schliessen, wenn das Speichern fehlschlug. Jetzt gibt es eine Rückfrage.
- Ein beschädigter Spielstand wurde beim nächsten Speichern stillschweigend überschrieben. Jetzt wird er als `.guitar-empire.properties.defekt` gesichert.
- Gespeichert wird nun über eine Temp-Datei, damit ein Absturz den Spielstand nicht halb geschrieben zurücklässt.
- Beim Laden werden Werte begrenzt (Verstärker, Pedal, Vertrag, Route usw.), damit manipulierte oder kaputte Dateien nichts aus dem Gleichgewicht bringen.
- Die drei Backstage-Texte hatten dieselben Belohnungen und `new Random()` wurde bei jedem Aufruf neu erzeugt.
- Training gab unbegrenzt XP und Geld. Pro Runde gibt es jetzt höchstens 12 belohnte Antworten.
- Rhythmus: Es zählt der Zeitpunkt des Tastendrucks statt der Verarbeitung, am Ende wurde kurz „Takt 3" angezeigt, Duell und Radio zählten nicht für den Highscore, und die Steuerleiste passte nicht zum dunklen Design.
- Namen ändern: Abbrechen beim Spielernamen fragte trotzdem nach dem Bandnamen.
- Nach dem letzten Konzert zeigte die Übersicht weiterhin ein „Nächstes Ziel".
- Layout: Konzertseite, Seitenleiste und Karriereliste waren unterschiedlich ausgerichtet, der Fortschrittsbalken war weiss, die Theorie-Seite hatte ein überdehntes Dropdown und helle Standardknöpfe.
- Der Akkord-Check zeigte die Rückmeldung der vorherigen Auswahl weiter an.

Alte Spielstände (v2 bis v4) laden weiter. Songs und Alben aus älteren Ständen bekommen Platzhaltertitel.
