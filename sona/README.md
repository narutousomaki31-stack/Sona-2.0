# SONA CLIENT (Fabric 1.21.11)

## Build
Install JDK 21 and Gradle 9.2.1, then run `gradle build` in this folder.
The JAR is `build/libs/sona-client-1.0.0.jar` (not the -sources one).
Without a local setup: push the folder to GitHub; the included workflow builds the JAR (Actions > build > Artifacts).

## Install
Install Fabric Loader for 1.21.11, then put the JAR and Fabric API into `.minecraft/mods`.

## Use
Right Shift opens the menu. Left click toggles, right click shows settings. Hold C to zoom.
Settings are saved in `config/sona.json`.

Font: Poppins (SIL OFL, see assets/sona/font/OFL.txt).
