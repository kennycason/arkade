# Arkade — Kotlin/Native Console Games

Arkade is a small Kotlin Multiplatform/Native console app featuring a few simple games:
- Blackjack (text-based)
- Solitaire (Klondike, draw-1) — stock/waste/tableau/foundations with simple CLI moves
- Memory (emoji matching) with adjustable board size and persistent defaults

The app compiles to a native macOS binary (.kexe) and runs entirely in your terminal.

This project is an experiment with Cline + IntelliJ

## Features

- Native binary, no JVM required at runtime
- ANSI terminal redraw for a clean UI experience
- Memory game supports:
  - On-the-fly resize via a “new” command
  - Persistence of board size to ~/.arkade/memory.json for future sessions
  - Up to 26 rows (A–Z) and capacity limited by the emoji pool
- Solitaire (Klondike, draw-1):
  - 7 tableau columns
  - 4 foundations (by suit)
  - Stock and waste with draw and recycle
  - Single-card moves and basic legality rules

## Requirements

- macOS
  - Apple Silicon (ARM64) builds land under build/bin/macosArm64/…
  - Intel Macs will target macosX64 similarly (the Gradle script auto-detects the host)
- Gradle (wrapper provided) and JDK 17+ for building only (runtime is native)
- A terminal that supports ANSI escape codes for clear/redraw

## Build

Build everything (debug and release binaries will be produced):

- ./gradlew build

Or link only the release native binary:

- ./gradlew linkReleaseExecutableMacosArm64

The Gradle build will place outputs here (Apple Silicon):
- Debug: build/bin/macosArm64/debugExecutable/arkade.kexe
- Release: build/bin/macosArm64/releaseExecutable/arkade.kexe

Note: Do not use Gradle “run” tasks (e.g. runReleaseExecutableMacosArm64). They launch through a JVM runner which can consume heap unnecessarily. Run the .kexe binary directly.

## Run

Run the native binary directly (recommended):

- Release:
  ./build/bin/macosArm64/releaseExecutable/arkade.kexe

- Debug:
  ./build/bin/macosArm64/debugExecutable/arkade.kexe

## Usage

At startup you’ll see the main menu:

1) Blackjack
2) Solitaire
3) Memory
q) Quit

### Sample Memory session (trimmed)

```
=== Kotlin/Native Games ===

-- Main Menu --
1) Blackjack
2) Solitaire
3) Memory
q) Quit
Select option: 3

=== Memory ===
Current board size: 8x8 (type 'new' to change, 'q' to quit)
-- Memory 8x8 --
    1  2  3  4  5  6  7  8 
A  ■ ■ ■ ■ ■ ■ ■ ■ 
B  ■ ■ ■ ■ ■ ■ ■ ■ 
C  ■ ■ ■ ■ ■ ■ ■ ■ 
D  ■ ■ ■ ■ ■ ■ ■ ■ 
E  ■ ■ ■ ■ ■ ■ ■ ■ 
F  ■ ■ ■ ■ ■ ■ ■ ■ 
G  ■ ■ ■ ■ ■ ■ ■ ■ 
H  ■ ■ ■ ■ ■ ■ ■ ■ 

Pick first cell (e.g., A1), 'new' to resize, or 'q' to quit: new
Height (rows, 1-26): 4
Width (cols, 1-96): 4

-- Memory 4x4 --
    1  2  3  4 
A  ■ ■ ■ ■ 
B  ■ ■ ■ ■ 
C  ■ ■ ■ ■ 
D  ■ ■ ■ ■ 

Pick first cell (e.g., A1), 'new' to resize, or 'q' to quit: a1
...
```

## Solitaire (Klondike, draw-1)

- Layout:
  - Stock (face-down) and Waste (face-up)
  - 4 Foundations (one per suit) build A → K by suit
  - 7 Tableau columns build descending by alternating colors; empty columns accept Kings
- Draw rule:
  - Draw one card from stock to waste with d
  - When stock is empty, drawing recycles the waste back to the stock
- Win condition:
  - All 52 cards moved to the foundations

Commands:
- d            draw one from stock (recycles when stock empty)
- wf           move Waste top to Foundations
- wtN          move Waste top to Tableau column N (1..7), e.g., wt3
- tNf          move Tableau N top card to Foundations, e.g., t4f
- tN tM        move Tableau N top card to Tableau M, e.g., t2 t5
- new          new game (redeal)
- help         print help
- q            quit back to main menu

### Sample Solitaire state

```
Stock: 23  Waste: []  Foundations: ♣:A♣  ♦:[]  ♥:[]  ♠:A♠  

Tableau:
    1     2     3     4     5     6     7
J♣     ##     ##     ##     ##     ##     ##     
       K♦     ##     ##     ##     ##     ##     
              K♠     4♥     ##     ##     ##     
                     3♣     ##     ##     ##     
                            4♦     10♣    ##     
                                          ##     
                                          6♠     

Commands: d=draw, wf, wtN, tNf, tN tM, new, help, q

Enter command (help for commands, q to quit):
```

## Memory “new” Command and Persistent Config

The config directory (~/.arkade) is created on first save with mode 0700.

- In Memory mode, type new (or n) to change board size.
- You’ll be prompted for:
  - Height (rows, 1–26)
  - Width (cols, 1–N) where N is limited by the emoji pool capacity
- The total cells (rows × cols) must be even.
- Selection is saved to: ~/.arkade/memory.json, and will be used as defaults next time.

Current emoji pool size is 48 unique emojis, which supports up to 96 cells (e.g., 12×8, 4×24, etc.). Rows are capped at 26 (A–Z).

Config file example (~/.arkade/memory.json):
```json
{
  "rows": 4,
  "cols": 4
}
```

## Project Structure

- build.gradle.kts — Kotlin Multiplatform config, native target, and kotlinx.serialization setup
- gradle.properties — Gradle memory and concurrency settings
- src/commonMain/kotlin
  - Main.kt — Entry point, menus, Memory/Blackjack/Solitaire loops
  - Solitaire.kt — Solitaire model and CLI loop
  - MemoryGame.kt — Memory game logic, rendering and input parsing
  - BlackjackGame.kt — Blackjack logic and CLI helpers (Cli)
  - Card.kt, Deck.kt, Hand.kt — Card model and helpers
  - Config.kt — MemoryConfig model and expect ArkadeConfig API
- src/nativeMain/kotlin
  - ConfigNative.kt — actual ArkadeConfig using Kotlin/Native POSIX APIs to read/write ~/.arkade/memory.json

## Troubleshooting

- OutOfMemoryError from Gradle:
  - This can happen if you try to run the native executable via Gradle’s run tasks. Those use a JVM wrapper process which can hit heap limits.
  - Fix: run the native binary directly (./build/bin/.../arkade.kexe). If you must use a run task, increase Gradle heap and run without daemons, but it’s not recommended for native.
- Screen not clearing:
  - The UI uses ANSI escape codes (\u001B[H\u001B[2J). If your terminal doesn’t support ANSI, screen redraw may not behave as expected.

## Development Notes

- Kotlin/Native target is auto-detected (macosArm64 on Apple Silicon).
- The Gradle configuration enables kotlinx-serialization-json for config I/O.
- For iterative development:
  - Build: ./gradlew build
  - Run: ./build/bin/macosArm64/releaseExecutable/arkade.kexe
- Avoid Gradle run tasks for the native executable.

## License

Add your preferred license here.
