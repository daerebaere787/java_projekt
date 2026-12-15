# Guitar Empire 9.0 — Encore

Java-Schulprojekt: eine Musik-Karrieresimulation mit Griffbrett-, Rhythmus- und Gedächtnistraining sowie einem eigenen kleinen Tonstudio. Keine echte E-Gitarre nötig. Alles läuft mit Java 17 oder neuer (Swing und Java Sound, ohne externe Bibliotheken).

## Start

```bash
java -jar GuitarEmpire.jar
```

## Version 9: Encore — Lernen, Rhythmus, Manufaktur und Feinschliff

Diese Version baut auf der Version 8 auf und behält die zehn Bühnen, alle 32 Gitarren, Storypfade, Songs, die Stadt und alle bisherigen Speicherfelder bei. Die sechs Hauptmenüs bleiben erhalten. Die neuen Funktionen sind in die bestehenden Bereiche integriert.

- **Persönliches Training:** 12 Fragen pro Einheit, nach Karrierebereich (zuerst E/A, dann D, G, B und e). Der Lernstand merkt sich korrekte und falsche Antworten je Saite und Bund. Schwächere Positionen erhalten bei der Auswahl ein höheres Gewicht. Eine sichere Position benötigt mindestens drei Versuche und mindestens 75 % Trefferquote. Die Lernkarte zeigt neue, unsichere und sichere Positionen; Klick spielt den jeweiligen Ton. Alte Spielstände beginnen mit leerer Lernkarte, da die früheren Statistiken keine Positionen enthielten. Die Abschlussseite zeigt die Fehler und die tatsächlich verdiente Übungsbelohnung.
- **Live-Rhythmus-Set:** Ab Open Mic stehen neben Standard- und Zugabe-Konzerten auch vier Takte rhythmischer Live-Auftritt zur Verfügung. Mit zunehmender Bühne werden Tempo und Notenwert anspruchsvoller. Nettotreffer (richtige Anschläge abzüglich Extras) bestimmen die Bewertung und werden proportional auf die Konzertwertung umgerechnet. Ein erfolgreiches Set schaltet dieselben Storyschritte frei wie das Griffbrettkonzert. Sterne und Bestleistung je Bühne werden gespeichert; bei früheren Abschlüssen ohne Leistungsdaten erscheint ein entsprechender Hinweis.
- **Empire Manufaktur:** Optional ab City Festival oder 30 Stadtruf. Gründung CHF 2'500. Gestalte Namen, Bauform und Lackierung deiner eigenen Signature-Gitarre; sechs Formen und sechs Finishes. Eine Serie besteht aus vier Gitarren für CHF 600. Pro neuem Spieltag verkaufen sich abhängig von der Fanzahl ein bis vier Gitarren zu je CHF 350, sofern Lagerware vorhanden ist. Die Manufaktur ist eine eigenständige Geschäftssimulation, kein weiteres ausrüstbares Katalogmodell; sie ist keine Voraussetzung für die Karriere.
- **Übersicht und Komfort:** Direkte Weiterführung zur nächsten Bühne oder fehlenden Storymission, Bühnenfortschritt statt XP-Scheinbarriere, neue Karten, kompaktere Übersichten, optische Sektionsbanner, weitere Bühnenfiguren und feinere Produktpräsentation. F1–F6 wechseln die Hauptbereiche. Das Griffbrett lässt sich auch mit Tab, Pfeiltasten und Enter bedienen.
- **Studio & Shop:** Im Riff-Labor können bis zu 50 Bearbeitungsschritte rückgängig gemacht werden. Albumproduktion zeigt die vorhandenen unveröffentlichten Songs; die Kaufbuttons prüfen das verfügbare Geld. Der Shop zeigt die Differenz zur ausgerüsteten Gitarre, und Kauf/Ausrüstung ist direkt in der Detailansicht möglich. Tonproben und Songwiedergabe stellen anschliessend den vorherigen Gitarrenklang und die passende Hintergrundmusik wieder her.
- **Audio:** Fünf längere, neue acht­taktige Arrangements mit unterschiedlichen Harmonien (Training 64 BPM, Studio 70 BPM, Club 74 BPM, Stadion 80 BPM, Menü 88 BPM). Die Stücke wurden mit dem mitgelieferten Soundfont offline gerendert. Kurze Überblendungen zwischen Szenen und eine sanftere Lautstärkeabsenkung während der Gitarrenanschläge. Im Audio Lab gibt es eine Kalibrierung: nach vier Schlägen achtmal mitklopfen; der Median der gemessenen Abweichungen ist ein Vorschlag für den Timing-Offset. Sie misst die kombinierte Reaktions-/Ausgabelatenz, keine reine Hardwarelatenz.
- **Tests:** `bash test.sh` prüft die bisherigen Versionen plus `Version9Test`. Unter einer grafischen Umgebung prüfen `CareerUiTest`, `UiSmokeTest` und `Version9UiTest` Freischaltung, echte Leertastenaufnahme, 12-Fragen-Training, die Manufaktur-Schaltflächen und den Rhythmuskonzert-Abschluss. Die letzten drei Tests laufen ohne Audiohardware im abgesicherten Modus: `xvfb-run -a java -Dguitar.empire.safeMode=true -cp out Version9UiTest`. Unter Windows einfach `java -Dguitar.empire.safeMode=true -cp out Version9UiTest` (Git Bash). Windows-Treiber, Audioausgabe und subjektiver Klang müssen weiterhin am Zielgerät getestet werden.

## Version 8: freier Karrierefortschritt und Instrumenten-Redesign

- `CareerAccess` ist die einzige Freischaltungslogik für Übersicht, Karriere und Startbutton. Eine gewonnene Vorgängerbühne bzw. eine gültige alternative Route und die Storymission reichen aus. XP und Fans sind weiterhin Fortschrittswerte, aber keine zusätzlichen Sperren. Bereits gewonnene Bühnen sind stets wiederholbar; alte Spielstände werden unverändert eingelesen.
- Jede Konzertkarte zeigt die einzelnen Voraussetzungen mit Status. Bei offener Storymission führt eine Schaltfläche direkt zu Band/Studio oder Management. Nach einem Sieg erscheint der direkte Weiter-Button, wenn die nächste Bühne bereit ist.
- Die Karrierestufe in der Kopfzeile entspricht der höchsten tatsächlich verfügbaren oder absolvierten Bühne. Der XP-Rang bleibt separat bestehen.
- 32 Gitarren mit 17 unterscheidbaren Modellfamilien und neu gezeichneten Korpusformen, Kopfplatten, Griffbretteinlagen, Pickups, Brücken, Reglern und Lackierungen. IDs, Preise und fiktive Modellnamen bleiben erhalten. Original-Vektorillustrationen, keine Fotos.
- Langsame, mitgelieferte Stereo-Instrumentals in Training, Studio und Konzerten; optionaler externer Soundtrack nur im Menü. Die Timing-Begleitung bleibt synchron. Windows-Audiohardware wurde nicht getestet.
- `bash test.sh` führt alle Logiktests aus; `xvfb-run -a java -Dguitar.empire.safeMode=true -cp out CareerUiTest` prüft den tatsächlichen Konzertbutton unter einer grafischen Umgebung. `UiSmokeTest` prüft Navigation und Songaufnahme.

## Version 7: Road to Legend

- Sechs Hauptbereiche statt 17 Menüpunkten. Untermenüs bündeln die vorhandenen Spielmodi; kein Modus wurde entfernt.
- Fretboard Academy: Garage und Street Stage verwenden nur die tiefen E- und A-Saiten; ab Open Mic kommt D dazu, ab Rock Hall G, ab National Tour B, ab World Tour die hohe e-Saite. Die Garage fragt nur natürliche Noten ab. Das freie Griffbrett bleibt vollständig nutzbar. Alle Saitenstufen können freiwillig geübt werden.
- Neuer Konzert-Soundcheck und Wahl zwischen Standard-Set und einer schwierigeren Zugabe (12 Sekunden weniger Zeit, ein zusätzlicher notwendiger Treffer, 25 % mehr Gage im Erfolgsfall).
- Bandplan: wähle pro Spieltag ein persönliches Ziel (Training, Konzert/Stadt-Auftrag oder neuer Song), erfülle es und hole einmalig Geld, XP, Fans und Vertrauen ab. Tagesziel und Belohnung werden gespeichert.
- Gitarrenshop mit Namenssuche, Sortierung nach Preis/Bonus/Name, Soundprofil und bestehenden Filtern. Verbesserte visuelle Gestaltung und Übersicht.
- Die alte synthetische Hintergrundmusik wurde vollständig aus dem Live-Mixer entfernt. 147 sample-basierte Gitarrentöne (49 Tonhöhen × 3 Klangfarben) werden aus dem mitgelieferten Soundfont gerendert und als PCM-Daten mitgeliefert. Sie sind auch ohne Internet verfügbar. Stereoausgabe mit Mono-Fallback, kleiner angeforderter Puffer, unabhängige Lautstärken und sanfte Absenkung der Musik während der Gitarrentöne. Kein aktives Warten mehr auf Audio-Treiberpuffer. Die tatsächliche Windows-Latenz muss auf dem Zielgerät geprüft werden.

### Hintergrundmusik (Version 8, ohne Download)

Seit Version 9 sind die Arrangements länger; für die ursprüngliche Version 8 galt: Fünf eigene Instrumental-Arrangements sind bereits in `assets/music` und in der JAR enthalten. Sie wurden mit dem vorhandenen Soundfont TimGM6mb als Stereo-WAV-Dateien gerendert. Training: 66 BPM, Studio: 70 BPM, kleine Bühnen: 74 BPM, grosse Bühnen: 80 BPM, Menü: 88 BPM. Beim eigentlichen Rhythmusspiel pausiert der freie Soundtrack, während die Begleitung aus Bass, Schlagzeug und leisen Akkorden dem eingestellten Metronomtempo folgt. Die Lautstärken bleiben unabhängig regelbar.

Optional kann im Audio Lab die CC0-Menümusik „Rock Theme 3“ (Umplix, https://opengameart.org/content/rock-theme-3) heruntergeladen werden; sie ersetzt nur die Menümusik. Bei fehlender Internetverbindung bleibt der mitgelieferte Soundtrack aktiv. Die langsamen Übungs- und Konzertstücke werden nicht durch externe Dateien ersetzt. Das optionale Herunterladen der Originaldatei konnte in der Entwicklungsumgebung nicht geprüft werden.

`tools/render_music.py` dokumentiert die Arrangements und ermöglicht das erneute Rendern mit Python, NumPy, FluidSynth und dem mitgelieferten Soundfont. Zum Spielen sind diese Werkzeuge nicht nötig.

Die Lizenz- und Herkunftsdokumentation der Gitarren-Samples sowie die Original-Soundfont-Datei und das Skript zur Erzeugung befinden sich unter `licenses/soundfont-source/`. Die Samples sind GPL-2-lizenzierte, separat dokumentierte Audiodaten. Zur Ausführung sind weder Python noch FluidSynth erforderlich.

## Was aus Version 6 erhalten bleibt


### Freie Karriere in Backstage City
- Zehn rhythmische Aufträge in acht Stadtbezirken, von kleinen Jam-Sessions bis zum eigenen Festival.
- Drei musikalische Identitäten (Club-Rock, Independent, Metal Underground) mit verschiedenen Belohnungen.
- Energie, Bandvertrauen, Ruf und Spieltage; jeder Stadt-Auftrag kann einmal pro Tag gebucht werden. Die Gebühr und Energie werden bei Annahme abgezogen, auch bei Abbruch.
- Vier zusätzliche, zusammenhängende Story-Episoden mit zwei möglichen Enden, einer Indie- und einer Club-Handlung sowie Entscheidungen mit finanziellen und sozialen Konsequenzen.
- Weitere Crew-Gespräche nach erfolgreichen Jobs. Offene Backstage-Entscheidungen aus der Hauptgeschichte bleiben gespeichert.
- Die zehn ursprünglichen Bühnen bleiben erhalten. Bestimmte Bühnen können alternativ durch Stadtruf freigeschaltet werden (seit Version 8 gelten die sichtbar ausgewiesenen Kapitelmissionen und Vorgängerbedingungen; XP und Fans sind Richtwerte).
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

## Startdiagnose (7.0.1)

`java -jar GuitarEmpire.jar` startet das Spiel ohne vorherigen Musikdownload.
`java -jar GuitarEmpire.jar --safe-mode` startet ohne Audioausgabe und ohne Laden des Soundtracks. Der Spielstand wird nicht zurückgesetzt.
Startmeldungen und Fehler werden in `guitar-empire-startup.log` im Benutzerordner protokolliert.
