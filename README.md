# Reisekosten mit MEAK

Eine Dienstreise erfassen, Belege hochladen und die Abrechnung zur Genehmigung einreichen. Zwei Browser zeigen, wie die Entscheidung ohne erneutes Laden bei der reisenden Person ankommt.

![Annas Reisen mit Entwurf, eingereichter und genehmigter Abrechnung](docs/reisekosten.png)

## Lokal starten

Du brauchst ein JDK 25. Der Gradle Wrapper liegt bei. Setze beim ersten Start ein eigenes Demo-Passwort, zum Beispiel in Bash oder Zsh.

```sh
read -s REISEKOSTEN_DEMO_PASSWORD
export REISEKOSTEN_DEMO_PASSWORD
./gradlew meakRun
```

1. Öffne [Meine Reisen](http://localhost:8080/trips.html) als **anna**. Über „Neue Reise“ legst du einen Entwurf an. Öffne die Reise und erfasse eine Ausgabe mit einem fiktiven PDF-, PNG- oder JPEG-Beleg bis 5 MiB. Reiche die Reise ein.
2. Öffne in einem privaten Browserfenster als **vera** die [Genehmigungen](http://localhost:8080/genehmigungen.html). Lehne die Reise mit einer Begründung ab. Anna kann sie korrigieren und erneut einreichen. Genehmige sie anschließend.
3. Filtere als Anna die [Übersicht](http://localhost:8080/uebersicht.html) nach Monat und Status. Für die Monatssumme zählt das Belegdatum. Für die Beispieldaten wähle November oder Dezember 2026.
4. **ben** hat eine eigene Reiseliste und sieht Annas Entwürfe nicht.

Nur für lokale Demos mit fiktiven Daten. Alle drei Konten teilen das Startpasswort. Vorhandene Passwörter bleiben beim Neustart erhalten. H2-Daten und Belegdateien liegen unter `data/`. Halte diesen Ordner privat. Die Demo ersetzt keine produktive Belegablage oder Benutzerverwaltung.

## Was der Code zeigt

- [TripFormFrontlet](src/main/java/de/example/reisekosten/trip/TripFormFrontlet.java) bindet das Formular. [TripMapper](src/main/java/de/example/reisekosten/trip/TripMapper.java) übernimmt mit MapStruct nur bearbeitbare Felder.
- [TripServiceImpl](src/main/java/de/example/reisekosten/trip/TripServiceImpl.java) prüft Eigentümer, Status, Reisezeitraum und Belege. [TripRepository](src/main/java/de/example/reisekosten/trip/TripRepository.java) filtert per SQL.
- [ApprovalListFrontlet](src/main/java/de/example/reisekosten/trip/ApprovalListFrontlet.java) benötigt die Managerrolle. Refresh-Events aktualisieren die offenen Listen.
- [TripsPageTest](src/test/java/de/example/reisekosten/trip/TripsPageTest.java) prüft die Oberfläche und die Trennung der Konten mit einer H2-Datenbank im Arbeitsspeicher.

## Prüfen

```sh
./gradlew meakValidate test
```

Gebaut mit [MEAK Boot 0.5.0](https://meak.dev/).
