# FINDINGS.md: what we learned while porting and fixing BioShock 2D

Notes from fixing the desktop port (`Bioshock2D`). It lists the game
variables, states and keys that changed behavior, and which fixes are in place.
Line numbers are for `Bioshock2D/src/main/java/bioshock/game/GameCanvas.java`
unless named otherwise. Obfuscated names were renamed to readable ones (see the
table at the end). Method names like `r()`, `h()`, `y()`, `x()`, `i()`, `aw()`
were not renamed.

## Renamed variables (old obfuscated name → new name)

| Old | New | Meaning |
|---|---|---|
| `jB` | `introStep` | Step counter in intro state 91 |
| `fu` | `radioInputLock` | Input is locked while radio text runs |
| `aw` | `textOpen` | Text box (radio/tutorial) is open. Note: `aw()` is a method, not this field |
| `fS` | `scriptCode` | Script/dialogue code (paired with `fR`) |
| `gn` | `controlsOn` | Player control is allowed |
| `eV` | `inExitZone` | Player stands in an exit zone |
| `eW` | `exitTimer` | Exit zone timer (starts at 30) |
| `eX` | `exitDelay` | Exit zone delay (starts at 10) |
| `eZ` | `aiming` | Aim/hold action mode (uses `viewMode` 13) |
| `fQ` | `zoneIndex` | Current exit zone index or special timer |
| `dd` | `directionKey` | Current direction key |
| `dM` | `facing` | Facing direction (0 left, 1 right, 2 down, 3 up) |
| `cD` | `stepCount` | Step counter while walking |
| `dh` | `moveDir` | Direction requested in this tick |
| `dX` | `attackHeld` | Attack/aim state that blocks walking |
| `cL` | `touchPadHeld` | On-screen touch D-pad is held |
| `ic` | `exitZoneCount` | Number of exit zones (checked with `exitZones`) |
| `fH` | `exitZones` | Exit zone rectangles |
| `cM` | `touchPadFrames` | Frames since touch D-pad was pressed |
| `hr` | `playerScreenX` | Player screen X minus offset, touch D-pad anchor |
| `hs` | `playerScreenY` | Player screen Y minus offset, touch D-pad anchor |
| `hU` | `maxWalkTile` | Highest tile value that can be walked (36) |
| `hV` | `blockedTile` | Blocked tile value (20) |

`Room.java` was updated for the shared fields: `textOpen`, `scriptCode`,
`facing`, `exitZones`, `maxWalkTile`, `blockedTile`.

## Game flow and states (`GameCanvas.state`)

- States seen on the way into the room: `49` (intro art) → `91` (intro
  sequence, uses `introStep`) → `87` (skippable cutscene) → `50` (play).
- State `0`: title/menu screen. Wait about 3 seconds, then press fire (`-5`)
  to pick NEW GAME.
- State `91`: step with `-5` (fire). `introStep` counts steps 2..4; at
  `introStep == 5` press `-7` (right soft key) to skip. Left soft key is `-6`.
- State `87`: press `-7` to skip.
- State `50`: the normal room. The first seconds show radio messages; the
  player cannot walk while `textOpen` is true and until the tutorial lock
  `radioInputLock` clears.
- `radioInputLock`: input lock during radio text. The game clears it itself
  when the message is done.
- `textOpen`: text box is open (radio/tutorial).
- `scriptCode`, `controlsOn`: after the first tutorial radio both are set and
  the game prints `111111`. `controlsOn == true` is the "can control the
  character" flag.
- `inExitZone`, `exitTimer`, `exitDelay`, `aiming`, `zoneIndex`: map/exit and
  special zone flags. When the player stands in one of the `exitZones`, the
  game sets `inExitZone = true`, `exitTimer = 30`, `exitDelay = 10`.
- `i()`: transition flash; `y()` and `x()`: enter/leave room helpers.

## Keys: phone soft keys and the port map

The game checks phone "soft keys" by MIDP action codes:

- `isActionDown((byte)27)` = left soft key = MIDP key `-6`.
- `isActionDown((byte)29)` = right soft key = MIDP key `-7`.

`Main.java` key map (MIDP codes):

- Arrows: `-1` Up, `-2` Down, `-3` Left, `-4` Right.
- Enter/Space: `-5` (fire; also selects in menus).
- Esc: `-7` (right soft key: skip, back, cancel).
- F1: `-6` (left soft key: select, confirm).
- Backspace/Delete: `-8`.
- Digits `48..57`, `*` = `42`.

`GameCanvas.keyPressed` (~line 2262) turns `-1` into `1`, `-2` into `6`,
`-3` into `2`, `-4` into `5`, then stores it in `directionKey`.

`AppCanvas.qj`: key state table used by `isActionDown` (`27 → -6`,
`29 → -7`).

## Movement, and why the character did not move

- `directionKey`: current direction key. The game sets it in `keyPressed`.
- `r()` (line 4924): converts `directionKey` or keypad actions `4..7` into a
  view direction. Confirmed: `3` = up (`directionKey == 1`). It returns `-1`
  when no key is held. `attackHeld`, `eJ`, `eI`, `eY` can disable axes.
- `facing`: facing direction. `DIRECTION_DATA` holds the step per direction:
  `facing 0` left `-4`, `facing 1` right `+4`, `facing 2` down `+4`,
  `facing 3` up `-4` (pixels per step, shifted `<< 8`).
- `BODY_BOXES`: ground check offsets. For up (`facing 3`): `(-5,-15)` and
  `(15,-15)`.
- `h(x, y)`: tile at world pixel. `maxWalkTile = 36`, `blockedTile = 20`;
  tiles `17` are the red walkable corridor, `58` wall/void, `82/83` rails.
  Tiles `<= maxWalkTile` are walkable.
- `viewMode`: movement mode. `0/13` = idle/turn, `1/14` = walking. The big
  `switch (this.viewMode)` starts at line 2615. Walking is `case 1: case 14:`
  at line 3356.
- Walking takes three ticks: one tick turns (`f(moveDir)` sets `facing`), one
  tick sets `viewMode = 1`, and the next tick in `case 1/14` moves by
  `DIRECTION_DATA`.
- `stepCount`: step counter while walking. The position changes only when
  `stepCount++ > 0 && !attackHeld`, so the first walking tick sets
  `stepCount = 1` and does not move.
- `moveDir`: direction for this tick, from `r()`.
- `attackHeld`, `p()`: aim/attack and "busy" checks that block walking.
- **The bug**: in the state-50 draw (`b(Graphics)`, around line 13187) the game
  runs `if (!this.touchPadHeld) this.directionKey = -100;`. `touchPadHeld` is
  true only while the on-screen touch D-pad is held. So after every drawn frame
  the arrow key is erased, and the game expects a phone to send a new
  `keyPressed` from its event thread right after the frame. In the desktop port
  the tick runs immediately after the draw, so `r()` almost always saw
  `directionKey == -100`, returned `-1`, and the game set `viewMode` back to
  `0`.
- **Fix** (`Main.java`): `HELD_ARROWS` keeps the arrow keys that are down. After
  every drawn frame (`setRepaintHandler`), the port calls `game.keyPressed(key)`
  again for each held arrow. The next tick then sees the key and walking works.
  The old Swing `Timer` repeat did not work because it rarely landed in the tiny
  gap between draw and tick.
- Probe result after the fix: holding Up moved the player from `(2719,503)` to
  `(2719,303)`, Right to `(2785,303)`, then Down and Left moved as expected.
- The on-screen touch D-pad path is in `pointerPressed` state `50`: if the touch
  is within radius `340` (squared) of `(playerScreenX-10, playerScreenY-26)`,
  it sets `touchPadHeld = true` and calls `keyPressed(-1/-3/-2/-4)`.
  `touchPadFrames` counts frames while held.

## "Tap to collect" and mouse taps

- The game's "Tap to collect" hint is collected by a screen tap. In
  `pointerPressed` state `50`, a tap inside the hint text box
  `(iL-20 .. iL+iN+25, iM-30 .. iM+iO+35)` (only when `gU != -1`, `eQ != -1` or
  `hj` is true) calls `keyPressed(Canvas.KEY_NUM0)` (code `48`) and clears `hj`.
- `ak[]` maps game actions to action slots from `AppCanvas.qj` (slot 16 is key
  `48` = phone key 0). Action index `14` (`this.d(14)`) is the "tap/use"
  action, handled at the top of `g()` in `viewMode` 0/13. Action index `15` is
  the other soft action.
- The desktop port had no mouse input, so taps never reached the game. Fix in
  `Main.java`: `mousePressed`, `mouseReleased` and `mouseDragged` on the panel
  call `game.pointerPressed/pointerReleased/pointerDragged` with the point
  scaled to 640x360 game pixels. Clicking the hint text now collects items;
  the same path works for the on-screen D-pad, buttons and menus.
- Touch D-pad anchors: `playerScreenX`, `playerScreenY`; `touchPadHeld` and
  `touchPadFrames` track the held D-pad.
- Strings: item names and hints come from `AppCanvas.bf(int)` (loaded from
  `RpFiles/RP32.rp`). Examples: `378` = "Wrench", `409`/`413` =
  "Tap to collect", `442` = "Do you want to collect item?". Hint ids in `bl`
  start around `92` (92..113), e.g. `101` = move hint, `95` = First Aid Kit.

## Rendering findings

- `AWTGraphics.clipBounds()` returned `0x0` when `g2d.getClipBounds()` was null.
  `TiledBackground` saved that empty clip and restored it, so the middle of the
  room stayed black. Fix: when there is no clip, return
  `g2d.getDeviceConfiguration().getBounds()`.
- `AWTGraphics.drawRegion`, `getColor`, `awtGraphics()` were added.
- Missing or incomplete `AWTGraphics` methods print
  `AWTGraphics stub: Graphics.<name>` once, because the game swallows draw
  exceptions with empty `catch` blocks.
- Flicker: `Main.java` has `FRAME_LOCK` around `game.paint` and the Swing
  `drawImage` copy.
- `DirectUtils`/`DirectGraphicsImpl` (triangles/polygons) were needed to pass
  intro step `introStep = 5`.

## Window and frame loop

- `Main.java` opens a 640x360 window with a `BufferedImage` and a panel.
- `AppCanvas` run loop (~line 1663): tick → repaint → yield/sleep (`ba(20)`).
- In this port `Canvas.repaint()` calls the paint handler right away, so the
  loop skips the 20 ms `ba(20)` sleep. Frames run at about 48 per second.
- `Display.setCurrent` shows the game canvas; `Canvas.setRepaintHandler`
  connects the game's `repaint()` to the port's drawing.
- Probes to reach state 50 quickly: skip splash with `-6`, wait for state `0`,
  sleep 3 s, press `-5` (NEW GAME), then handle states `91`/`87` as above, then
  wait for `radioInputLock && !textOpen` cleared (about 8–12 s).

## "Buy Full Version" prompt after level 1 (fixed)

- The port came from the free trial build of the J2ME game, so the purchase
  prompt was still in the code.
- Flow after finishing a level: the exit sets `level` to the next level and
  `state = 117` ("Level Over" screen, strings `610`, `611`, `612`).
- Pressing OK in state `117` set `state = Byte.MAX_VALUE` (127). State 127
  draws string 664: "Would you like to Buy Full Version?" with buttons `37`
  (Yes) and `38` (No). Yes calls `platformRequest(ct)`, where `ct` is the
  manifest key `FullGame_URL` (an Ovi Store link). No goes back to state `0`
  (title). So there was no way to the next level.
- Level 2-4 data is in the same build (maps, strings, `level == 2..4` code,
  RP archives), so the next level can load.
- Fix: state `117` input handler in `GameCanvas.java` (`bl()`, around line
  30058) now sets `this.state = 49` instead of `Byte.MAX_VALUE`. State 49 is
  the normal start of a level: it loads the level and goes to state `50`.
- State 127 and the title menu item "Get Full Version" (strings `669`/`678`)
  are still in the code, but the end of a level no longer goes to them.
- Not run in the game yet: checked only that it compiles.

## Still open or stubbed (seen but not fixed)

- `Audio.Manager.createPlayer` stub prints `PLAY` exceptions.
- `ServerConnection.nH` throws a NullPointerException at startup.
- `RecordStore` is stubbed.
- `exitTimer`, `exitDelay`, `zoneIndex`, `exitZoneCount = 7` (exit zone count)
  are known, but exit logic (`exitZones`, `y()`, `x()`) was only lightly
  checked.
