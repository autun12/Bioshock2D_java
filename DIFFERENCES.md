# Differences between `offline/decompiled` and `Bioshock2D_java/src/main/java/bioshock/game`

Comparison made by masking identifier names in both trees, then checking the remaining changes. Only differences outside names are listed.

## Removed ad/portal/network code

- 14 classes exist only in `offline/decompiled`:
  - `GameSession`
  - `ServerConnection`
  - `ScoreReportTask`
  - `RepaintTask`
  - `ExitTask`
  - `LevelChangeTask`
  - `LevelChangeTaskB`
  - `LevelChangeTaskC`
  - `LevelChangeTaskD`
  - `UpdateStatusTask`
  - `UpdateStatusTaskB`
  - `UpdateStatusTaskC`
  - `IncreaseProgressTask`
  - `DecreaseProgressTask`
- `BioShockMIDlet`: removed the `GameSession.initialize` startup check, its try/catch and log prints, the `ExitTask` exit timer, and the `Timer` import.
- `StartGameTask`: removed the `GameSession.sendExitReport()` call before starting the game.
- `GameCanvas`: removed all `Timer` starts for the level, progress and status tasks, and removed the `GameSession` banner image/text loading block.

## Port-only changes

- `GameCanvas` sound list: `.amr` names replaced with `.wav` names, and `"audio/amr"` replaced with `"audio/wav"`.
- `GameCanvas.keyPressed`: added `int keyCode = p0` before the arrow-key remap, and passes `keyCode` to `super.keyPressed`.
- `GameCanvas` new-game start: added guards that set spawn index `eD` to 0 if it is out of range, and set `jz` to `new int[0]` if it is null.
- `AppCanvas.writeRecordStore`: added `e.printStackTrace()` in the catch for `closeRecordStore`.
- `ResourceLoader.createImage`: now catches exceptions and returns `null`.

## Only names or comments differ

- `BitmapFont`, `HackPuzzle`, `IntObjectHashMap`, `Room`, `TiledBackground` have the same logic.
- 19 files are identical: `ActorSizeTable`, `ActorSlot`, `ActorStats`, `BodySlot`, `DirectionsAndOffsets`, `DirectionSlot`, `EntitySlot`, `HashBucket`, `LineSlot`, `NokiaTriangleRenderer`, `PointSlot`, `Renderable`, `ShapeOffsets`, `SineTable`, `SpriteFrame`, `SpriteSizeTable`, `TileLinkTable`, `TriangleRenderer`, `WeaponSlot`.

## Notes

- The `offline/decompiled` copy has readable names for more fields and methods, and `$SF: renamed from:` comments.
