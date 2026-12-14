# Guitar Empire – Road to Rockstar | Version 2
Java-Schulprojekt: Gitarrengriffbrett-Trainer und Karriere-Spiel ohne echte Gitarre.

## Starten
JDK 17 oder neuer, keine externen Bibliotheken. Im Ordner `guitar-empire`:

```sh
java -jar GuitarEmpire.jar
```

Aus dem Quellcode starten (Git Bash):

```sh
javac --release 17 -encoding UTF-8 -d out src/*.java
java -cp out Main
```

Alternativ `src` in IntelliJ als Sources Root markieren und Main starten.

## Spielregeln
- Karriere: 10 Bühnen von Garage bis Empire Stadium. XP, Fans und der erfolgreiche Auftritt auf der vorherigen Bühne schalten die nächste frei. Bühnen können wiederholt werden. Level basiert auf XP; die Bühnenfreigabe hat zusätzliche Bedingungen.
- Konzerte: unterschiedliche Fragenzahlen, Zeitlimits, Bundbereiche und Mindesttreffer. Bei Erfolg gibt es CHF, XP und Fans. Jede dritte Frage ist Notenerkennung. Verlassen bricht das Konzert ohne Belohnung ab.
- Training: Note finden oder markierte Note erkennen. Jede richtige Antwort bringt 5 CHF und 5 XP. Alle Positionen mit der gesuchten Tonklasse gelten als richtig.
- Freies Griffbrett: 12 oder 24 Bünde, Notenbeschriftung und Frequenzanzeige. Anklicken erzeugt einen synthetischen Gitarrenton in der entsprechenden Oktave. Sound kann deaktiviert werden. Keine echte Gitarre nötig.
- Shop: 8 Gitarren mit selbst gezeichneten Vektorillustrationen und Gagenboni. Kaufen, danach im Inventar ausrüsten. Die Gitarre beeinflusst die Konzertgage, nicht die Tonerzeugung.
- Standardstimmung E A D G B E; internationale Notennamen (B entspricht deutschem H).
- Spielstand im Benutzerverzeichnis unter `.guitar-empire.properties`. Alte Spielstände werden eingelesen; bisherige Bühnenabschlüsse sind nicht rekonstruierbar und beginnen deshalb bei null. Geld, XP, Fans und Besitz bleiben erhalten.

## Aufbau
- Main: startet Swing
- Game: Benutzeroberfläche und Spielablauf
- Player: Geld, Fortschritt, Inventar, Freischaltung
- Venue: Konzertdaten und Schwierigkeitsstufen
- Gear: Gitarrenkatalog
- GuitarArt: skalierbare Gitarrenillustrationen ohne externe Bilddateien
- Fretboard: Noten und MIDI-Tonhöhen
- BoardView: Darstellung und Mausinteraktion des Griffbretts
- GuitarSound: Synthese kurzer gezupfter Saitentöne mit Java Sound, separater Audio-Thread
- SaveManager: Spielstand

## Tests
```sh
javac --release 17 -encoding UTF-8 -d out src/*.java tests/*.java
java -Djava.awt.headless=true -cp out GameTest
```
Die Tests prüfen unter anderem Noten, Freischaltungen, Käufe, Spielstandkompatibilität, Audiodaten und das Zeichnen der Komponenten. Die tatsächliche Audioausgabe benötigt ein unterstütztes Audio-Ausgabegerät. Interaktives Spielen unter Windows muss separat getestet werden.
