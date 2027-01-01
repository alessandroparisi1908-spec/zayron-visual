# Zayron Visual (Fabric, Minecraft 1.21.11)

## Creare il .jar online (GitHub)
1. Crea un repository su github.com e carica TUTTO il contenuto di questa cartella, compresa `.github`.
2. Scheda **Actions** > **build** > **Run workflow**.
3. A fine build scarica l'artifact `zayron-visual-jar`.

## Creare il .jar sul PC (serve JDK 25)
Windows: `gradlew.bat build` - Linux/macOS: `./gradlew build`. Il file è in `build/libs/`.

## Installazione
Fabric Loader + Fabric API per 1.21.11, poi copia il .jar in `mods/`.

## Comandi
Shift destro: menu. Click: attiva/disattiva. Click destro: impostazioni. C: zoom.

## Licenze
Font Manrope: SIL OFL 1.1 (assets/zayronvisual/font/OFL-manrope.txt).
