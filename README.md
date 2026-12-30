# BioShock 2D (desktop port)

A desktop port of the J2ME game BioShock 2D. The game code runs on a small MIDP
on AWT shim, so the game logic stays close to the original. The game draws on a
640x360 image and the window scales that image when you resize it.

## Branches

- `main`: the PC port only. This branch is subject to change files and code for readability and improved architecture.
- `original_decomp`: the original decompilation.

## Build and run

You need Java 17 or newer.

```
./gradlew build
./gradlew run
```

`./gradlew build` puts the jar in `build/libs/Bioshock2D-0.1.0.jar`.
`./gradlew run` starts the game window. You can also start it from the files
that `./gradlew installDist` makes in `build/install/`.

## Controls

| Desktop key | Game action |
|---|---|
| Arrow keys | Move |
| Enter or Space | Fire / confirm |
| Esc | Right soft key: pause, back, skip |
| F1 | Left soft key: map, select |
| Backspace or Delete | Key 8 |
| 0-9 | Number keys |
| `*` | Star key |
| Mouse click | Touch on the screen, for the on-screen pad and buttons |

## Where things are

- `src/main/java/Main.java`: starts the window.
- `src/main/java/GameWindow.java`: the window, key map and mouse input.
- `src/main/java/bioshock/game/`: game classes and helper classes.
- `src/main/java/javax/microedition/`: MIDP shim for display, input, sound and save data.
- `src/main/java/com/nokia/mid/ui/`: Nokia UI shim.
- `src/main/resources/`: game images, RP archives, sounds, MIDI files and text.

## Save data

Saves and settings go to `~/.bioshock2d/rms`. Each save is one file. Delete the
files there to reset saves and settings.

## Sound

- MIDI music plays with `javax.sound.midi`.
- WAV sounds play with `javax.sound.sampled`.
- `.amr` sounds are kept as `.wav` copies in `src/main/resources`.

## Removed features

The original game had a mobile ad and portal layer. It is removed:

- No ads, banners or portal screens.
- No network calls, sockets or HTTP reports.
- No SMS.
- No remote images or remote audio (MP3).
- "Get more games" links do nothing.
- High score upload is removed.
- The ad SDK classes, `ServerConnection`, `GameSession` and the report timers
  are deleted.

## Status

The game runs from title screen to play. Movement, shooting, pause, save and
load, sound and window scaling work. Some methods and fields still have
obfuscated names. See `TODO.md` for the small list of remaining tasks.
