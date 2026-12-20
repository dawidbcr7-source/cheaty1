# KEZRO CLIENT — Etap 2: Core + Module Manager

Projekt Fabric client-only dla **Minecraft Java Edition 1.21.11**. Etap 2 dodaje centralny rejestr modułów, kategorie, cykl życia modułów, aktualizowanie aktywnych modułów na końcu ticka klienta oraz testy jednostkowe.

## Zablokowane wersje

| Element | Wersja |
|---|---:|
| Minecraft | `1.21.11` |
| Java / JDK | `21` |
| Fabric Loader | `0.20.1` |
| Fabric Loom | `1.14.10` (`net.fabricmc.fabric-loom-remap`) |
| Gradle | `9.2.1` |
| Fabric API | `0.141.7+1.21.11` |
| Mapowania | Official Mojang Mappings |
| JUnit Jupiter | `5.11.4` |

## Wymagania

- JDK 21 z poprawnie ustawionym `JAVA_HOME`.
- IntelliJ IDEA.
- Dostęp do internetu przy pierwszym uruchomieniu, aby pobrać Gradle, Loom, Minecraft, mapowania i zależności.

## Budowanie i testy

Windows (PowerShell lub CMD):

```bat
gradlew.bat --version
gradlew.bat test build
```

Linux / macOS:

```sh
./gradlew --version
./gradlew test build
```

Testy wykorzystują JUnit 5 i nie wymagają uruchamiania pełnego Minecrafta.

Po poprawnym buildzie produkcyjny, zremapowany plik moda powinien znaleźć się w:

```text
build/libs/kezro-client-1.0.0.jar
```

Dla obfuskowanego Minecraft 1.21.11 artefaktem do publikacji jest wynik zadania Loom `remapJar`, a nie development JAR.

## Uruchomienie Minecrafta w środowisku developerskim

Windows:

```bat
gradlew.bat runClient
```

Linux / macOS:

```sh
./gradlew runClient
```

To uruchamia Minecraft 1.21.11 z KEZRO w środowisku developerskim Loom.

## IntelliJ IDEA

1. Rozpakuj projekt.
2. Otwórz folder `KEZRO-CLIENT` jako projekt Gradle.
3. W `Settings → Build, Execution, Deployment → Build Tools → Gradle` ustaw Gradle JVM na JDK 21.
4. Poczekaj na synchronizację Gradle.
5. Uruchom `test`, `build`, a następnie `runClient`.

## Architektura ETAPU 2

- `ModuleCategory` definiuje pięć kategorii ze stabilnymi, małymi literami ID.
- `Module` przechowuje metadane, kategorię i stan oraz kontroluje `onEnable`, `onDisable` i `onTick`.
- `ModuleManager` rejestruje moduły w stabilnej kolejności, wykrywa duplikaty, wyszukuje moduły, filtruje kategorie i aktualizuje aktywne moduły.
- `KezroClient` rejestruje `ModuleManager.tick()` w `ClientTickEvents.END_CLIENT_TICK`.

Rejestr modułów jest na tym etapie pusty — konkretne moduły funkcjonalne będą dodawane w kolejnych etapach. To celowe; nie wprowadzamy atrap ani przykładowych funkcji produkcyjnych.

### Zasady cyklu życia

- Wielokrotne włączenie aktywnego modułu nie wywołuje ponownie `onEnable`.
- Wielokrotne wyłączenie nie wywołuje ponownie `onDisable`.
- Nieudane `onEnable` pozostawia moduł wyłączony.
- Nieudane `onDisable` również pozostawia moduł wyłączony, aby nie otrzymywał ticków.
- Wyjątek RuntimeException w `onTick` jest logowany, a wadliwy moduł zostaje wyłączony; pozostałe moduły nadal otrzymują tick.
- Zarządzanie modułami odbywa się na głównym wątku klienta Minecraft. Manager nie tworzy własnych wątków ani snapshotu na każdy tick.

## Instalacja produkcyjnego JAR

Po poprawnym wykonaniu `build` skopiuj zremapowany JAR z `build/libs/` do folderu `mods` instancji Minecraft 1.21.11 uruchamianej przez Fabric Loader. Fabric API musi być również zainstalowane jako osobny mod.

## Bootstrap Gradle

Pliki `gradlew` i `gradlew.bat` dołączone do archiwum są lekkimi skryptami bootstrapującymi przypięty Gradle 9.2.1. Pobierają oficjalne archiwum Gradle i sprawdzają SHA-256 przed rozpakowaniem. Nie są to standardowe skrypty Gradle Wrapper i archiwum nie zawiera `gradle-wrapper.jar`; zachowano ten mechanizm z poprzedniego etapu.
