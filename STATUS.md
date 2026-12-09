# Lyceum: status

The handover note between sessions. **Read this first; update it in the same commit as any
milestone** (what's done, what's next, anything a new session must know). Keep it short and true:
facts that can be checked, not plans that already happened.

_Last updated: 9 December 2026_

## Where the work is

| Repo | Branch | Holds |
|---|---|---|
| lyceum | `main` | Everything, including the Visual Style work (pull requests #5 and #6) |
| lyceum | `claude/lyceum-android-journal-rwvg9x` | Level with `main`; work continues here |
| Stagira | `claude/whole-sentence-quotes` | One passage without its leading "Still,", and its quote checker enforcing whole sentences; not merged |

- `main` builds in CI, and GitHub Pages deployed it, so the website and its privacy policy are live
  (`/privacy/`, `/delete-data/`). This container can't reach the site itself to look.
- `docs/family-look.md` is byte-identical on the default branch of all five repos (checked
  9 December). The older `claude/lyceum-android-journal-rwvg9x` branches in Stagira, Kairos, Telos
  and Galene hold an earlier copy and are superseded: nothing there needs merging.
- Galene has no `main`; its default branch is `claude/exciting-euler-mjnfev`.

## State of the app

- **Built:**
  - Writing: the daily rotating prompt (editable), plain-text pages, an optional mood word, an
    optional "one thing I learned" line, and tags. An unsaved draft survives Android stopping the app.
  - Finding pages again: a calendar, full-text search (it matches tags too) and a weekly review.
    Today rolls over at midnight.
  - Quotations: a short passage after saving, chosen by theme.
  - Privacy and data: the evening reminder, an app lock (PIN or biometric), JSON export and import,
    the optional passphrase-encrypted Drive backup (Off, Manual or Weekly), and the Stagira goal link.
  - Look: the shared ToolCrate design (navy cloth `#141B30` and silver foil `#C9D3EA`), the cover
    band on Today, the 1.4 s opening cover ("Cover on opening", on by default), softer dark mode,
    Light · Dark, widget transparency, accent lines, and the website in `docs/` (cloth bar, band, footer).
- **Quotations:** 43 passages from Aristotle and Plato in `app/src/main/resources/quotes.json`, all
  whole sentences. `tools/verify_quotes.py` checks each one at its cited page and speaker, and CI runs it.
- **Tests:** 101 unit tests pass, the minified release build succeeds, and a signed bundle was proven
  with a throwaway key.
- **Never run on a real phone or emulator.** Screens were checked only as Robolectric renders
  (`ui/RenderTest` writes them to `app/build/screens/`).
- **Play:** signing, CI upload to Internal testing, policy drafts, store text and graphics are ready.
  The account-side steps aren't done (see `docs/play-store/RELEASE.md`).

## Next, in order

1. **Stagira:** merge `claude/whole-sentence-quotes` (the owner's call). After it, all 114
   passages in the family (Lyceum's 43, Stagira's 71) pass the same whole-sentence check.
2. **Owner's Play steps** (`docs/play-store/RELEASE.md`): upload key, create the app, upload the
   first bundle by hand, the App content forms, OAuth clients for Drive, then internal testers.
3. **On-device checklist** in `RELEASE.md`. It needs a phone or an emulator; this container has no
   KVM, so it can't run one.
4. **Store graphics colours:** the Play icon and feature graphic follow `docs/family-look.md`, which
   still says `#0F0F0F`. Recolouring them is a family-wide decision for the Visual Style session.

## Good to know

- **Documentation** lives in `documentation/` (index in its README) and is updated in the same
  commit as any change it describes (rule in `CLAUDE.md`). Started 9 December.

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
  4. `dl.google.com` (the SDK download) is blocked in the Default cloud environment; the
     "toolcrate Android" environment allows it.
  5. Repos without the mirror in `settings.gradle.kts` (Stagira) can hit Maven Central's 429s; a
     local `~/.gradle/init.d` script that puts the mirror first gets round it without a commit.
- **Website preview:** `gem install jekyll jekyll-redirect-from jekyll-sitemap`, then
  `cd docs && jekyll build`.
- **The app needs these on the owner's side** before they can work:
  - Drive backup: a Google OAuth client registered for `cc.toolcrate.lyceum` and its SHA-1
    (`docs/drive-setup.md`).
  - The Stagira link: Stagira must answer the intents (`docs/stagira-intent.md`).
- **The auto-mode classifier refuses force-pushes.** None should be needed.
- **Commits carry no model names** (CLAUDE.md). Three commits of 9 December (`0e27435`, `3abebd9`,
  `1cf532a`) have a co-author line naming a model; they are on `main`, so they stay as they are.
