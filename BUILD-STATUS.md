# KEZRO CLIENT — status walidacji ETAPU 2

## Wynik

Źródła i testy ETAPU 2 zostały dodane do projektu. Produkcyjny JAR nie został zbudowany w tym środowisku i nie jest dołączony.

## Co udało się sprawdzić

- JDK dostępne w środowisku: OpenJDK `21.0.12.1`.
- Pliki projektu z ETAPU 1 zostały przeanalizowane i zachowane; Minecraft 1.21.11, JDK 21, Loader 0.20.1, Loom Remap 1.14.10, Gradle 9.2.1 i Fabric API 0.141.7+1.21.11 pozostały przypięte.
- Plik `fabric.mod.json` pozostaje client-only z entrypointem `dev.kezro.client.KezroClient`.
- Kod produkcyjny i testowy skompilował się przez `javac --release 21 -Xlint:all` z tymczasowymi stubami API Fabric, SLF4J i JUnit.
- Wykonano wszystkie 14 metod testowych przez lokalny tymczasowy runner i shim asercji; 14 zakończyło się powodzeniem.
- Plik `fabric.mod.json` został zachowany i jego zawartość jest poprawnym JSON-em w projekcie źródłowym.

## Czego nie udało się wykonać

Próba uruchomienia `./gradlew --version` zakończyła się przed startem Gradle:

```text
curl: (6) Could not resolve host: services.gradle.org
```

W środowisku nie ma zainstalowanego Gradle ani pobranej dystrybucji Gradle 9.2.1. Nie ma również cache zależności Gradle/Maven. Z tego powodu nie można było pobrać Loom, Fabric API, JUnit ani artefaktów Minecraft.

W konsekwencji nie zostały uruchomione:

- `gradlew test` z prawdziwym JUnit Platform,
- `gradlew build`,
- zadanie Loom `remapJar`,
- `runClient` dla Minecraft 1.21.11.

## Ważne ograniczenie

Kompilacja `javac` ze stubami sprawdza składnię, typy własnego kodu oraz logikę testów, ale nie potwierdza zgodności z rzeczywistymi binariami Fabric/Minecraft ani nie zastępuje Gradle/Loom. Tymczasowe stuby nie są częścią archiwum projektu.

Nie utworzono pustego ani zastępczego pliku JAR. Plik `kezro-client-1.0.0.jar` należy wygenerować po przywróceniu dostępu do `services.gradle.org`, `maven.fabricmc.net` i Maven Central:

```sh
./gradlew test build
```

Wynik produkcyjny powinien znajdować się w `build/libs/kezro-client-1.0.0.jar` i pochodzić z zadania Loom `remapJar`.
