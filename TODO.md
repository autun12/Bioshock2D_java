# TODO: improvements

Checklist based on `IMPROVEMENTS.md`. Keep the port close to the original game.

## Touch controls

- [ ] Remove the on-screen touch buttons and D-pad from the desktop build.
- [ ] Give each touch action a clear desktop key or mouse action.
- [ ] Replace "Tap to collect" with a desktop action, for example a key or a click on the item.
- [ ] Make mouse clicks act as desktop clicks, not as fake phone touches, unless the action has no desktop form yet.
- [ ] Do not show touch hints or touch-only labels in the desktop UI.
- [ ] Keep the game logic the same. Change only the input layer.

## Desktop window

- [ ] Add a fullscreen toggle key (for example F11).
- [ ] Keep the 640x360 aspect ratio when the window is resized, with black bars where needed.
- [ ] Remember the last window size and position.
- [ ] Show a short key hint on the title or pause screen (optional).

## Controls

- [ ] Allow key remapping in a small settings file.
- [ ] Keep the current defaults: arrows move, Enter or Space fires, Esc is the right soft key, F1 is the left soft key.
- [ ] Make sure every touch action has a clear desktop action.

## Sound

- [ ] Add a volume control that saves its value.
- [x] Keep the sound cache in `WavPlayer` so repeated sounds do not lag. (Already done in `WavPlayer`.)

## Save data

- [ ] Add a "delete all saves" option.
- [ ] Show the save slot level and time in the load menu.
- [x] Keep saves in `~/.bioshock2d/rms`. (Already done in `RecordStore`.)

## Code

- [x] Rename the remaining obfuscated fields and method names. (Done. Local variables still use names like `v0`. `SpriteFrame.pg` and `SpriteFrame.pr` are unused fields.)
- [ ] Add a short comment where a desktop behavior differs from the phone game.
- [x] Keep the original game logic and drawing code in one place: the MIDP shim.
