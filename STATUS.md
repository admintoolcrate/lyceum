# Lyceum: status

The handover note between sessions. **Read this first; update it in the same commit as any
milestone** (what's done, what's next, anything a new session must know). Keep it short and true:
facts that can be checked, not plans that already happened.

_Last updated: 16 December 2026_

## Where the work is

- **Lyceum's identity** (merged to `main` in #30): "Keep this page" (the
  words step back, a hairline draws, the passage answers below; 200 ms, instant with animations
  off) replaces the bottom sheet; the week lives in the margin (each day in mono, the first words
  of its page and its word count); Mono is the home accent (the owner preferred it to Sage); the store screenshots lead with
  light. `RenderTest` covers keeping a page (the passage appears, writing again hides it) and the
  week's days for TalkBack.

- Today margin in #26 on `android/today-margin` from `main` at `cd05e89` (#25). The date
  and live body word count move above the prompt for narrow layouts and larger text.
  See PageWordsTest and RenderTest for count, TalkBack semantics, text entry and Save
  at 320 dp with double text. Build #70 passed unit tests, debug APK, lint and all 43
  quotation checks at `f062321`. Reviewed light, dark and narrow renders and refreshed
  the Today images in `docs/screens/`. Local Gradle could not resolve the Android plugin.
- Draft recovery #25 merged after CI passed. If storage remains unavailable after a
  retry, recent edits can still be lost after a restart.
- Website opening #24 and instructions #23 merged. The Jekyll build and Chromium checks
  passed for keyboard, both themes, reduced motion, narrow screens and clearing demo text
  on reload, Back and close/reopen. The website keeps no drafts. Shared files come from
  toolcrate-family through family sync.
- No Play uploads, releases or tags until the owner asks. Merging to `main` publishes `docs/`.

### Branches that look stale (the owner decides; sessions don't delete branches)

| Branch | Against `main` |
|---|---|
| `claude/intelligent-bohr-hgyu1x`, `claude/kairos-android-architecture-ap2l0b`, `claude/awesome-keller-2ax1go`, `claude/admiring-tesla-cjy5sl`, `family/sync` | Nothing unmerged; safe to delete |
| `claude/lyceum-android-journal-rwvg9x` | 2 commits: an older STATUS.md (superseded by this one) and `__pycache__/` in `.gitignore` (now on `main`) |
| `claude/zen-goodall-2wl491` | A "The family" section for the README linking the four sister apps; never merged. Merge it or let it go |
| `claude/exciting-euler-mjnfev`, `ccr-b8a48d60-dtjtr9` | Edits to shared family files, superseded by toolcrate-family |

## State of the app

- **Built:** daily prompt (editable), plain-text pages with an optional mood word, "one thing I
  learned" and tags; calendar, full-text search and a weekly review; a passage after saving;
  evening reminder; app lock (PIN or biometric); JSON export and import; optional
  passphrase-sealed Drive backup (Off, Manual, Weekly); widget; the Stagira goal link.
- **Never losing a word (14 December):** unsaved pages are kept on disk as well as in the saved
  state, a page begun before midnight keeps its day, saves finish even if the screen closes, and
  an import is all or nothing with a 128 MB limit.
- **Lock (14 December):** a trip the app asked for (picker, Google, Stagira) can no longer leave a
  later trip unlocked.
- **Accessibility (14 December):** headings, calendar days, PIN keys, switches and text fields
  for TalkBack; the lock screen and PIN dialog scroll at 200 % text and in landscape.
- **15 December:** Export as plain text (every page in date order, for reading anywhere; only the
  JSON is imported); a sealed-backup round-trip test and a twenty-year scale test; any unexpected
  Drive fault is reported instead of closing the app. CI prints lint findings on every run; what's
  left are dependency updates, worth one deliberate upgrade PR.
- **15 December, later:** the weekly Drive backup tries again (up to three times, backoff from
  30 minutes) after no connection or a busy Google, instead of waiting a week; `ContrastTest`
  holds every theme to WCAG AA for text and control outlines.
- **16 December:** Cover on opening is off until chosen (the app opens straight to the page);
  fields, chips and choices have an `outline` at 3:1 contrast; AGP 8.11.2, Gradle 8.14.9,
  Robolectric 4.18.1.
- **17 December:** the library move: Kotlin 2.4.21 (AGP 9's built-in Kotlin; the separate Kotlin
  Android plugin is gone), AGP 9.5.3, Gradle 9.9.4, compile SDK 37.2 (target stays 36), KSP
  2.3.16, Hilt 2.61, Compose BOM 2026.12.00 and current AndroidX, kotlinx serialization 1.13 and
  coroutines 1.11, Play services auth 22. One API rename (time picker colours). The Material
  outline role is the 3:1 `outline` grey; the family guide says the same (toolcrate-family#17).
- **Quotations:** 517 passages in `app/src/main/resources/quotes.json` (the owner asked for at
  least 500, Stoics included): Aristotle, Plato, Epictetus, Epicurus (via Diogenes Laertius),
  Cicero, Plutarch, Isocrates and Xenophon, all 1874–1930 translations on Perseus.
  `tools/verify_quotes.py` checks each at its cited place and speaker, and that the work's year
  is the Perseus file's own edition; CI runs it. Marcus Aurelius and Seneca have no English text
  on Perseus, so they can't be verified and aren't used.
- **Tests:** about 135 unit and Robolectric tests, run by CI on every push.
- **Never run on a real phone or emulator.** Screens were checked only as Robolectric renders.

## Next, in order

1. **On a phone, when one is available:** keeping a page with TalkBack and the soft keyboard
   up (the passage should scroll into view above the keyboard), and the week at 200 % text.
2. **Moods:** the identity brief says "mood as three quiet chips"; the app keeps its five words
   (Heavy to Bright), as the approved site copy lists them. Changing to three would change stored
   data and needs the owner's decision.
3. **Owner's Play steps** (`docs/play-store/RELEASE.md`, a table at the top says what's left):
   `tools/upload_key.sh ~/keys`, create the app and upload the first bundle by hand, App content
   and listing, Drive OAuth clients, internal testers and the on-device checklist.
4. Upload the redrawn store screenshots and graphics with the first listing.

## Good to know

- **Documentation** lives in `documentation/` (index in its README), updated in the same commit
  as the change it describes, with an Accessibility section in `features.md`.
- **Commits carry no model names** (CLAUDE.md). The auto-mode classifier refuses a commit with a
  co-author line that names one, and it refuses force-pushes.
- **Building in a cloud container:** the Android SDK and Google's Maven come from `dl.google.com`
  (`maven.google.com` redirects there). The Default cloud environment blocks it, so no Gradle
  build runs there; CI builds every push instead. The "toolcrate Android" environment allows it:
  install `platforms;android-36` and `build-tools;36.0.0` into `~/android-sdk` and write
  `sdk.dir=/root/android-sdk` to `local.properties` (git-ignored).
- **Website preview:** `gem install jekyll jekyll-redirect-from jekyll-sitemap`, then
  `cd docs && jekyll build`.
- **The app needs these on the owner's side** before they can work:
  - Drive backup: an Android OAuth client for `cc.toolcrate.lyceum` and each signing SHA-1
    (`docs/drive-setup.md`).
  - The Stagira link: Stagira must answer the intents (`docs/stagira-intent.md`).
