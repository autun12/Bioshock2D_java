# Improvements

Ideas for later. Keep the port close to the original game.

## Touch controls

The game has phone touch controls (on-screen D-pad, buttons, "Tap to collect").
On desktop these should be replaced with desktop-only actions. Do not keep a
touch control on screen just to make it clickable with a mouse.

- Remove the on-screen touch buttons and D-pad from the desktop build.
- Give each touch action a clear desktop key or mouse action instead.
- Replace "Tap to collect" with a desktop action, for example a key or a click
  on the item.
- Mouse clicks should act as desktop clicks, not as fake phone touches, unless
  the action has no desktop form yet.
- Do not show touch hints or touch-only labels in the desktop UI.
- Keep the game logic the same; only the input layer changes.

## Desktop window

- Add a fullscreen toggle key (for example F11).
- Keep the 640x360 aspect ratio when the window is resized, with black bars
  where needed.
- Remember the last window size and position.
- Show a short key hint on the title or pause screen (optional).

## Controls

- Allow key remapping in a small settings file.
- Keep the current defaults: arrows move, Enter or Space fires, Esc is the right
  soft key, F1 is the left soft key.
- Make sure every touch action has a clear desktop action.

## Sound

- Add a volume control that saves its value.
- Keep the sound cache in `WavPlayer` so repeated sounds do not lag.

## Save data

- Add a "delete all saves" option.
- Show the save slot level and time in the load menu.
- Keep saves in `~/.bioshock2d/rms`.

## Code

- Rename the remaining obfuscated fields and method names.
- Add a short comment where a desktop behavior differs from the phone game.
- Keep the original game logic and drawing code in one place: the MIDP shim.
