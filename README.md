# Totem Rush

Client-side totem-swap practice for Minecraft Java 1.21.11 (Fabric).

**Status:** source complete. The JAR has **not** been built or run in Minecraft yet; see "Verification".

## Build the JAR
You need an internet connection; the first build downloads Minecraft and takes several minutes.

**Windows:** install JDK 21 (for example Eclipse Temurin 21), unzip the project, double-click `BUILD_WINDOWS.bat`.
**Any system:** run `./gradlew build` (Windows: `gradlew.bat build`).
**Without installing Java:** put the project in a new GitHub repository (include the `.github` folder),
open the Actions tab, and download the `totemrush-jar` artifact from the finished "Build mod" run.

The mod is `build/libs/totemrush-1.0.0.jar` (not the `-sources` one).

## Install
1. Install Fabric Loader (0.18.4 or newer) for Minecraft 1.21.11.
2. Put Fabric API (0.141.3+1.21.11 or a newer 1.21.11 build) and `totemrush-1.0.0.jar` in `.minecraft/mods`.
3. Start the game with the Fabric profile. Nothing is needed on the server.

## Use
- Press **O** in a world (rebind in Options > Controls > Key Binds, under "Totem Rush").
- Pick GUI Scale and Difficulty, then **Start Totem Practice**.
- Hover a totem and press your swap-offhand key (F) or a hotbar key (1-9). One totem must go to the
  offhand and the other to any hotbar slot, in either order.
- The 60 s timer starts on your first successful placement.
- Press **O** (or Esc) to end early; press it again to close the results.
- Drag the MISS text to move it. A grey "MISS (drag)" shows before your first placement for this.

Settings are saved in `config/totemrush.json`. Delete it to reset them.

## Choices made where the spec was silent or open
- **Normal, second row:** the range is one row either way, so a totem in the second row can have its
  partner above. For downward only, change `SpawnRules.validSecondPositions` and its tests.
- A practice key pressed while not over any totem (including outside the inventory) is a miss.
- A second totem sent to the hotbar in the same round is a miss, even to a different slot.
- Holding a key counts as one press.
- Esc during practice ends the session and shows results.
- GUI scale levels are screen pixels per GUI unit (the same unit as Minecraft's option). If your
  Minecraft scale is above 5, level 5 equals it and the lower levels step down from there.
  A scale too big for the window is shown as "(capped)".
- The inventory's player-preview box is left empty, and there is no recipe book button.

## Verification
Done:
- Game rules (`src/coreTest`): all spawn positions in both difficulties, placement order, misses,
  timer, pair timing, accuracy, scale and MISS-position maths. `gradlew build` runs these too.
- All sources compile against hand-written stand-ins for the Minecraft and Fabric classes, with
  signatures taken from the online 1.21.11 Yarn documentation where found and from knowledge elsewhere.
- No calls to the player inventory, interaction manager, network handler or any ScreenHandler.

Not done: a real Gradle/Loom build and any in-game test.

### In-game checklist
- [ ] At your current GUI scale, the practice inventory is the same size as the E inventory.
- [ ] Changing the mod's scale leaves Options > Video > GUI Scale unchanged.
- [ ] Armor/shield icons and slot highlight appear correctly (no purple-black squares).
- [ ] F and 1-9 change nothing in your real hands or hotbar.
- [ ] Rebound offhand/hotbar keys (including mouse buttons) work.
- [ ] O opens the menu, ends practice, closes results, and does not reopen the menu.
- [ ] MISS drags, stays put after restarting the game.

## Files
```
.github/workflows/build.yml
.gitignore
BUILD_WINDOWS.bat
README.md
build.gradle
gradle.properties
gradle/wrapper/gradle-wrapper.jar
gradle/wrapper/gradle-wrapper.properties
gradlew
gradlew.bat
settings.gradle
src/coreTest/java/com/totemrush/core/CoreTests.java
src/main/java/com/totemrush/client/TotemRushClient.java
src/main/java/com/totemrush/client/config/ModConfig.java
src/main/java/com/totemrush/client/screen/HeldKeys.java
src/main/java/com/totemrush/client/screen/MainMenuScreen.java
src/main/java/com/totemrush/client/screen/PracticeScreen.java
src/main/java/com/totemrush/client/screen/ResultsScreen.java
src/main/java/com/totemrush/client/screen/TotemRushScreen.java
src/main/java/com/totemrush/client/screen/VanillaDraw.java
src/main/java/com/totemrush/core/Difficulty.java
src/main/java/com/totemrush/core/GuiScales.java
src/main/java/com/totemrush/core/InventoryLayout.java
src/main/java/com/totemrush/core/PracticeLayout.java
src/main/java/com/totemrush/core/PracticeSession.java
src/main/java/com/totemrush/core/Rect.java
src/main/java/com/totemrush/core/SessionResults.java
src/main/java/com/totemrush/core/SlotRef.java
src/main/java/com/totemrush/core/SpawnRules.java
src/main/resources/assets/totemrush/icon.png
src/main/resources/assets/totemrush/lang/en_us.json
src/main/resources/fabric.mod.json
```
