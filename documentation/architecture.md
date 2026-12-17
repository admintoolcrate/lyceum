# Architecture

Kotlin, Jetpack Compose, Material 3, Room, Hilt, WorkManager, DataStore. Min SDK 26, target SDK
36, compile SDK 37.2 (Android 17), JVM 17. Kotlin 2.4, compiled by AGP 9's built-in Kotlin. Versions live only in `gradle/libs.versions.toml`. One module, `app`.

## Packages (`cc.toolcrate.lyceum`)

| Package | Holds |
|---|---|
| `LyceumApplication`, `MainActivity` | Hilt app; the single activity, secure-window flag, the cover, intent actions |
| `data/db` | Room: `LyceumDatabase`, entities, DAOs, the FTS4 index, `SeedPrompts` |
| `data/repo` | `EntryRepository`, `PromptRepository`: the only thing ViewModels use for data |
| `data/settings` | `SettingsStore` (DataStore Preferences) and the `Settings` snapshot |
| `domain` | Pure Kotlin, no Android imports, all unit-tested: prompt rotation, quote choice, merge policy, PIN rules, reminder schedule, search query, tags, calendar and week maths, week review |
| `quotes` | Loads `app/src/main/resources/quotes.json` into `Quote`s; the `Theme` enum |
| `reminder` | WorkManager worker, scheduler, notifier, and the receiver for boot, update and clock changes |
| `security` | `AppLock` (state, timeouts, biometric) and `PinHasher` |
| `backup` | `JournalCodec` (JSON), `JournalPorter` (export/import), `Envelope` (encryption), `KeyVault`, `DriveBackup` and `BackupWorker`; `backup/drive` is the only network code |
| `stagira` | The intent contract with Stagira and the goal slot on Today |
| `widget` | `TodayWidget` (home-screen widget) |
| `ui/theme` | Palette (`paper(dark, accent)`, the five `Accent` themes), type (Geist, Geist Mono), shapes, `LyceumTheme.paper` tokens |
| `ui/components` | Shared pieces: the header row (`AppHeader`) and cover, passage line, progress bar, entry card, chips |
| `ui/<screen>` | `editor`, `entry`, `journal`, `search`, `week`, `settings`, `prompts`, `lock`, `nav` |
| `di` | `AppModule`: database, DAOs, DataStore, WorkManager, `Clock` |

## Screens and navigation

`ui/nav/LyceumApp.kt` holds one `NavHost`. Tabs (bottom bar): `today`, `journal`, `search`, `week`.
Other routes: `entry/{date}`, `edit/{date}` (ISO date), `settings`, `prompts`, `about`. The bottom
bar shows only on the four tabs. `MainViewModel` holds the current day (re-checked when the app
returns, so Today rolls over after midnight) and the lock state; the lock screen covers everything
while locked.

## State

MVVM: each screen collects a `StateFlow<UiState>` from its `@HiltViewModel`; events go up as
lambdas. The editor keeps its draft in `SavedStateHandle` (process death) and, a moment after
typing pauses, in `data/drafts/DraftStore` on disk (the app closed, a crash, a restart). The Today tab
keeps a page begun before midnight on its own day until it is saved or left (`ui/nav/LyceumApp.kt`). Settings
are a `Flow<Settings>` from `SettingsStore`.

## Rules that shape the code

- Logic that can be pure goes in `domain/` with a JVM unit test.
- Time comes from an injected `java.time.Clock`, never `LocalDate.now()` in logic.
- Colours come only from `LyceumTheme.paper`; no hard-coded colours in screens.
- `INTERNET` is used only by `backup/drive`, and only when the person turns the backup on.

## Tests (`app/src/test`)

JVM and Robolectric: domain tests, Room tests on an in-memory database (`DbTest`,
`EntryRepositoryTest`, `PromptRepositoryTest`, `MigrationTest`), backup format and encryption,
security, reminder scheduling, the Stagira contract, the editor draft, and `RenderTest`, which
draws real screens in light and dark to `app/build/screens/`. `StoreGraphics` draws the Play
screenshots when run with `-Pstore=true`.

_Last checked against the code: 17 December 2026._
