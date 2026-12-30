# Bot Panel (Fabric 1.21.11) - pakiet z CI

Zawiera poprawione `settings.gradle` (repozytorium Fabric Maven), `build.gradle` oraz workflow GitHub Actions (`.github/workflows/build.yml`).

## Jak zbudowac .jar przez GitHub Actions
1. Wrzuc zawartosc folderu do repozytorium na GitHubie.
2. Wejdz w zakladke **Actions** -> **Build Fabric Mod** -> **Run workflow**.
3. Pobierz artefakt `fabric-mod-jar` i wyjmij plik `.jar` (bez `-sources` / `-dev`).
