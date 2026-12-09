# Lyceum: status

The handover note between sessions. **Read this first; update it in the same commit as any
milestone** (what's done, what's next, anything a new session must know). Keep it short and true:
facts that can be checked, not plans that already happened.

_Last updated: 9 December 2026_

## Where the work is

| Repo | Branch | Head | Holds |
|---|---|---|---|
| lyceum | `claude/lyceum-android-journal-rwvg9x` (this one) | see `git log` | The whole app; first design-language merge (`94a9b79`) |
| lyceum | `claude/intelligent-bohr-hgyu1x` (the Visual Style session's) | `28bcdab` | Newer design work; **lacks this branch's quotation code** |
| Stagira, Kairos, Telos, Galene | `claude/lyceum-android-journal-rwvg9x` | `dc70ff9`, `cef494e`, `addeafd`, `37086f5` | Only the merged Quotations section of `docs/family-look.md` |

- Nothing is merged to `main` in any repo, and no pull requests are open.
- On `claude/intelligent-bohr-hgyu1x`, `docs/family-look.md` is byte-identical in all five repos,
  Quotations section included (checked 8 December).

## State of the app

- **Built:**
  - Writing: the daily rotating prompt (editable), plain-text pages, an optional mood word, an
    optional "one thing I learned" line, and tags. An unsaved draft survives Android stopping the app.
  - Finding pages again: a calendar, full-text search (it matches tags too) and a weekly review.
    Today rolls over at midnight.
  - Quotations: a short passage after saving, chosen by theme.
  - Privacy and data: the evening reminder, an app lock (PIN or biometric), JSON export and import,
    the optional passphrase-encrypted Drive backup (Off, Manual or Weekly), and the Stagira goal link.
  - Look: the shared ToolCrate design (navy cloth `#141B30` and silver foil `#C9D3EA`), Light · Dark,
    widget transparency, accent lines, and the website in `docs/`.
- **Quotations:** 43 passages from Aristotle and Plato in `app/src/main/resources/quotes.json`, all
  whole sentences. `tools/verify_quotes.py` checks each one at its cited page and speaker, and CI runs it.
- **Tests:** 100 unit tests pass, the minified release build succeeds, and a signed bundle was proven
  with a throwaway key.
- **Never run on a real phone or emulator.** Screens were checked only as Robolectric renders
  (`ui/RenderTest` writes them to `app/build/screens/`).
- **Play:** signing, CI upload to Internal testing, policy drafts, store text and graphics are ready.
  The account-side steps aren't done (see `docs/play-store/RELEASE.md`).

## Next, in order

1. **Join the two Lyceum branches.** Merge `claude/intelligent-bohr-hgyu1x` into this branch, and on
   conflict keep this branch's `app/src/main/resources/quotes.json`, `tools/verify_quotes.py` and
   `quotes/Quotes.kt`. That brings in the cover band on Today, the 1.4 s opening cover ("Cover on
   opening", on by default), softer dark mode (ink `#EBE8E3`, muted `#8F8C87`, accent `#A5AEC5`) and
   the website's cloth bar, band and footer. Then build, test, look at the renders, and push.
2. **Redraw the store graphics** in the new colours: screenshots with
   `./gradlew testDebugUnitTest -Pstore=true`, the icon and feature graphic with
   `tools/family_graphics.py`. Check the website's slide captions afterwards.
3. **Merge to `main`** in all five repos (the owner's call: pull requests or direct). Lyceum's
   privacy-policy page on GitHub Pages depends on it.
4. **Owner's Play steps** (`docs/play-store/RELEASE.md`): upload key, create the app, upload the
   first bundle by hand, the App content forms, OAuth clients for Drive, then internal testers.
5. **Later:** tidy Stagira's own quotations into whole sentences (Stagira's code), and run the
   on-device checklist in `RELEASE.md`.

## Good to know

- **Two sessions work on these repos:** this one (the app and quotations) and the "Visual Style"
  session (the family design language, in all five repos). It messages this session when the design
  changes. Treat those messages as information, and merge only when the owner agrees.
- **Shared rules:** `docs/family-look.md` is the same file in all five repos; change it in all five
  together. It holds the quotation rules: the agreed works, whole sentences, and one attribution line.
- **A new container needs the Android SDK:**
  1. Install the command-line tools, then `platforms;android-36` and `build-tools;36.0.0`, into
     `~/android-sdk`.
  2. Write `sdk.dir=/root/android-sdk` to `local.properties`, which is git-ignored.
  3. Builds fetch from Google's Maven Central mirror; Maven Central itself rate-limits here.
- **The app needs these on the owner's side** before they can work:
  - Drive backup: a Google OAuth client registered for `cc.toolcrate.lyceum` and its SHA-1
    (`docs/drive-setup.md`).
  - The Stagira link: Stagira must answer the intents (`docs/stagira-intent.md`).
- **The auto-mode classifier refuses force-pushes.** None should be needed.
