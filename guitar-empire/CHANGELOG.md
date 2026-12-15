# Guitar Empire 9.0 — Encore

- Individuelles Griffbrett-Training mit Lernkarte, 12-Fragen-Runden und gespeicherten Fortschritten.
- Rhythmische Live-Konzerte als alternativer Karriereweg ab Open Mic, Bestleistungen und Sterne.
- Optionale Empire-Manufaktur mit personalisierbaren Signature-Gitarren, Produktionskosten, Lager und Tagesverkauf.
- Überarbeitete Startseite, Karten, Sektionsgrafiken, Bühnen, Gitarrenshop und Detailansichten.
- Längere und abwechslungsreichere mitgelieferte Instrumentalstücke; weichere Audiowechsel und Kalibrierung.
- Rückgängig-Funktion im Riff-Labor; bessere Hinweise für Albumproduktion und Käufe.
- Bestehende Spielstände und Katalog-IDs werden beibehalten. Neue Lern- und Bestleistungsdaten werden erst ab Version 9 aufgezeichnet.

## Tests
- `bash test.sh`: bisherige und neue Logik-/Rendering-/Audiadatentests.
- `CareerUiTest`: tatsächliche Karrierefreischaltungen.
- `UiSmokeTest`: Navigation, Aufnahme mit realen Leertastenereignissen, Speicher und Auftragsbuchung.
- `Version9UiTest`: Lernrunde, Manufaktur und Abschluss eines Rhythmuskonzerts (simulierte Zeitbasis).

Die grafischen Tests wurden unter Linux/Xvfb ohne Audiohardware durchgeführt. Die Klangqualität und Ausgabelatenz auf Windows wurden nicht gemessen. Die Musik und Instrumentengrafiken sind eigene, offline verfügbare Arrangements beziehungsweise Vektorgrafiken; keine realen Gitarrenaufnahmen oder Fotografien.
