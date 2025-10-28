# Arkade — Kotlin/Native Console Games

Arkade is a small Kotlin Multiplatform/Native console app featuring a few simple games:
- Blackjack (text-based)
- Memory (emoji matching) with adjustable board size and persistent defaults

The app compiles to a native macOS binary (.kexe) and runs entirely in your terminal.

## Features

- Native binary, no JVM required at runtime
- ANSI terminal redraw for a clean UI experience
- Memory game supports:
  - On-the-fly resize via a “new” command
  - Persistence of board size to ~/.arkade/memory.json for future sessions
  - Up to 26 rows (A–Z) and capacity limited by the emoji pool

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
2) Poker
3) Memory
q) Quit

Sample Memory session (trimmed):

```
=== Kotlin/Native Games ===

-- Main Menu --
1) Blackjack
2) Poker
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

Sample Blackjack (trimmed):

```
=== Blackjack ===

-- New Round --
Dealer: 9♦ [hidden]
Player: J♦ 10♠ (total=20)
Hit or Stand? [h/s]: s

Dealer reveals and plays...
Dealer: 9♦ 9♥ (total=18)
Player: J♦ 10♠ (total=20)

You win.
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
