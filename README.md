# Escape the Brainrot: Reclaim Your Mind

![Escape the Brainrot: Reclaim Your Mind](screenshots/title_screen.jpg)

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

- Computer Science / OOP 101 students practicing code tracing, bug spotting, syntax ordering, and Java OOP concepts under time pressure.
- Instructors evaluating an interactive Java Swing game built with pure standard libraries.

## Main Features

- **Cinematic Intro & Outro Cutscenes (`CutsceneState`):** Interactive doomscrolling phone sequence (6 looping animated GIF reels with synced WAV audio), VHS glitch warning transition, and morning recovery ending (`bgm_outro.wav`).

| Interactive Doomscroll Reels | VHS Warning Sequence | TV Void Awakening | Morning Recovery Ending |
| :---: | :---: | :---: | :---: |
| ![Intro Phone Reels](screenshots/highlights/intro_phone_reels.jpg) | ![VHS Warning](screenshots/highlights/intro_vhs_warning.jpg) | ![TV Void Awakening](screenshots/highlights/intro_tv_void.jpg) | ![Morning Recovery Ending](screenshots/highlights/outro_morning.jpg) |

- **TV Wall Hub (`WorldMapState`):** Six CRT channels (`Chimpanzini Bananini`, `Bombardiro Crocodilo`, `Tralalero Tralala`, `Lirili Larila`, `Tung Tung Tung Sahur`, and Final Boss `67`) with unlock progression, looping static audio, and `Save & Quit` checkpoint persistence.

| Initial TV Wall Hub | Final Boss 67 Unlocked |
| :---: | :---: |
| ![TV Wall Start](screenshots/highlights/world_map_start.jpg) | ![TV Wall Boss 67 Unlocked](screenshots/highlights/world_map_boss67_unlocked.jpg) |

- **Six Dark-Themed RPG Stages (`OverworldState` & `TileMap`):** Hand-aligned `16×24` (`768×1152`) vertical scrolling maps with unique per-stage background music (`bgm_overworld`, `bgm_bombardiro`, `bgm_tralalero`, `bgm_lirili`, `bgm_tung`, `bgm_67`), footsteps, glowing boss sigils, and defeated-boss portals.

| Arcade Boss Sigil (`Chimpanzini`) | Defeated Boss Portal | Infinite Library (`Lirili`) | Server Cathedral (`Boss 67`) |
| :---: | :---: | :---: | :---: |
| ![Chimpanzini Map Sigil](screenshots/highlights/map_chimpanzini_sigil.jpg) | ![Portal Opened](screenshots/highlights/map_portal_opened.jpg) | ![Lirili Library Dungeon](screenshots/highlights/map_lirili_dungeon.jpg) | ![Boss 67 Cathedral](screenshots/highlights/map_67_cathedral.jpg) |

- **Multi-Phase OOP Combat (`BattleState`):**
  - Four challenge types (`PredictOutputChallenge`, `FillBlankChallenge`, `SpotTheBugChallenge`, and `ArrangeCodeChallenge`) loaded from `res/challenges/`.
  - Multi-phase boss transformations (`Phase 2` / `Phase 3`) that accelerate the timer, multiply wrong-answer penalties, shuffle choices, and corrupt helper tools in Phase 3.

| Fill-in-the-Blank (`Bombardiro`) | Phase 2 Enraged (`Tralalero`) | Phase 3 Tool Corruption (`Tung`) | Final Battle (`Boss 67`) |
| :---: | :---: | :---: | :---: |
| ![Bombardiro Battle](screenshots/highlights/battle_bombardiro.jpg) | ![Tralalero Phase 2](screenshots/highlights/battle_phase2_tralalero.jpg) | ![Tung Phase 3 Corruption](screenshots/highlights/battle_phase3_tung_corrupt.jpg) | ![Boss 67 Battle](screenshots/highlights/battle_boss67.jpg) |

- **Helper Tools (`F1`–`F3`), Anti-Cheat Pause & Bonus Supply Quizzes:** HUD slots for `AI Assistant` (`F1`), `Clue Scroll` (`F2`), and `Answer Key` (`F3`), non-repeating post-stage OOP trivia (`BonusQuizState`), plus an anti-cheat pause screen that hides the code terminal.

| AI Assistant (`F1`) | Clue Scroll (`F2`) | Bonus Supply Quiz | Anti-Cheat Pause Menu |
| :---: | :---: | :---: | :---: |
| ![AI Assistant](screenshots/highlights/tool_ai_assistant.jpg) | ![Clue Scroll](screenshots/highlights/tool_clue_scroll.jpg) | ![Bonus Supply Quiz](screenshots/highlights/bonus_supply_quiz.jpg) | ![Anti-Cheat Pause](screenshots/highlights/pause_anticheat.jpg) |

- **Brainrot Gauge (`Strain` & `Rot`), Brain Fried & End-of-Game Analytics (`ReportState`):** Tracks cognitive Strain (`0–100`) and per-boss locked Rot; hitting 100 Strain triggers **Brain Fried** rebirths up to the rebirth cap, and clearing all bosses displays a full per-OOP-concept accuracy report.

| Brain Fried Overload (`Rebirth`) | End-of-Game OOP Accuracy Report |
| :---: | :---: |
| ![Brain Fried Glitch](screenshots/highlights/brain_fried_glitch.jpg) | ![End Report](screenshots/highlights/end_report.jpg) |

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

- **Encapsulation:** Private fields with invariant-enforcing methods in `BrainrotGauge` (clamped `0–100` strain), `Boss` (HP/phase transitions), `Backpack` (slot limits & lock validation), `Player`, `BattleTimer`, and `TileMap`.
- **Inheritance:** Class hierarchies under abstract bases `GameState`, `Boss`, `Challenge`, `Item`, `Entity`, and custom `Exception` classes.
- **Polymorphism:** `StateManager` updates/draws any `GameState` polymorphically; `BattleState` evaluates any `Challenge` subclass and fights any `Boss` subclass through uniform parent contracts.
- **Abstraction:** `GameState`, `Challenge`, and the `Usable` interface (`AiAssistant`, `ClueScroll`, `AnswerKey`) hide implementation details behind clean contracts; `Config` abstracts `res/config.properties` tuning values.
- **Exception Handling & Collections:** Custom exceptions (`AssetLoadException`, `LevelLoadException`, `InvalidChallengeException`, `SaveDataException`, `ToolLockedException`) handle errors safely, alongside `List`, `Map`, `TreeMap`, `Set`, and shuffled decks.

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

## Instructor

**Fatima Marie Agdon**

## Acknowledgment

> "Thank you for guiding and teaching us the necessary concepts in order to produce a meaningful, yet creative piece of game through the application of OOP principles!"
