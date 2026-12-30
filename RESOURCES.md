# Resource numbers

This file lists the resources of the game and what each one is.
The number cells are empty. Fill in the resource number for each row.

## Number format

- An RP resource number points to one entry in one `.rp` archive:
  - archive number = number >> 10 (number divided by 1024, rounded down)
  - entry index = number & 0x3FF (the remainder)
- Example: archive RP5, entry 2 is `5 * 1024 + 2 = 5122`.
- Archives are in `src/main/resources/RP<n>.rp`.
- Two resources can come from the same archive. They then have the same
  archive number but a different entry index.
- Sound and music files are not in RP archives. The game picks them by an
  index in `GameCanvas.soundFiles` (0 to 42). Write that index in the number
  cell for sounds.

---

## 1. Levels

| Resource | Resource number | Notes |
|---|---|---|
| Level 1 map data | | Bitstream with tile set reference, tile map and object groups. Read by `AppCanvas.loadLevel`. |
| Level 2 map data | | |
| Level 3 map data | | |
| Level 4 map data | | |

## 2. Tile set images

| Resource | Resource number | Notes |
|---|---|---|
| Level 1 tile set image | | Image resource ID that is stored inside the level 1 map data. |
| Level 2 tile set image | | |
| Level 3 tile set image | | |
| Level 4 tile set image | | |

## 3. Text tables

Read by `AppCanvas.loadStringTable`. The game has one table for each language.

| Resource | Resource number | Notes |
|---|---|---|
| English text table | | Menus, item names, hints, dialogue. Default table. |
| French text table | | |
| Italian text table | | |
| German text table | | |
| Spanish text table | | |

## 4. Fonts (glyph sprite sets)

| Resource | Resource number | Notes |
|---|---|---|
| In-game font glyphs | | Glyph frames for HUD and dialogue text (field `E`). |
| Title and menu font glyphs | | Glyph frames for the title screen and menus (field `F`). |
| Number and score glyphs | | Digits and score/high-score text (field `G`). |
| Alternate glyph set H | | Used on special text screens (field `H`). |
| Alternate glyph set I | | Used on special text screens (field `I`). |
| Alternate glyph set J | | Used on special text screens (field `J`). |
| HUD digit glyphs | | Timer digits on the HUD (field `D`). |

## 5. Sounds and music

The number is the index in `GameCanvas.soundFiles`. The files are in
`src/main/resources/`.

| Sound | Sound number | What it is |
|---|---|---|
| `title.mid` | | Title screen music. |
| `projector_runnung.mid` | | Projector running music loop. |
| `plane_crash.wav` | | Plane crash. |
| `airplane_flying.wav` | | Airplane flying. |
| `Rapture_music.mid` | | Rapture music. |
| `04The_Docks.mid` | | The Docks music. |
| `bgbioshock1.mid` | | BioShock background music. |
| `tunnel.mid` | | Tunnel music. |
| `lorie.wav` | | Lorie sound clip. |
| `harvest_little_sis.wav` | | Harvest Little Sister. |
| `rescue_little_sis.wav` | | Rescue Little Sister. |
| `lil_sis_scared.wav` | | Little Sister scared. |
| `thanks.wav` | | Little Sister "thanks" clip. |
| `litle_sister_scream.wav` | | Little Sister scream. |
| `Big_Daddy_Footstep.wav` | | Big Daddy footstep. |
| `hack_swap_open_tiles.wav` | | Hack puzzle: swap or open tile. |
| `hack_sucessfull.mid` | | Hack puzzle success jingle. |
| `Grenade_launch.wav` | | Grenade launcher fire. |
| `gun.wav` | | Gun shot. |
| `Machine_Gun.wav` | | Machine gun fire. |
| `Electrozap.wav` | | Electro Bolt zap. |
| `Rpg_turret_fire.wav` | | Rocket turret fire. |
| `turret_fire.wav` | | Turret fire. |
| `Jackhurt.wav` | | Player hurt. |
| `hurtThuggish.wav` | | Thuggish Splicer hurt. |
| `hurtLeadNitro.wav` | | Leadhead Nitro hurt. |
| `Big_daddy_die.wav` | | Big Daddy death. |
| `Big_daddy_drill.wav` | | Big Daddy drill. |
| `turret_Die.wav` | | Turret destroyed. |
| `thuggishsplicerdeath.wav` | | Thuggish Splicer death. |
| `leadNitroDie.wav` | | Leadhead Nitro death. |
| `radio_pick_up.wav` | | Radio pickup. |
| `lever.wav` | | Lever. |
| `pick_up.wav` | | Item pickup. |
| `Goal_alert.wav` | | Goal alert. |
| `curious1.wav` | | Splicer curious sound 1. |
| `curious2.wav` | | Splicer curious sound 2. |
| `curious3.wav` | | Splicer curious sound 3. |
| `curious4.wav` | | Splicer curious sound 4. |
| `hammer.wav` | | Wrench or hammer hit. |
| `player_lowHealth.wav` | | Low health warning. |
| `swim.wav` | | Swimming. |
| `Beep.mid` | | Beep tone music. |

## 6. Screens, loading and intro images

| Resource | Resource number | Notes |
|---|---|---|
| Loading screen image | 14347, 14341 | Drawn at (320, 45) while the level loads. |
| Loading complete image | | Shown when the load finishes. |
| Intro image 1 | | Intro sequence, drawn at (320, 180). |
| Intro image 2 | | Intro sequence, drawn at (320, 205). |
| Intro image 3 | | Intro sequence frame. |
| Intro image 4 | | Intro sequence frame. |
| Intro image 5 | | Intro sequence frame 1. |
| Intro image 6 | | Intro sequence frame 2. |
| Intro image 7 | | Intro sequence frame 3. |
| Intro image 8 | | Intro sequence frame 4. |
| Level start banner image | | Shown in state 49 when a level starts. |
| Room transition image 1 | | Shown in the room entry sequence. |
| Room transition image 2 | | Shown in the room entry sequence. |
| Text screen image 1 | | Shown in state 102. |
| Text screen image 2 | | Shown in state 105. |

## 7. Sprite sets

Sprite sets have a frames resource and a data resource. Write both numbers
where the game loads both.

### Intro, cutscene and screen sprite sets

| Sprite set | Frames number | Data number | Notes |
|---|---|---|---|
| Intro/cutscene sprites 1 | | | Field `bf`. Loaded in the intro and room states. |
| Intro/cutscene sprites 2 | | | Field `bh`. |
| Intro/cutscene sprites 3 | | | Field `bi`. |
| Intro/cutscene sprites 4 | | | Field `bj`. |
| Intro/cutscene sprites 5 | | | Field `bg`. |
| Intro animation sprites | | | `spriteGroups[17]`. Loaded at startup. |
| Intro animation sprites 2 | | | Field `bL`. |
| Map screen sprites | | | Field `ag`. Map screen. |
| Room transition sprites | | | Field `ad`. |
| Text screen sprites | | | Field `ah`. |
| Hack screen sprites | | | Field `aW`. Loaded in state 67 when the hack opens. |
| Script sequence sprites | | | Field `bM`. Loaded in state 110. |

### HUD sprite sets

| Sprite set | Frames number | Data number | Notes |
|---|---|---|---|
| HUD weapon/ammo sprites | | | `spriteGroups[2]`. Drawn on the HUD. |
| HUD overlay and objective arrows | | | `spriteGroups[14]`. HUD frame and off-screen arrows. |
| HUD frame 1 | | | Field `aY`. |
| HUD frame 2 | | | Field `aZ`. |
| HUD icons 1 | | | Field `aX`. |
| HUD icons 2 | | | Field `bJ`. |
| HUD icons 3 | | | Field `dC`. |
| HUD sprites 1 | | | `spriteGroups[15]`. |
| HUD sprites 2 | | | `spriteGroups[22]`. |
| Objective marker sprites | | | `spriteGroups[21]`. |

### Hack puzzle

| Resource | Resource number | Notes |
|---|---|---|
| Hack puzzle tile frames | | Tile, pipe and cursor sprites for the 6x6 puzzle (`HackPuzzle.spriteFrames`). |
| Hack puzzle sprite group | | `spriteGroups[1]`, used by `HackPuzzle.paint`. |
| Hack puzzle data | | Data for the hack puzzle frames. |

### Level object sprite sets

Loaded by `GameCanvas.G()` and `GameCanvas.H()`.

| Sprite set | Frames number | Data number | Notes |
|---|---|---|---|
| Player (Jack) | | | `spriteGroups[0]`. All levels. |
| Level event sprites, level 1 | | | `spriteGroups[3]`. |
| Level event sprites, level 2 | | | `spriteGroups[3]`. |
| Level event sprites, level 3 | | | `spriteGroups[3]`. |
| Level event sprites, level 4 | | | `spriteGroups[3]`. |
| Sprite group 4 | | | All levels. |
| Sprite group 5 | | | All levels. |
| Sprite group 6 | | | Level 2 and higher. |
| Sprite group 7 | | | Levels 1 and 2. |
| Sprite group 8 | | | Level 3. |
| Sprite group 9 | | | Levels 1 to 3. |
| Sprite group 10 | | | Level 2 and higher. |
| Sprite group 11 | | | Level 2 and higher. |
| Sprite group 12 | | | Level 2 and higher. |
| Sprite group 13 | | | All levels. |
| Sprite group 18 | | | All levels. |
| Sprite group 19 | | | All levels. |
| Sprite group 20 | | | All levels. |
| Extra level sprites `dD`, level 1 | | | Level 1 only. |
| Extra level sprites `dD`, level 2 | | | Level 2 only. |
| Extra level sprites `dD`, level 3 | | | Level 3 only. |
| Extra level sprites `dD`, level 4 | | | Level 4 only. |
| Extra level sprites `dE`, level 1 | | | Level 1 only. |
| Extra level sprites `dE`, level 2 | | | Level 2 only. |
| Extra level sprites `dE`, level 3 | | | Level 3 only. |
| Extra level sprites `dE`, level 4 | | | Level 4 only. |
| Extra level sprites `dF` | | | Level 2 and higher. |
| Extra level sprites `dG` | | | All levels. |
| Extra level sprites `dH` | | | All levels. |
| Extra level sprites `dI` | | | All levels. |
| Extra level sprites `dJ` | | | All levels. |
| Extra level sprites `bK` | | | Level 1. |
| Special level sprites `ae` | | | Extra resource with data. |

## 8. Standalone files

These load by file name, not by resource number.

| Resource | File in `src/main/resources` | Notes |
|---|---|---|
| Game logo | `logo.png` | Image loaded by path. |
| Info image | `i.png` | Image loaded by path. |
| Strings file | `Strings.txt` | Text loaded by path. |
