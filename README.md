# Escape the Brainrot: Reclaim Your Mind

A Java 2D retro horror adventure game built for our OOP 101 Final Project. Players battle Italian brainrot meme bosses by solving Java Object-Oriented Programming challenges, lowering their Brainrot Gauge (Rot & Strain) to reclaim their mind.

---

## Project Title
**Escape the Brainrot: Reclaim Your Mind**

## Description
*Escape the Brainrot: Reclaim Your Mind* blends retro VHS horror aesthetics with an interactive Java OOP study game. Trapped inside a haunted CRT TV wall of endless doomscrolling feeds, the player explores themed tile-based levels and confronts 6 iconic brainrot bosses—each guarding a core OOP pillar. Every correct Java answer deals damage to the boss and relieves mental **Strain**, while hesitation and mistakes push Strain toward `100` (**Brain Fried**). Defeating each boss permanently clears its locked **Rot**, culminating in a 3-phase showdown against the Final Boss **67**.

## Problem Being Addressed
Many introductory programming students find Object-Oriented Programming concepts (Encapsulation, Inheritance, Polymorphism, Abstraction) dry or intimidating when practiced only through static worksheets. At the same time, short-form doomscrolling ("brainrot") makes it hard to sustain focus while studying. This project turns OOP practice into an engaging, high-stakes boss-rush adventure that reinforces real Java syntax and runtime behavior under light time pressure.

## Objectives
- Reinforce core Java OOP concepts through four interactive challenge formats (`Predict Output`, `Fill in the Blank`, `Spot the Bug`, and `Arrange the Code`).
- Demonstrate clean Object-Oriented design naturally in Java 21 using only the standard library (Swing, AWT, `javax.imageio`, `javax.sound.sampled`, and `java.util.Properties`).
- Deliver a complete, playable 2D game loop featuring level selection, tile-locked exploration, multi-phase boss battles, resource management, save/load checkpoints, and retro VHS visual/audio polish.

## Target Users
- Computer Science / IT students learning or reviewing Java Object-Oriented Programming (OOP 101).
- Instructors looking for a playful demonstration of OOP architecture in pure Java.
- Casual players who enjoy retro horror aesthetics, puzzle-RPG combat, and internet meme culture.

---

## Main Features
- **CRT TV-Wall Level Select (`WorldMapState`)**: 6 boss channels with static `NO SIGNAL` locked screens, animated silhouettes, unlock progression, and `CLEARED` displays.
- **6 Distinct Bosses & Multi-Phase Combat**:
  | # | Boss | OOP Pillar | Phases | HP (Questions) | Challenge Types |
  |---|---|---|---|---|---|
  | 1 | **Chimpanzini Bananini** | Encapsulation | 1 | 2 | `PREDICT_OUTPUT` |
  | 2 | **Bombardiro Crocodilo** | Inheritance | 1 | 4 | `PREDICT_OUTPUT`, `ARRANGE`, `FILL_BLANK`, `SPOT_BUG` |
  | 3 | **Tralalero Tralala** | Polymorphism | 2 | 5 (`3 P1 + 2 P2`) | `PREDICT_OUTPUT`, `ARRANGE`, `SPOT_BUG` |
  | 4 | **Lirilì Larilà** | Abstraction | 2 | 7 (`3 P1 + 4 P2`) | `ARRANGE`, `FILL_BLANK`, `SPOT_BUG` |
  | 5 | **Tung Tung Tung Sahur** | All 4 Pillars | 3 | 6 (`2 P1 + 3 P2 + 1 P3`) | All 4 types |
  | 6 | **67 (Final Boss)** | All 4 Pillars + Climax | 3 | 7 (`1 P1 + 2 P2 + 4 P3`) | All 4 types + existential climax question |
- **Separate Rot & Strain Meters (`BrainrotGauge`)**:
  - **Rot** starts at `40` (`6` per concept boss, `10` for Final Boss 67) and only drops when a boss is defeated.
  - **Strain** starts at `50`, rises on wrong answers and timer ticks, drops on correct answers, and fries the player at `100`.
- **Phase Modifiers**: Phase 2 (`ENRAGED` / `OVERCLOCK`) increases Strain speed and wrong-answer penalties; Phase 3 (`FINAL` / `OVERDRIVE`) further accelerates Strain ticks and scrambles multiple-choice (`A–D`) option order.
- **Per-Boss Maps & Animated Character**: Custom tile-art levels (`res/maps/map_*.csv`), animated directional walking player sprites (`res/sprites/player/`), and boss-defeat return portals.
- **Backpack, Consumables & AI Assistant**: In-battle HUD slots for **AI Assistant** (`F1`), **Clue Scroll** (`F2`), and **Answer Key** (`F3`), governed by `ToolLockedException` (locked after max rebirths and during Final Boss 67).
- **Checkpoints, Save/Load & Rebirths**: Persistent checkpoint saving via `java.util.Properties` (`SaveManager`) and rebirth tracking (`RebirthManager`).
- **Anti-Cheat Pause Menu**: Pressing `Esc` during battle pauses `BattleTimer`, hides the code terminal so players cannot stall to look up answers, and provides an audio mute toggle.
- **Retro VHS Visuals & Full Audio Polish**: Custom VHS scanline/glitch shader (`ScreenEffect`), rain & lightning title screen, 6 retro SFX WAVs (`click`, `hit`, `wrong`, `phase_change`, `portal`, `fried`), and 5 distinct looping BGM tracks (Title, TV Wall, Overworld, Boss Battle, and Final Boss 67).
- **Externalized Config & Challenges**: All balance numbers live in `res/config.properties` and all questions are loaded from text files in `res/challenges/`.

---

## Controls

| Screen | Input | Action |
|---|---|---|
| **Global** | `F11` (Windows/Linux) / `Cmd + Ctrl + F` (macOS) | Toggle Fullscreen |
| **Title Screen** | `Arrow Keys` / `WASD` / Mouse | Select menu option |
| | `Enter` / Left Click | Confirm (`New Game`, `Load Game`, `Exit`) |
| **TV-Wall Level Select** | `Arrow Keys` / `WASD` / Mouse | Highlight a TV channel |
| | `Enter` / Left Click | Enter unlocked boss level |
| **Overworld / Map** | `Arrow Keys` / `WASD` | Move tile-by-tile (step on red tile to fight, portal to return) |
| **Boss Battle** | `1–4` / `A–D` / `Up & Down + Enter` / Left Click | Pick a multiple-choice answer |
| | Keyboard + `Enter` | Type answer (`Fill in the Blank`, `Arrange`, `Spot the Bug`) |
| | Left Click on code line | Select buggy line (`Spot the Bug`) |
| | Mouse Wheel | Scroll long code snippets in `CodeBox` |
| | `F1` / Click Slot 1 | Use **AI Assistant** |
| | `F2` / Click Slot 2 | Use **Clue Scroll** |
| | `F3` / Click Slot 3 | Use **Answer Key** |
| | `Esc` / Click Pause | Open Anti-Cheat Pause Menu / Toggle Audio Mute |

---

## Technologies Used
- **Java 21** (standard library only — no third-party libraries, no Maven/Gradle dependencies)
- **Swing & AWT** (`JFrame`, `JPanel`, `Graphics2D`, custom 60 FPS game loop)
- **`javax.imageio`** for PNG/JPEG sprites and tile art
- **`javax.sound.sampled`** for WAV sound effects and looping BGM
- **`java.util.Properties`** for configuration (`res/config.properties`) and save files

---

## Team Members and Roles
| Member | GitHub | Role & Ownership |
|---|---|---|
| **Zrs (Zairus Jay C. Opinion)** | `@Zairus-Jay-C-Opinion` | Project scaffold, `engine/`, `world/`, `entity/`, `ui/`, `Main.java`, CRT TV-Wall Level Select, VHS effects, tile maps & sprites |
| **Andrew (Andrew De Leon)** | `@andrewdeleon8089-cpu` | `battle/`, `challenge/`, `res/challenges/`, core battle loop, challenge loader/types, Bombardiro Crocodilo & Tung Tung Tung Sahur |
| **Kiel / Aeron (Aeron)** | `@aeronautic005` | `systems/`, `exception/`, `docs/`, `README.md`, `BrainrotGauge`, Lirilì Larilà, Phase 3 engine & Boss 67, challenge verification, SFX & BGM audio system |

---

## OOP Concepts Demonstrated
- **Encapsulation**: `BrainrotGauge`, `Player`, `Boss`, `Backpack`, and `BattleTimer` keep internal state `private` and enforce invariants through controlled methods (e.g., capping Strain at `gauge.max` and preventing negative HP or Rot).
- **Inheritance**: All screens extend abstract `GameState`; `Player` extends `Entity`; all 6 bosses extend abstract `Boss`; all 4 question types extend abstract `Challenge`; consumable tools extend abstract `Item`.
- **Polymorphism**: `StateManager` updates and draws any `GameState`; `BattleState` runs any `Boss` and evaluates any `Challenge` (`PredictOutputChallenge`, `FillBlankChallenge`, `SpotTheBugChallenge`, `ArrangeCodeChallenge`) through overridden methods without type-checking each boss's rules; `Usable` items execute polymorphically.
- **Abstraction**: Abstract base classes (`GameState`, `Boss`, `Challenge`, `Entity`, `Item`) and the `Usable` interface define clear contracts separate from concrete implementations.
- **Exception Handling**: Custom checked/unchecked exceptions (`AssetLoadException`, `InvalidChallengeException`, `LevelLoadException`, `SaveDataException`, `ToolLockedException`) handle missing assets, malformed challenge files, corrupt saves, and locked battle tools gracefully.
- **Arrays & Collections**: Uses `List`, `Map`, `TreeMap`, `Set`, `EnumSet`, `ConcurrentHashMap`, `ConcurrentLinkedQueue`, and arrays for challenge decks, tile maps, key bindings, HUD boss tracking, and choice shuffling.

---

## Instructions for Running the Program
You need **JDK 21** installed (`java -version` should report version 21).

### macOS / Linux
```bash
chmod +x run.sh   # only needed the first time
./run.sh
```

### Windows
Double-click `run.bat`, or run in PowerShell / Command Prompt from inside the project folder:
```powershell
.\run.bat
```

Both scripts compile `src/` into `bin/`, copy `res/` into `bin/`, and launch `Main`. They automatically locate the project directory even if the folder path contains spaces or non-ASCII characters.

---

## Sample Screenshots
Gameplay screenshots and testing evidence are stored in the `screenshots/` directory, and the class architecture diagram is available at `docs/UML_diagram.png`.

---

## Asset Credits
- **Boss Sprites, UI Artwork, Player Sprites & Tile Art** (`res/sprites/`): Custom pixel-art and retro horror visual assets created for this project and processed with our in-house Java chroma-key cutout utility (`tools/CutoutSprite.java`).
- **Sound Effects & Background Music** (`res/sounds/`):
  - Ambient storm audio (`rain.wav`, `thunder.wav`) for the Title Screen.
  - Original synthesized retro horror WAV sound effects (`click.wav`, `hit.wav`, `wrong.wav`, `phase_change.wav`, `portal.wav`, `fried.wav`) and looping BGM tracks (`bgm_title.wav`, `bgm_tv_wall.wav`, `bgm_overworld.wav`, `bgm_battle.wav`, `bgm_boss67.wav`) generated in Java using `javax.sound.sampled`.
- **OOP Challenge Decks** (`res/challenges/`): Original Java OOP questions authored and verified locally with `javac` / `java` by the team.

---

## Known Limitations
- Audio playback depends on the host OS having an available Java Sound output device (if unavailable, the game runs silently without crashing).
- Single-slot local checkpoint save file stored via `java.util.Properties` (no cloud sync or multiple save profiles).

## Future Improvements
- Add an animated ending screen and detailed post-game `PlayerStats` report card (accuracy per OOP pillar, solve time, rebirths, and manual vs. AI solves).
- Add an intro story cutscene before entering the CRT TV-Wall Level Select.
- Add collectible overworld items and interactive hint NPCs on exploration maps.
- Add player sprite visual states that react dynamically to current Rot and Strain levels.

---

## Project Contributors
- **Zairus Jay C. Opinion** (`@Zairus-Jay-C-Opinion`)
- **Andrew De Leon** (`@andrewdeleon8089-cpu`)
- **Aeron / Kiel** (`@aeronautic005`)
