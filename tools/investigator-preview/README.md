# Investigator preview

Render investigator portrait cutouts with production lock badges and labels, plus the expanded full-game offer. Check all 28 selection portraits, shared cached cutouts in Flesh Ward, Instill Bravery and multiline effect questions, answer/dismiss behavior, bounds, and rebuilding the cutouts after an asset reset. Non-investigator prompt artwork must retain its original texture. This does not open a saved game or initiate a purchase.

From the repository root with the project's JDK configured:

```powershell
.\gradlew.bat -I tools/investigator-preview/preview.gradle :desktop:previewInvestigators --offline --console=plain
```

Screenshots are written to `build/investigator-preview/`.
