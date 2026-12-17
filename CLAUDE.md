# Lyceum: working conventions

## Status
- **`STATUS.md` is the handover note between sessions.** Read it before starting work. Update it in the
  same commit as every milestone: where the work is (branches and heads), what's done, what's next, and
  anything a new session must know. Keep it short and true; drop what no longer applies.

Lyceum is a quiet daily reflection journal for Android. These rules hold for every change.

## Documentation
- `documentation/` describes the app and the website as they are: features, architecture, data,
  quotations, website, build and release (index: `documentation/README.md`). It is not published.
- **Update it in the same commit as the change it describes**, and the page's "Last checked" date.
  The index says which page covers what.

## Design language (ToolCrate family)
- One design language covers this app **and its website**: `docs/family-look.md`, the same file in
  Stagira, Lyceum, Telos, Kairos and Galene. Read it before any UI, widget, store graphic or website
  change.
- **Shared files have one source: `admintoolcrate/toolcrate-family`.** `docs/family-look.md`,
  `docs/assets/site.css`, `site.js`, `docs/_layouts/default.html`, the fonts and family marks under
  `docs/assets/`, and `tools/family_graphics.py` are copied from its `files/`. Change them there and
  run its `tools/sync.py pr`, which opens a pull request in each app; never edit them here.
- In short ("precise and quiet"): black on white, or white on true black, with neutral greys; colour
  only from the accent theme the person picks (Mono, Slate, Sage, Dusk, Tide; Mono, the ink itself,
  until they do). Text stays ink. Geist for everything, Geist Mono for figures and short metadata.
  Small corners (4, 10, 14, 20 dp), a 2 dp accent line beside a passage, no rules under titles or
  above section names. No cloth or cover colour anywhere. No spaced capitals, gradients, glows, red
  or exclamation marks.
- Settings and widgets are the same in every app: Theme `Light · Dark` (follows the phone until
  chosen), Accent, Cover on opening, a widget transparency slider (0–100 %), no motion switch, the
  shared section order (Appearance, the app's own, Reminders, Privacy, Your data, About).
- Website: `docs/assets/site.css`, `site.js` and `_layouts/default.html` are shared (from toolcrate-family);
  the sites are black and white (`cloth` and `foil` in `docs/_config.yml` no longer colour them).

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
- Lyceum follows the ToolCrate family look shared with Stagira, Telos, Kairos and Galene:
  **read `docs/family-look.md`** (the same file in all five repos; change it in toolcrate-family).
- Palette in `ui/theme/Color.kt`: `paper(dark, accent)` gives the tokens (`page`, `card`, `raised`,
  `ink`, `muted`, `line`, `hairline`, `off`, `accent`, `accentSoft` (the tint), `onAccent`), and
  `Accent` holds the five themes. Use `LyceumTheme.paper`; never hard-code colours in screens. The
  accent is only for what you press or have chosen and the passage line.
- Type in `ui/theme/Type.kt`: `Geist`, `GeistMono`, `LyceumTypography`, and `ScreenTitle`,
  `BarTitle`, `PassageStyle` (prompts, quotations), `PageStyle` (a page, 17 / 27), `Meta` (mono,
  lower case), `HeaderName`, `ButtonLabel`.
- The first page (Today) starts with `AppHeader` (mark, name, date in mono, Settings); the cover on
  opening is true black (`ui/components/Cover.kt`).
- Hairline dividers instead of shadows, no tonal elevation, 20 dp page margins, `Shapes(4, 8, 10,
  14, 20)`: buttons and fields 10 dp, chips 4 dp. Buttons are not pills.
- Both light and dark must look right; check both when adding UI.

## Stack and layout
Kotlin, Jetpack Compose, Material 3, Room, Hilt, WorkManager, DataStore. Min SDK 26, target 36, compile 37.2 (Android 17), JVM 17;
Kotlin 2.4 with AGP 9's built-in Kotlin, Gradle 9.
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

## Website (lyceum.toolcrate.cc)
- `docs/` is the public website, served by GitHub Pages from `main` (`docs/CNAME`). It is Jekyll:
  `index.html` (home), `support.html`, `404.html`, the privacy policy and delete-your-data pages,
  all in `_layouts/default.html`; names, links and the family list live in `docs/_config.yml`.
- **Keep it true to the app.** When a change adds, removes or renames something a person would
  notice (a feature, a screen, a setting, what's stored or sent, supported Android versions,
  Play availability), update the home page's features, steps, FAQ or private panel in the same
  change, along with the README, store listing and privacy policy where they say the same thing.
  Internal refactors and fixes need no site change.
- The phone on the home page shows `docs/play-store/screenshots/` directly; when you redraw the
  store screenshots, check each slide's alt text and caption (`data-name`, `data-desc`) still fits,
  and add or drop a slide (and its dot) if the set changes.
- Follow the family look and voice (docs/family-look.md; no streaks or guilt copy). Quote only built-in copy or
  verified passages; no claims the app doesn't back up.
- Passages on the site come only from `app/src/main/resources/quotes.json`, exactly as written there
  (those are verified), with the same attribution line.
- `docs/assets/site.css`, `site.js` and `_layouts/default.html` are the same in Stagira, Lyceum, Telos,
  Kairos and Galene; change them in toolcrate-family and sync. Preview: `cd docs && jekyll build` (or `jekyll serve`), then
  look at the home page in light, dark and at phone width.
