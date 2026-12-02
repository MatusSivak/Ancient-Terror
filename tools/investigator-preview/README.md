# Investigator preview

Render investigator portrait cutouts with production lock badges and labels, plus the expanded full-game offer. Check every selection portrait, shared cached cutouts in Flesh Ward, Instill Bravery and multiline effect questions, answer/dismiss behavior, bounds, and rebuilding the cutouts after an asset reset. Non-investigator prompt artwork must retain its original texture. This does not open a saved game or initiate a purchase.

The Doctor/Aviator preview shows each replacement full portrait, selection tile, locked tile, and enabled/disabled rounded and circular action buttons. It checks that rounded action buttons and selection tiles render identical crop pixels, and exercises both investigators in question prompts. Face centers are maintained in `CardMaskedImageBuilder.portraitCenter`, shared by all these cutouts; full portraits need no separate crop coordinates.

From the repository root with the project's JDK configured:

```powershell
.\gradlew.bat -I tools/investigator-preview/preview.gradle :desktop:previewInvestigators --offline --console=plain
```

Screenshots are written to `build/investigator-preview/`.
