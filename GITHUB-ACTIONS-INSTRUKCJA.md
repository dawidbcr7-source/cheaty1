# KEZRO CLIENT — budowanie przez GitHub Actions

Ten projekt zawiera workflow `.github/workflows/build.yml`. GitHub Actions buduje projekt na serwerze GitHuba, więc na Twoim komputerze nie musisz instalować Gradle ani IntelliJ IDEA.

## Jak uruchomić

1. Zaloguj się na https://github.com.
2. Utwórz nowe repozytorium, np. `kezro-client`. Możesz wybrać Private.
3. Rozpakuj archiwum projektu na komputerze.
4. Wgraj **zawartość folderu `KEZRO-CLIENT`** do głównego katalogu repozytorium. Nie wgrywaj samego ZIP-a jako jedynego pliku.
5. Upewnij się, że plik workflow znajduje się dokładnie pod ścieżką `.github/workflows/build.yml` w głównym katalogu repozytorium.
6. Zatwierdź (Commit) pliki.
7. Otwórz zakładkę **Actions** w repozytorium. Workflow `KEZRO CLIENT - Build Minecraft 1.21.11` powinien uruchomić się automatycznie po pushu. Możesz go też uruchomić ręcznie przez **Run workflow**.
8. Otwórz zakończone uruchomienie workflow. Jeśli wszystkie kroki są zielone, na dole strony w sekcji **Artifacts** znajdziesz `KEZRO-CLIENT-1.0.0-JAR`.
9. Pobierz artefakt i rozpakuj pobrany ZIP. W środku będzie `kezro-client-1.0.0.jar`.

## Co robi workflow

- przygotowuje Temurin JDK 21;
- instaluje Gradle 9.2.1 na serwerze GitHuba;
- uruchamia `gradle clean test build`;
- sprawdza, czy powstał produkcyjny JAR;
- sprawdza obecność `fabric.mod.json`, `KezroClient.class` i `ModuleManager.class` w JAR;
- udostępnia JAR i raport testów jako artefakty uruchomienia.

**Ważne:** JAR zostanie udostępniony tylko wtedy, gdy kompilacja, testy i kontrola zawartości zakończą się powodzeniem. Sam zielony build nie zastępuje jeszcze testu uruchomienia moda w Minecraft 1.21.11 z Fabric.
