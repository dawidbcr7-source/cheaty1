name: KEZRO CLIENT - Build Minecraft 1.21.11

on:
  push:
  pull_request:
  workflow_dispatch:

permissions:
  contents: read

jobs:
  build:
    name: Test and build KEZRO
    runs-on: ubuntu-latest
    timeout-minutes: 30

    steps:
      - name: Pobierz kod repozytorium
        uses: actions/checkout@v7

      - name: Przygotuj Java 21
        uses: actions/setup-java@v6
        with:
          distribution: temurin
          java-version: '21'
          cache: gradle

      - name: Przygotuj Gradle 9.2.1
        uses: gradle/actions/setup-gradle@v6
        with:
          gradle-version: '9.2.1'
          cache-provider: basic

      - name: Pokaż wersje środowiska
        run: |
          java -version
          gradle --version

      - name: Uruchom testy i zbuduj moda
        run: gradle --no-daemon clean test build

      - name: Sprawdź produkcyjny JAR
        shell: bash
        run: |
          set -euo pipefail
          JAR_PATH="build/libs/kezro-client-1.0.0.jar"

          if [[ ! -f "$JAR_PATH" ]]; then
            echo "Nie znaleziono oczekiwanego pliku: $JAR_PATH"
            echo "Zawartość build/libs:"
            find build/libs -maxdepth 1 -type f -print 2>/dev/null || true
            exit 1
          fi

          jar tf "$JAR_PATH" > jar-contents.txt
          grep -Fxq 'fabric.mod.json' jar-contents.txt
          grep -Fxq 'dev/kezro/client/KezroClient.class' jar-contents.txt
          grep -Fxq 'dev/kezro/client/module/ModuleManager.class' jar-contents.txt

          echo "JAR istnieje i zawiera wymagane pliki."
          ls -lh "$JAR_PATH"

      - name: Udostępnij produkcyjny JAR do pobrania
        uses: actions/upload-artifact@v7
        with:
          name: KEZRO-CLIENT-1.0.0-JAR
          path: build/libs/kezro-client-1.0.0.jar
          if-no-files-found: error
          retention-days: 30

      - name: Udostępnij raport testów
        if: always()
        uses: actions/upload-artifact@v7
        with:
          name: KEZRO-JUNIT-TEST-REPORT
          path: build/reports/tests/test/
          if-no-files-found: warn
          retention-days: 14
