# Guitar Empire
Java-Schulprojekt: Gitarrengriffbrett-Trainer und Karriere-Spiel ohne echte Gitarre.

## Starten
JDK 17 oder neuer, keine externen Bibliotheken. Im Ordner `guitar-empire`:

```sh
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

Unter Windows funktionieren dieselben Befehle in PowerShell oder Git Bash. Alternativ `src` in IntelliJ als Sources Root markieren und Main starten.

## Spielregeln
- Training: Note finden oder markierte Note erkennen. Jede richtige Antwort bringt 5 CHF und 5 XP. Alle Positionen mit der gesuchten Tonklasse gelten als richtig.
- Konzerte: 10 Fragen, 60 Sekunden, mindestens 6 richtige Antworten. Gage, Fans und XP bei Erfolg.
- Karriere: 5 Level, je 100 XP. Gitarren erhöhen die Gage, müssen gekauft und ausgerüstet werden.
- Standardstimmung E A D G B E, 0–12 Bünde. Internationale Notennamen (B entspricht deutschem H).
- Spielstand im Benutzerverzeichnis unter `.guitar-empire.properties`. Verlassen eines laufenden Konzerts bricht es ohne Belohnung ab.

## Aufbau
`Main` startet Swing, `Game` verwaltet Oberfläche und Spielablauf, `Player` verwaltet Fortschritt, `Gear` die Gitarren, `Fretboard` berechnet Noten, `SaveManager` speichert den Spielstand.

## Tests
`javac -encoding UTF-8 -d out src/*.java tests/*.java` und `java -cp out GameTest`.
