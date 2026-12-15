# Guitar Empire 7.0 — Road to Legend

Java-Schulprojekt: eine Musik-Karrieresimulation mit Griffbrett-, Rhythmus- und Gedächtnistraining sowie einem eigenen kleinen Tonstudio. Keine echte E-Gitarre nötig. Alles läuft mit Java 17 oder neuer (Swing und Java Sound, ohne externe Bibliotheken).

## Start

```bash
java -jar GuitarEmpire.jar
```

## Version 7: Road to Legend

- Sechs Hauptbereiche statt 17 Menüpunkten. Untermenüs bündeln die vorhandenen Spielmodi; kein Modus wurde entfernt.
- Fretboard Academy: Garage und Street Stage verwenden nur die tiefen E- und A-Saiten; ab Open Mic kommt D dazu, ab Rock Hall G, ab National Tour B, ab World Tour die hohe e-Saite. Die Garage fragt nur natürliche Noten ab. Das freie Griffbrett bleibt vollständig nutzbar. Alle Saitenstufen können freiwillig geübt werden.
- Neuer Konzert-Soundcheck und Wahl zwischen Standard-Set und einer schwierigeren Zugabe (12 Sekunden weniger Zeit, ein zusätzlicher notwendiger Treffer, 25 % mehr Gage im Erfolgsfall).
- Bandplan: wähle pro Spieltag ein persönliches Ziel (Training, Konzert/Stadt-Auftrag oder neuer Song), erfülle es und hole einmalig Geld, XP, Fans und Vertrauen ab. Tagesziel und Belohnung werden gespeichert.
- Gitarrenshop mit Namenssuche, Sortierung nach Preis/Bonus/Name, Soundprofil und bestehenden Filtern. Verbesserte visuelle Gestaltung und Übersicht.
- Die alte synthetische Hintergrundmusik wurde vollständig aus dem Live-Mixer entfernt. 147 sample-basierte Gitarrentöne (49 Tonhöhen × 3 Klangfarben) werden aus dem mitgelieferten Soundfont gerendert und als PCM-Daten mitgeliefert. Sie sind auch ohne Internet verfügbar. Stereoausgabe mit Mono-Fallback, kleiner angeforderter Puffer, unabhängige Lautstärken und sanfte Absenkung der Musik während der Gitarrentöne. Kein aktives Warten mehr auf Audio-Treiberpuffer. Die tatsächliche Windows-Latenz muss auf dem Zielgerät geprüft werden.

### Kostenlose Hintergrundmusik installieren (optional, Internet erforderlich)

Die externe Musik ist in dieser ZIP nicht enthalten: Die Downloadserver waren aus der Entwicklungsumgebung nicht erreichbar. Im Spiel unter **Profil & Optionen → Audio & Timing → Kostenlose Musik herunterladen (CC0)** klicken oder in Git Bash aus dem Projektordner ausführen:

```bash
java -cp GuitarEmpire.jar MusicLibrary
```

Der Installer lädt die fünf WAV-Dateien direkt von den nachstehend dokumentierten Originalquellen in den Benutzerordner `~/.guitar-empire-music` (Windows: im Benutzerordner, nicht im Git-Repository). Beim nächsten Start werden sie automatisch geladen. Fehlende oder unlesbare Titel bleiben stumm. Die Musik wird nach Szene gewechselt; mehrere Konzertorte teilen sich einen Track. Rhythmusübungen und Aufnahmen pausieren die freie Hintergrundmusik, damit Metronom, Anschläge und optionale Begleitung synchron bleiben. Die Downloadfunktion wurde implementiert, aber wegen fehlender Netzwerkverbindung nicht mit den Originaldateien ausgeführt.

Manuelle Alternative: Original-WAV-Dateien von den Quellen herunterladen, in den angegebenen Dateinamen umbenennen und in `~/.guitar-empire-music` speichern:

| Dateiname | Titel / Urheber | Quelle (CC0 laut Originalseite) |
|---|---|---|
| menu.wav | Rock Theme 3 – Umplix | https://opengameart.org/content/rock-theme-3 (rock_theme_3_loop_.wav) |
| training.wav | Space Ranger – Nostromo | https://opengameart.org/content/music-loop-strong-downtempo-seamless (space_ranger_seamless_loop.wav) |
| studio.wav | First Level – Umplix | https://opengameart.org/content/first-level (training_stage.wav) |
| club.wav | Rock Music – Umplix | https://opengameart.org/content/rock-music-0 (umplixs_rock.wav) |
| stadium.wav | Unchained Destiny – nene | https://opengameart.org/content/unchained-destiny-rock (unchained_destiny_loop.wav) |

Die Lizenz- und Herkunftsdokumentation der Gitarren-Samples sowie die Original-Soundfont-Datei und das Skript zur Erzeugung befinden sich unter `licenses/soundfont-source/`. Die Samples sind GPL-2-lizenzierte, separat dokumentierte Audiodaten. Zur Ausführung sind weder Python noch FluidSynth erforderlich.

## Was aus Version 6 erhalten bleibt


### Freie Karriere in Backstage City
- Zehn rhythmische Aufträge in acht Stadtbezirken, von kleinen Jam-Sessions bis zum eigenen Festival.
- Drei musikalische Identitäten (Club-Rock, Independent, Metal Underground) mit verschiedenen Belohnungen.
- Energie, Bandvertrauen, Ruf und Spieltage; jeder Stadt-Auftrag kann einmal pro Tag gebucht werden. Die Gebühr und Energie werden bei Annahme abgezogen, auch bei Abbruch.
- Vier zusätzliche, zusammenhängende Story-Episoden mit zwei möglichen Enden, einer Indie- und einer Club-Handlung sowie Entscheidungen mit finanziellen und sozialen Konsequenzen.
- Weitere Crew-Gespräche nach erfolgreichen Jobs. Offene Backstage-Entscheidungen aus der Hauptgeschichte bleiben gespeichert.
- Die zehn ursprünglichen Bühnen bleiben erhalten. Bestimmte Bühnen können alternativ durch Stadtruf freigeschaltet werden (XP, Fans und Kapitelmissionen gelten weiterhin).
- Merchandising: Shirts einkaufen und bei erfolgreichen Auftritten verkaufen. Veröffentlichte Musik bringt simulierte Streaming-Einnahmen beim Tageswechsel.
- Gemeinsame Proben erhöhen das Vertrauen. Ab 85 % Vertrauen gibt es 10 % zusätzliche Basisgage im Hauptkonzert.

### Gitarrenshop
32 fiktiv benannte Modelle mit 10 grundlegenden Korpusfamilien und weiteren spezifischen Formen. Neu gezeichnete hochauflösende Illustrationen mit Saiten, Bundstäben, verschiedenen Kopfplatten, Hardware, Holztexturen und Inlays. Filter nach Bauform, Premium-Modellen und Kaufkraft; Detailansicht mit grösserem Instrument und synthetischer Riff-Tonprobe. Kaufen rüstet das Instrument direkt aus. Alte Inventar-Indizes bleiben unverändert.

### Rhythmus und Studio
- Viertelnoten, Achtelnoten, Triolen, Sechzehntelnoten, Synkopen mit Pausen und Shuffle/Swing.
- 60–140 BPM, zwei, vier oder acht Takte, ein Takt Einzählen im 4/4-Takt. Vor dem Start zeigt die Timing-Highway einen Mustertakt.
- **Leertaste** oder Anschlag-Button für einzelne Anschläge. Die Taste wird im Rhythmusfenster abgefangen; Halten zählt nicht mehrfach. Gold = Trefferlinie; grün = getroffen; rot = verpasst. Timing-Toleranz hängt von der Unterteilung ab. Extras reduzieren die Wertung.
- Einstellbarer Timing-Offset in Audio & Timing. Optional Bass und Schlagzeug passend zum Metronom.
- Studio: ab 6/8 (75 % Nettotreffer) wird der digitale Take mit den tatsächlichen Anschlagzeiten, Noten, Tempo, Begleitung und Toncharakter gespeichert. Die Tonfolge wird aus dem gewählten Stil erzeugt.
- **Riff-Labor**: eigene Noten auf 16 Steps des virtuellen Griffbretts setzen, Pausen einfügen, Tempo ändern und im Loop anhören. Mindestens vier Töne mit drei verschiedenen Tonhöhen ergeben eine speicherbare Demo. Keine Rhythmus-XP für solche Demos.
- Diskografie: neue Aufnahmen und Demos anhören, umbenennen und als WAV exportieren. Drei Songs oder Demos können ein Album bilden. Alte Versionen speicherten keine Anschlagdaten; alte Songs bleiben erhalten, sind aber nicht nachträglich abspielbar.

### Training und Präsentation
- Trainingsbereich mit 4, 7, 12 oder 24 Bünden. Bei einer falschen Antwort werden die richtigen Positionen eingeblendet.
- Riff-Memory mit drei Schwierigkeitsgraden, Noten- und Positionsgedächtnis, einem Replay und drei Versuchen.
- Erweiterter Akkord- und Tonleitertrainer (13 Übungen).
- Überarbeitete Startseite, Stadtkarte, Shop, Crew-Porträts, Konzertkulissen, Timing-Highway, Management und 17 Erfolge.
- Drei Toncharaktere (Clean, Crunch, High Gain), unabhängige Musik-/Instrumentenlautstärke und kleiner angeforderter Mixer-Puffer. Version 7 ersetzt die bisherige Synthese mit sample-basierten Tönen.

## Spielstand

`~/.guitar-empire.properties` (Windows: im Benutzerordner). Version 5 und 6 werden gelesen und neue Felder werden ergänzt. Die ZIP enthält keinen Spielstand. Vor dem ersten Start der neuen Version empfiehlt sich eine Kopie der vorhandenen Datei. Speichern erfolgt über eine temporäre Datei; ein beschädigter Spielstand wird nach Möglichkeit als `.defekt` gesichert.

## Kompilieren und testen (Git Bash)

```bash
bash build.sh
bash test.sh
java -jar GuitarEmpire.jar
```

Oder direkt:

```bash
mkdir -p out
javac --release 17 -encoding UTF-8 -d out src/*.java tests/*.java
java -cp out GameTest
java -cp out ExpansionTest
java -cp out Version4Test
java -cp out Version5Test
java -cp out Version6Test
java -cp out Version7Test
# optional: echter GUI-Test; braucht Desktop und darf nicht im Hintergrund getippt werden
java -cp out UiSmokeTest
```

Der GUI-Test nutzt einen temporären Spielstand und sendet echte Leertasten-Ereignisse. Auf Linux kann er mit `xvfb-run -a java -cp out UiSmokeTest` gestartet werden.

## Architektur

- `Game`, `Theme`, `StageArt`, `CityArt`, `CrewArt`, `CoverArt`, `GuitarArt`, `BoardView`: Oberfläche und Grafiken.
- `Player`, `World`, `Story`, `Venue`, `Backstage`, `Gear`, `Hype`, `Press`, `Songbook`: Spielzustand, Karriere und Wirtschaft.
- `Fretboard`, `Question`, `RhythmView`, `RiffView`, `ComposerView`: Lern- und Musikmodi.
- `Take`, `GuitarSound`: digitale Aufnahmen, Soundmixer und WAV-Rendering.
- `SaveManager`: persistente Spielstände.

## Grenzen

Die Gitarren, Bühnen und Figuren sind eigene programmierte Illustrationen, keine Fotos oder 3D-Modelle. Die Gitarrentöne basieren auf einem Soundfont, nicht auf einer eigenen echten Gitarrenaufnahme. Externe Hintergrundmusik ist optional und benötigt einen Download. Die Stadt ist ein Hub mit Auftragskarten, keine frei begehbare 3D-Welt. Die Hauptgeschichte hat weiterhin feste Kapitelziele, die Stadtgeschichte bietet alternative Routen. Streaming, Sponsoring, Tourneen und Merch sind Spielsimulationen. WAV-Export enthält sample-basierte Noten und optional Begleitung, keine echte Mikrofonaufnahme. Latenz und subjektiver Klang müssen auf dem Windows-Zielgerät geprüft werden.
