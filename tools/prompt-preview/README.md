# Mystery prompt and dice regression preview

Use `--args="--test-setup"` for the phone drag-and-drop regression: 1, 2, 3 and 8
cards in combat and ordinary tests, minimum card size, access to the last card
through horizontal scrolling, and panel/HUD overlap checks. Screenshots are
written to `build/prompt-preview/test-setup-*`.

Run from the repository root with the JDK configured as described in `BUILDING.md`:

```powershell
.\gradlew.bat -I tools/prompt-preview/preview.gradle :desktop:previewPrompts
```

Uses an offscreen desktop window and silent audio stubs without loading a saved game.
For the shared parchment question/info panels and their layout regression checks:

```powershell
.\gradlew.bat -I tools/prompt-preview/preview.gradle :desktop:previewPrompts --args="--notices"
```

Renders short, wrapped, portrait, token and status notices over the map as `notice-*.png`.
Checks real question dismissal and bottom-space restoration, plus mystery-card spacing
and Focus/Clue rerolls at normal and fast-forward speed.

To run only the ordinary/epic combat display, phase highlighting, and cleanup checks:

```powershell
.\gradlew.bat -I tools/prompt-preview/preview.gradle :desktop:previewPrompts --args="--combat-display"
```

For epic monster map highlighting and delayed investigator defeat checks:

```powershell
.\gradlew.bat -I tools/prompt-preview/preview.gradle :desktop:previewPrompts --args="--map-reports"
```

This renders ordinary and epic monsters over the map, checks the epic outline
through reckoning removal, movement, fading and removal, and checks that health
and sanity defeat clear an existing hourglass and reject later delayed updates.
Screenshots use the `map-reports-*` prefix in `build/prompt-preview`.
Both focused previews also verify the red outline's pulse range and capture its
bright and dim frames as `map-epic-pulse-*` and `combat-epic-pulse-*`.

Checks mystery spacing with a standalone button and a label, recentering after prompt
removal, partial reroll completion, visible dice during Focus/Clue prompts, and failed-roll cleanup
at normal and fast-forward speed. Screenshots are written to `build/prompt-preview`.
Also renders the top combat horror/damage icons with ordinary and large token counts.
Includes `combat-panel-*` previews of the monster status plate (name, horror, damage and
health above the roaming monster) for both active phases, long names, eight tokens per
row, and updated/zero stats.

Renders the pre-test asset selection with 1–3 cards, in combat and outside combat, and
fails if the cards panel, test summary or Test button overlap each other or the fixed HUD
controls (side menu, clock, menu/fast-forward buttons, investigator HUD). It also checks
that the monster portrait wanders (creature layer, drawn under the cards panel and dice, inside `getWanderArea()`), and renders
the combat overview and a test result table. The monster health preview checks that each portrait shot hits the monster and removes a heart while one remains.
`monster-horror-intercept` captures a bullet hitting a horror fireball halfway to the investigator.
`monster-attack-*` shows unblocked sanity and health fireballs hitting the investigator. Plate tokens must stay in their slots throughout. A further
check drives `TestViewImpl.destroySanity/destroyHealth` with the stand wrapped three times
across the map and requires the fireballs to land on the on-screen copy, thrown one after\r
another, with exactly one sanity/health token lost per impact. `combat-interrupted` /
`combat-resumed` check that an interruption (Flesh Ward, another investigator stepping in)
hides the monster, puts torn tokens back, and that the next combat step brings it back.
`epic-monster-*` show an epic monster (bigger portrait, pulsing red rim, gold plate, bigger fireballs)
through the horror and damage steps, without a separate phase label; `combat-overview-epic` shows the
gold epic card on the overview. `map-monster-walk-*` show a map monster stepping while it
moves (body and shadow bounce and waddle together; its real position stays put).

Exercises the actual combat result and claw-destruction sequence with zero and one
success at normal and fast-forward speed. Checks that dice slide fully below the
screen and that zero-success cleanup removes the finished roll. A comparison case
recreates the old concurrent move-up/slide-down ordering and verifies that it
reproduces the lingering dice.
