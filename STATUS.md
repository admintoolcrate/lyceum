# Lyceum: status

The handover note between sessions, written so anyone (a person or another assistant) can pick
up the work cold. **Read this first, then `CLAUDE.md` (the working rules: they apply whoever does
the work) and `documentation/README.md`.** Update this file in the same commit as any milestone.
Keep it short and true: facts that can be checked, not plans that already happened.

_Last updated: 17 December 2026_

## What Lyceum is

A quiet daily reflection journal for Android (`cc.toolcrate.lyceum`), one of five ToolCrate apps
(Stagira, Lyceum, Telos, Kairos, Galene) that share one design language. Free, no ads, no
accounts, no analytics, fully offline; the only network code is the optional, passphrase-sealed
Google Drive backup. The website (lyceum.toolcrate.cc) is `docs/`, published by GitHub Pages
from `main`, so **every merge to `main` publishes the site**.

## Where the work is

- **`main` is the truth.** Nothing is in flight in this repository: no open pull requests, and
  the last session's branch (`claude/project-thread-egj51y`) is level with `main`.
- **Not released.** No Play uploads, releases or tags until the owner asks.
- **How changes land:** one pull request per change, CI green (`.github/workflows/build.yml`:
  quote checker, `./gradlew testDebugUnitTest assembleDebug lintDebug`), then merge. The owner
  allowed sessions to review and merge their own Lyceum PRs once CI is green. Never force-push,
  delete branches, change repository settings or secrets, or add network access, analytics,
  tracking or accounts.
- **Shared files are not edited here:** `docs/family-look.md`, `docs/assets/site.css`,
  `site.js`, `docs/_layouts/default.html`, the fonts and family marks under `docs/assets/`, and
  `tools/family_graphics.py` come from `admintoolcrate/toolcrate-family` (`files/`). Change them
  there and run its `python3 tools/sync.py pr`, which opens a "Sync the family's shared files" PR
  in each app.

### Merged most recently (newest first)

| PR | What |
|---|---|
| #44 | Family sync: the guide now says cover off by default and the 3:1 `outline` grey |
| #43 | Kotlin 2.4.21 (AGP 9's built-in Kotlin), AGP 9.5.3, Gradle 9.9.4, compile SDK 37.2 (target stays 36), KSP 2.3.16, Hilt 2.61, Compose BOM 2026.12.00, current AndroidX, kotlinx serialization 1.13, coroutines 1.11, Play services auth 22 |
| #42 | The Material `outline` role is the 3:1 `outline` grey (outlined buttons too) |
| #41 | AGP 8.11.2, Gradle 8.14.9, Robolectric 4.18.1 (superseded by #43 for the toolchain) |
| #40 | Fields, chips and accent choices outlined at 3:1 contrast; `ContrastTest` holds it |
| #39 | Cover on opening off until chosen: the app opens straight to the page |
| #36 | 517 verified passages, Stoics and other classics among them |
| #30, #33 | Lyceum's identity: "Keep this page", the week in the margin; Mono as the home accent |
| #28 | Weekly Drive backup retries a passing failure (3 tries, backoff from 30 min) |
| #25, #26 | Drafts survive a storage failure; Today's dated margin and live word count |
| #20 | Export as plain text, readable anywhere (only the JSON export is imported) |
| #10–#14, #19 | Never losing a word (disk drafts, midnight, all-or-nothing import), lock fix, TalkBack and 200 % text, release script, lint in CI |

The same day, the four sister apps got the matching change (cover off by default, 3:1
outlines): stagira#47, telos#35, kairos#29, galene#29, and the guide toolcrate-family#17.

### Branches that look stale (the owner decides; sessions don't delete branches)

| Branch | Against `main` |
|---|---|
| All `claude/*`, `android/*`, `family/*`, `website/*` and `docs/*` branches not listed below | Nothing unmerged; safe to delete |
| `claude/lyceum-identity` | 1 work-in-progress commit, superseded by #30 |
| `claude/lyceum-android-journal-rwvg9x` | 2 commits: an older STATUS.md and a `.gitignore` line, both superseded |
| `claude/zen-goodall-2wl491` | 4 commits: a "The family" README section; never merged. Merge it or let it go |
| `claude/exciting-euler-mjnfev`, `ccr-b8a48d60-dtjtr9` | 1 commit each editing shared family files, superseded by toolcrate-family |

## State of the app

- **Built:** daily prompt (editable), plain-text pages with an optional mood word, "one thing I
  learned" and tags; calendar, full-text search and a weekly review; "Keep this page" with a
  passage after; evening reminder; app lock (PIN or biometric); JSON and plain-text export, JSON
  import; optional passphrase-sealed Drive backup (Off, Manual, Weekly); widget; the Stagira
  goal link.
- **Data safety:** unsaved pages are kept on disk as well as in saved state; a page begun before
  midnight keeps its day; saves finish even if the screen closes; an import is all or nothing
  (128 MB limit) and merges day by day, newer page wins, nothing local deleted. Room schemas are
  in `app/schemas/`; never a destructive migration.
- **Accessibility:** headings, calendar days, PIN keys, switches and fields labelled for
  TalkBack; lock screen and dialogs scroll at 200 % text; text at 4.5:1, control outlines at 3:1.
- **Quotations:** 517 passages in `app/src/main/resources/quotes.json` (Aristotle, Plato,
  Epictetus, Epicurus, Cicero, Plutarch, Isocrates, Xenophon; 1874–1930 translations on Perseus).
  `tools/verify_quotes.py` checks each word for word at its cited place; CI runs it. Never add a
  passage it can't verify.
- **Tests:** 146 unit and Robolectric tests; lint has no errors (warnings are known and minor).
- **Never run on a real phone or emulator.** Screens were checked only as Robolectric renders
  (`app/build/screens/` after `./gradlew testDebugUnitTest`).

## Next, in order

1. **On a phone, when one is available:** keeping a page with TalkBack and the soft keyboard up
   (the passage should scroll into view above the keyboard), the week at 200 % text, and the
   on-device checklist in `docs/play-store/RELEASE.md`.
2. **Moods:** the identity brief says "mood as three quiet chips"; the app keeps five words
   (Heavy to Bright), as the approved site copy lists them. Changing to three changes stored data
   and needs the owner's decision.
3. **Target SDK 37** (Android 17 behaviour) when Play asks for it or the owner wants it: compile
   SDK is already 37.2; raising the target needs a read of Android 17's behaviour changes and a
   phone check.
4. **Owner's Play steps** (`docs/play-store/RELEASE.md`, a table at the top says what's left):
   `tools/upload_key.sh ~/keys`, create the app and upload the first bundle by hand, App content
   and listing, Drive OAuth clients, internal testers. Upload the store screenshots and graphics
   with the first listing.
5. **Stale branches** above: the owner's call.

## Good to know

- **Build locally:** JDK 17+, Android SDK with `platforms;android-37.2` in `~/android-sdk`,
  `local.properties` with `sdk.dir=/root/android-sdk` (git-ignored). The SDK and Google's Maven
  come from `dl.google.com`; the owner's Default cloud environment now allows it, as does
  "toolcrate Android". Then `./gradlew assembleDebug testDebugUnitTest lintDebug` (about 3 min).
- **AGP 9 notes:** Kotlin is built in, so don't apply `org.jetbrains.kotlin.android`; compile SDK
  is set as `compileSdk { version = release(37) { minorApiLevel = 2 } }` (Compose UI 1.13 needs
  37.1 or later).
- **Documentation** lives in `documentation/` (index in its README), updated in the same commit
  as the change it describes.
- **Commits carry no model names or assistant identifiers** (CLAUDE.md), and no personal email.
- **Website preview:** `gem install jekyll jekyll-redirect-from jekyll-sitemap`, then
  `cd docs && jekyll build`.
- **The app needs these on the owner's side** before they can work:
  - Drive backup: an Android OAuth client for `cc.toolcrate.lyceum` and each signing SHA-1
    (`docs/drive-setup.md`).
  - The Stagira link: Stagira must answer the intents (`docs/stagira-intent.md`).
- **The family's to-do list** for all five apps is `STATUS.md` in `admintoolcrate/toolcrate-family`
  (mirrored to the owner's Todoist); keep its line format and keys if you edit it.
