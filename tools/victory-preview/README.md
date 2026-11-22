# Victory artwork preview

From the repository root, run:

```powershell
.\gradlew.bat -I tools/victory-preview/preview.gradle :desktop:previewVictory --offline
```

The offscreen desktop renderer opens the production victory paper for all five Ancient Ones in English and Slovak, checks that each paper owns one background and removes it on dismissal, and saves screenshots in `build/victory-preview/`. Yig uses its existing localized Serpent's Nest epilogue. Other Ancient Ones use short congratulations text to expose more of their backgrounds. No saves are read or modified, and no Hall of Fame records are submitted.

The shipped backgrounds are in `assets/ancient_one/victory/`; their built-in ImageGen prompts and original output paths are recorded in `source_assets/victory-backgrounds.json`.
