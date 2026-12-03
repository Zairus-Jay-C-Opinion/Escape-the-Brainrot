# Escape the Brainrot: Reclaim Your Mind

A 2D retro psychological-horror educational RPG built in **pure Java 21 (Swing & AWT)** with zero external libraries. Players navigate corrupted psychological dungeons, manage their cognitive **Strain** and **Rot**, and defeat six "Italian Brainrot" bosses by solving live **Java Object-Oriented Programming (OOP)** challenges.

---

## Description

*Escape the Brainrot: Reclaim Your Mind* follows a late-night doomscroller trapped inside a world of decaying CRT television channels after one too many brainrot reels. Each channel hides a dark themed stage guarded by a boss representing core Java OOP pillars. To reclaim their mind and wake up in the morning, the player must explore each chamber, overcome multi-phase OOP coding battles before reaching 100 **Strain** ("Brain Fried"), and shatter all six signals.

## Problem Being Addressed

- **Learning Engagement:** Traditional OOP drills and static flashcards can feel repetitive and disconnected from problem-solving under pressure.
- **Cognitive Overload vs. AI Over-Reliance:** Students often lean on AI shortcuts without mastering underlying concepts. The game mirrors this through the **AI Assistant (`F1`)** tool—which helps at the cost of rising Strain—and **Phase 3 Corruption**, which locks all helper tools so players must rely on their own knowledge.

## Objectives

1. Reinforce all four core OOP principles (**Encapsulation, Inheritance, Polymorphism, Abstraction**) plus interfaces, exception handling, and collections through interactive gameplay.
2. Demonstrate a clean, modular multi-package Java Swing game architecture built without third-party game engines or frameworks.
3. Combine atmospheric 2D visuals, custom VHS/CRT post-processing, dynamic audio, and turn-based coding combat into a cohesive user experience.

## Target Users
- Computer Science / IT students learning or reviewing Java Object-Oriented Programming (OOP 101).
- Instructors looking for a playful demonstration of OOP architecture in pure Java.
- Casual players who enjoy retro horror aesthetics, puzzle-RPG combat, and internet meme culture.

- Introductory Computer Science / Java OOP 101 students practicing code tracing, bug spotting, syntax ordering, and concept recall.
- Instructors looking for an interactive showcase of OOP architecture in pure Java SE.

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

- **Cinematic Intro & Outro Cutscenes:** Interactive doomscrolling phone sequence (6 looping animated GIF reels with synced WAV audio), glitch transition, typewriter VHS warnings, and morning recovery ending (`CutsceneState`).
- **TV Wall Hub (`WorldMapState`):** Six selectable CRT boss channels with save/checkpoint management (`SaveManager`) and looping static audio that clears upon final victory.
- **Six Dark-Themed RPG Boss Stages (`OverworldState` & `TileMap`):** Hand-aligned `16×24` (`768×1152`) vertical scrolling maps (`Chimpanzini Bananini`, `Bombardiro Crocodilo`, `Tralalero Tralala`, `Lirili Larila`, `Tung Tung Tung Sahur`, and `Boss 67`) with unique per-stage background music, footsteps, boss sigils, and portals.
- **OOP Combat System (`BattleState`):**
  - Four challenge types: **Fill-in-the-Blank**, **Predict the Output**, **Spot the Bug**, and **Arrange Code**.
  - **Multi-Phase Bosses & Modifiers:** Enraged Phase 2 & Phase 3 transformations speed up timers, multiply wrong-answer penalties, shuffle choices, and corrupt helper tools in Phase 3.
  - **Brainrot Gauge (`Strain` & `Rot`) & Rebirth System:** Tracks cognitive Strain (`0–100`) and per-boss locked Rot, triggering "Brain Fried" resets up to the rebirth limit.
  - **Helper Tools (`F1` AI Assistant, `F2` Clue Scroll, `F3` Answer Key):** Integrated into the HUD (`Backpack` & `AiAssistant`), replenished via non-repeating post-stage OOP trivia (`BonusQuizState`).
- **End-of-Game Analytics (`ReportState`):** Displays accuracy per OOP concept, bosses defeated, rebirths, and tool usage summary.

## Controls

- **Overworld Movement:** `W A S D` or `Arrow Keys`
- **Menus / Cutscenes / Dialogue:** `Enter` / `Space` or **Mouse Click**
- **Battle Answers:** `1–4` / `A–D` / `Arrow Keys + Enter` / **Mouse Click** (or keyboard typing for text-input challenges)
- **Helper Tools in Battle:** `F1` (AI Assistant), `F2` (Clue Scroll), `F3` (Answer Key)
- **Pause / Audio Menu:** On-screen `MENU` button (World Map & Battle)

## Technologies Used

Built exclusively with **Java 21 SE** standard libraries (zero third-party dependencies or build tools):
- **`javax.swing` & `java.awt`:** Windowing (`JFrame`, `JPanel`), `Graphics2D` custom rendering, transformations, gradients, shapes, and font typography.
- **`javax.imageio` & `java.awt.image`:** Asset loading, pixel flood-fill cutouts, and GIF frame compositing (`BufferedImage`).
- **`javax.sound.sampled`:** BGM streaming/looping, cached one-shot SFX (`Clip`), and decibel volume control (`FloatControl`).
- **`java.util` & `java.io`:** Collections, shuffled challenge decks, configuration (`Properties`), and local checkpoint persistence (`savegame.properties`).

## Team Members and Roles

| Member | Primary Ownership |
|---|---|
| **Zrs** | Engine loop & windowing, cutscenes, world map hub, overworld maps, entity movement, UI rendering |
| **Andrew** | Battle state machine, multi-phase bosses, challenge types, loader & deck, AI assistant & tools |
| **Aeron** | Brainrot Gauge (`Strain`/`Rot`), rebirth & save systems, custom exceptions, documentation |

## OOP Concepts Demonstrated
- **Encapsulation**: `BrainrotGauge`, `Player`, `Boss`, `Backpack`, and `BattleTimer` keep internal state `private` and enforce invariants through controlled methods (e.g., capping Strain at `gauge.max` and preventing negative HP or Rot).
- **Inheritance**: All screens extend abstract `GameState`; `Player` extends `Entity`; all 6 bosses extend abstract `Boss`; all 4 question types extend abstract `Challenge`; consumable tools extend abstract `Item`.
- **Polymorphism**: `StateManager` updates and draws any `GameState`; `BattleState` runs any `Boss` and evaluates any `Challenge` (`PredictOutputChallenge`, `FillBlankChallenge`, `SpotTheBugChallenge`, `ArrangeCodeChallenge`) through overridden methods without type-checking each boss's rules; `Usable` items execute polymorphically.
- **Abstraction**: Abstract base classes (`GameState`, `Boss`, `Challenge`, `Entity`, `Item`) and the `Usable` interface define clear contracts separate from concrete implementations.
- **Exception Handling**: Custom checked/unchecked exceptions (`AssetLoadException`, `InvalidChallengeException`, `LevelLoadException`, `SaveDataException`, `ToolLockedException`) handle missing assets, malformed challenge files, corrupt saves, and locked battle tools gracefully.
- **Arrays & Collections**: Uses `List`, `Map`, `TreeMap`, `Set`, `EnumSet`, `ConcurrentHashMap`, `ConcurrentLinkedQueue`, and arrays for challenge decks, tile maps, key bindings, HUD boss tracking, and choice shuffling.

- **Encapsulation:** Private fields with invariant-enforcing methods in `BrainrotGauge` (clamped `0–100` strain), `Boss` (HP/phase transitions), `Backpack` (slot limits & lock validation), `Player`, and `TileMap`.
- **Inheritance:** Class hierarchies under abstract bases `GameState`, `Boss`, `Challenge`, `Item`, `Entity`, and custom `Exception` classes.
- **Polymorphism:** `StateManager` updates/draws any `GameState` polymorphically; `BattleState` evaluates any `Challenge` subclass and fights any `Boss` subclass through uniform parent contracts.
- **Abstraction:** `GameState`, `Challenge`, and the `Usable` interface (`AiAssistant`, `ClueScroll`, `AnswerKey`) hide implementation details behind clean contracts; `Config` abstracts `res/config.properties` tuning values.
- **Exception Handling:** Custom exceptions (`AssetLoadException`, `LevelLoadException`, `InvalidChallengeException`, `SaveDataException`, `ToolLockedException`) handle missing assets, corrupt saves, malformed challenge files, and locked tools safely.

## Instructions for Running the Program

Requires **JDK 21** (`java -version` should report Java 21).

**macOS / Linux**
```bash
./run.sh
```
*(Run `chmod +x run.sh` once if needed.)*

**Windows**
```bat
run.bat
```

Both scripts compile `src/` into `bin/`, copy resources from `res/` into `bin/`, and launch `Main`.

## Project Structure

```text
src/
  Main.java             Entry point
  engine/               60 FPS loop, ViewTransform scaling, StateManager, screens, Sound, AssetManager
  world/                TileMap loader & renderer (16x24 painted maps + CSV collisions)
  entity/               Entity base & tile-locked Player movement/animation
  battle/               BattleState, 6 Boss subclasses, Phase & Modifier mechanics, BattleTimer
  challenge/            Challenge hierarchy, ChallengeLoader, ChallengeDeck
  systems/              BrainrotGauge, RebirthManager, Backpack, Items, AiAssistant, SaveManager, PlayerStats
  ui/                   Hud, DialogueBox, CodeBox, ChoiceBox, BossView, FloatingTexts, UiTheme
  exception/            Custom exception classes
res/
  config.properties     Game balance & tuning values
  challenges/           Per-boss OOP question files
  maps/                 16x24 CSV collision grids & bg/ map illustrations
  sounds/               PCM WAV background tracks, ambient loops, & SFX
  sprites/              Player, boss, cutscene GIFs/scenes, & UI art
```

## Known Limitations & Future Improvements

- Audio playback relies on uncompressed 16-bit PCM `.wav` files due to `javax.sound.sampled` format limits without external codecs.
- Checkpoints save progression cleanly to a single local `savegame.properties` slot; multiple save profiles and key remapping could be added in future updates.
