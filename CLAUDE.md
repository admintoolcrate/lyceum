# Lyceum: working conventions

Lyceum is a quiet daily reflection journal for Android. These rules hold for every change.

## Principles (non-negotiable)
- **Free, no ads, no accounts, no analytics, no crash reporters, no trackers.** Do not add any SDK that phones home.
- **Fully offline.** The only network code is the *optional* Google Drive backup (`backup/drive`), which
  runs only when the user turns it on. `INTERNET` is used by nothing else.
- **No gamification.** No streaks, counts of days written, badges, scores, confetti or progress rings.
  Moods are words, never charted as a score.
- **No guilt copy.** Reminders and empty states are gentle and never mention missed days.
  Write "whenever you like", not "Don't break your streak!"
- Out of scope: social features, AI analysis, cloud accounts.

## Look
- Lyceum follows the ToolCrate family look shared with Stagira, Telos and Kairos:
  **read `docs/family-look.md`** (the same file in all four repos; change it in all four).
- Mono palette in `ui/theme/Color.kt` (`PaperLight`, `PaperDark`: black on white, true black at night;
  `accent` is ink). Use `LyceumTheme.paper` tokens (`page`, `card`, `ink`, `muted`, `hairline`, `accent`,
  `accentSoft`). Never hard-code colours in screens.
- EB Garamond (`Garamond`) for display moments only: the name, prompts, quotations and `ScreenTitle`;
  Inter (`Inter`) for everything else, including dates and headlines.
- Hairline dividers instead of shadows, no tonal elevation, generous margins (24 dp page padding),
  24 dp cards, pill buttons.
- Both light and dark must look right; check both when adding UI.

## Stack and layout
Kotlin, Jetpack Compose, Material 3, Room, Hilt, WorkManager, DataStore. Min SDK 26, target/compile 36, JVM 17.
Versions live only in `gradle/libs.versions.toml`.

```
cc.toolcrate.lyceum
  data/db        Room database, entities, DAOs, FTS
  data/repo      repositories (the only thing ViewModels talk to for data)
  data/settings  SettingsStore (DataStore Preferences)
  domain         pure Kotlin logic: no Android imports, always unit-tested
  quotes         loads the passages (app/src/main/resources/quotes.json) and their themes
  reminder       evening reminder (WorkManager)
  security       app lock: PIN hashing, backoff, biometric
  backup         JSON export/import, encryption envelope, Drive
  stagira        intent contract with the Stagira app (docs/stagira-intent.md)
  ui/theme       palette, type, shapes
  ui/<screen>    Screen.kt + ViewModel.kt per screen
  di             Hilt modules
```
- MVVM: a screen collects a `StateFlow<UiState>` from its `@HiltViewModel`; events go up as lambdas.
- Logic that can be pure goes in `domain/` and gets a JVM unit test.
- Inject a `java.time.Clock` instead of calling `LocalDate.now()` in logic, so it can be tested.

## Data
- Room schemas are exported to `app/schemas/`; commit them. Every schema change bumps the version and
  adds a real `Migration` with a test. **Never** use `fallbackToDestructiveMigration`; these are people's journals.
- One entry per calendar day (`entries.date` is a unique epoch day).
- Import and restore merge day by day: the page with the newer `updatedAt` wins. Nothing local is deleted.
- The JSON export format (`backup/JournalCodec`) is versioned; keep reading every older version.

## Build, test, commit
- Build: `./gradlew assembleDebug`. Tests: `./gradlew testDebugUnitTest`.
- `./gradlew assembleDebug` **must pass before every commit**; run the unit tests too.
- Data-layer tests use Robolectric with an in-memory Room database (`app/src/test`).
- `ui/RenderTest` draws real screens in light and dark to `app/build/screens/`; look at them after UI changes.
- Quotations live in `app/src/main/resources/quotes.json` and follow the family rules in
  `docs/family-look.md` (only the works listed there). Each is the translator's words as a whole
  sentence: no leading connective or "…", a capital first, a full stop last, "…" only for a cut in the
  middle; shown in inverted commas with one attribution line ("Socrates, in Plato's Apology 38a,
  tr. H. N. Fowler"). `tools/verify_quotes.py` (CI runs it) checks each at its cited place (Bekker page
  or Stephanus section) and speaker, allows only those edits, and refuses translations published after
  1930. Never add a passage it can't verify. Find candidates with `--find WORK "words"`.
- Play Store screenshots: `./gradlew testDebugUnitTest -Pstore=true` draws them to `app/build/store/`.
  The Play icon and feature graphic come from `tools/family_graphics.py` (see docs/family-look.md).
- Release: see `docs/play-store/RELEASE.md`. CI versionCode is 1000 + run number.
- Builds fetch from Google's Maven Central mirror first (see `settings.gradle.kts`); Robolectric uses it too.
- Commit after each milestone with a plain, descriptive message. Never put model names or identifiers in
  commits, code or docs.
- `local.properties` (SDK path) and release signing files are never committed. `app/debug.keystore` is a
  deliberate, debug-only exception so the Drive OAuth client sees a stable SHA-1 (docs/drive-setup.md).
