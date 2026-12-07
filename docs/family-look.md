# The ToolCrate family look

Stagira, Lyceum, Telos, Kairos and Galene are one family: quiet, private, bookish tools. This
page is the same in all five repositories; change it in all five together. Stagira is the reference
implementation (`ui/Theme.kt`, `ui/ToneTokens.kt`).

## Colour: Mono

Black on white, white on black. No cream, no sepia, no tinted pages.

| Token | Light | Dark | Use |
|---|---|---|---|
| page | `#FFFFFF` | `#000000` | background, surface |
| card | `#F7F7F6` | `#0E0E0E` | cards, sheets |
| raised | `#F0F0EE` | `#171717` | pressed, selected containers |
| high | `#F3F3F2` | `#121212` | surfaceContainerHigh |
| tint | `#ECECEA` | `#262626` | soft fill for chosen or kept things |
| ink | `#111111` | `#FFFFFF` | text, primary buttons, marks |
| muted | `#6E6E6E` | `#9A9A9A` | secondary text |
| line | `#CFCFCC` | `#3A3A3A` | outlines |
| hairline | `#EAEAE8` | `#1C1C1C` | dividers |
| gold | `#A8834E` | `#D6B47A` | the one accent, used sparingly: a milestone, a highlight |

- Material roles: primary = ink, secondary = ink, secondaryContainer = tint, tertiary = gold,
  outline = line, outlineVariant = hairline, surfaceContainerLow = card.
- **No alarm red.** Errors and warnings are said in words, in ink. (Telos's priority colours are
  the one exception, and always come with a text or shape cue.)
- Dark mode is true black.

## Type

- **EB Garamond** for display moments only: the app name, big figures (counts, timers), quoted
  or reflective passages, and a screen's title (`ScreenTitle`, 30/34 sp, as Stagira's top bars).
  Material `display*` roles.
- **Inter** for everything else: `headline*` Light/Normal, `title*` SemiBold, `body*` Normal,
  `label*` Medium. Inter's weights come from its variable axis.
- Big display type scales with the system font size only up to 1.25x; body text scales fully.

## Shape and space

- Cards: 24 dp corners. Bottom sheets and dialogs: 28 dp. Small tiles: 14 dp. Buttons: Material's
  pill. Other small parts keep Material's defaults (`Shapes(4, 8, 24, 24, 28)`).
- Spacing in 4 dp steps; 24 dp page margins; hairline dividers instead of shadows; no tonal
  elevation.

## Icons and store graphics

- Launcher icon: the mark in `#FAFAF8` on ink `#111111`, stroke 3 on the 108-unit canvas, one
  simple idea per app (Stagira: tally, Lyceum: open book, Telos: open ring around a point,
  Kairos: wave in a circle, Galene: a low moon over a level sea line). No accent colour in the mark. Monochrome themed icon provided.
- Play icon (512) and feature graphic (1024x500): drawn from the launcher vector by
  `tools/family_graphics.py` (the same script in every repo), on `#0F0F0F`: mark on the left,
  name in EB Garamond `#F2F2F0`, a letter-spaced Inter label in grey `#9A9A97`
  ("THE HABIT LEDGER"), then one sentence in Inter, same grey. For example:
  `python3 tools/family_graphics.py Kairos "THE CALM KIT" "Calm tools for hard moments." app/src/main/res/font docs/play-store/graphics app/src/main/res/drawable/ic_launcher_foreground.xml`
- Store name: `Name – Descriptor` with an en dash (`Stagira – Habit Tracker`).
- Tagline: one short sentence ending in a full stop.

| App | Store name | Label | Tagline |
|---|---|---|---|
| Stagira | Stagira – Habit Tracker | THE HABIT LEDGER | Count the days you keep. |
| Lyceum | Lyceum – Daily Journal | THE DAILY JOURNAL | One quiet page a day. |
| Telos | Telos – Tasks & Goals | THE TASK BOOK | Tasks with a reason. |
| Kairos | Kairos – Calm Tools | THE CALM KIT | Calm tools for hard moments. |
| Galene | Galene – Calm Noise | THE NOISE MACHINE | Steady noise for focus and sleep. |

## Plain, not a template

The family should look made by a person who reads books, not generated. In the apps, the store
graphics and the websites, leave these out:

- Small letter-spaced capitals over a heading ("THE DAILY JOURNAL · FOR ANDROID"), and pulsing
  or glowing dots. The one letter-spaced label is the one on the Play graphics.
- Headlines that turn grey or italic halfway through ("One quiet page *a day.*"). Say the
  sentence once, in one colour.
- Rows of ticks ("✓ Free ✓ No ads"), emoji, arrows after links ("Read more →").
- Grids of identical cards with an icon on top; cards that lift, glow or tilt on hover.
- Things that float, drift in on scroll, or animate for decoration. Motion is for feedback only
  (Kairos's breathing circle is the exception: it is the feature).
- Gradients, blurred glass, glows, coloured shadows, background video.
- Numbered or Roman-numeralled steps (I, II, III). Steps in order need no numbers.
- Giant decorative quotation marks. A quotation is set in plain inverted commas, “like this”.
- A closing banner that repeats the headline with two buttons.
- Slogans above sections ("Everything you need, nothing you don't"). A heading names the
  section; the text says what is there.

Use instead: a heading, then plain sentences; lists set as a name and a line, divided by
hairlines; numbers in plain figures; one button where one is needed; links as underlined text.

## Settings: the same page in every app

Every app's settings page has the same sections, in this order, with these names. A section an
app has nothing for is left out; the order of the rest doesn't change. An app's own section
(Lyceum's Prompts, Telos's Tasks, Kairos's Breathing, Galene's Sound) goes after Appearance.

1. **Appearance**
   - Theme: `Auto · Light · Dark`. Auto follows the phone. Dark is true black.
   - Motion: `Auto · Reduced · Full`. Auto follows the phone's animation setting. Only in apps
     that move (Stagira, Telos, Kairos); a setting must always change something.
   - Haptics: a switch, "A light tap when you press things", on by default. Only in apps that
     tap (Stagira, Kairos).
   - Widget background: `Match app · Black · Glass · Clear` (apps with widgets).
   - Stagira alone also has Accent (Mono, Gold, Sage, Ocean, Rose, Lavender, Clay).
2. **The app's own section(s)**
3. **Reminders**: each one off by default; when on, its time. No count of days in the text.
4. **Privacy**
   - App lock: a PIN, with fingerprint or face if the phone has it.
   - Lock after: `Immediately · 1 minute · 5 minutes`.
   - Hide in recent apps: blanks the app switcher preview and blocks screenshots (always on
     while the app lock is on).
   - Hide widgets while locked: widgets say "Locked" and nothing else.
   - A short line saying what leaves the phone, in the words under Voice.
5. **Your data**: Export (plain JSON), Import (merges, never deletes), Backup to Google Drive
   (optional; your own Drive, encrypted with your passphrase).
6. **About**: version, What leaves this phone / privacy policy, source code, licences, Support
   us (Ko-fi), and The family (the other four apps, each with its mark and one line).

Rows look the same everywhere: title in `titleMedium`, one line of detail in `bodyMedium` muted,
a switch or the current value on the right, hairlines between groups, section names in
`titleSmall` ink (not letter-spaced capitals).

## Widgets and quick ways in

- Every app has at least one home-screen widget, drawn the same way: the page or card colour of
  the widget background setting, 24 dp corners (or the launcher's own radius on Android 12+),
  the app's name or the widget's subject in the first line, Inter only (widgets can't load EB
  Garamond), no icons standing in for words, tapping it opens the matching screen.
  - Stagira: a goal, your week, your ledger, a passage.
  - Lyceum: today's prompt; tap to write.
  - Telos: today's tasks; add a task.
  - Kairos: urge and panic, two buttons.
  - Galene: the colour that's playing, with play/pause.
- With the app lock on and "Hide widgets while locked" set, a widget shows "Locked" and the app's
  name only. Kairos's panic button is never hidden.
- Widget previews (`previewLayout`/`previewImage`) and descriptions say what the widget does in
  one plain line.

## Websites

The five sites share `docs/assets/site.css`, `site.js` and `_layouts/default.html`; change them in
all five. A home page is: the header, an opening (a line naming the app, the tagline as the
heading, two or three sentences, one button, one line of facts), the app's own screens in a
plain phone frame, then sections with the heading on the left: How it works, a passage or line
from the app, What it does, Privacy, Questions, The family. No closing banner.

## Quotations

- Always in inverted commas (“ ”), in the apps, on the sites, in store text and READMEs.
- Each reads as a whole sentence on its own: it starts with a capital and ends with a full stop.
  Leave off a leading connective that points back to text the reader can't see ("Similarly",
  "Hence", "And", "For", "This is why…") and capitalise the first word; end early on a full stop
  rather than trailing "…". Use "…" only for words left out in the middle.
- Aristotle is Rackham's words exactly apart from those changes; `tools/verify_quotes.py`
  (Stagira and Lyceum) checks every passage, abridged ones included.
- Attribution in one quiet line beneath: "Aristotle, Nicomachean Ethics II.1, 1103b, tr. H. Rackham".

## Voice

- Plain, warm, second person, short sentences. No exclamation marks.
- No guilt, no pressure, no "you missed", no streak nagging.
- Privacy said simply and the same way everywhere: "No ads, no accounts. Everything stays on
  your phone." Optional backup is "your own Google Drive, encrypted with your passphrase".
- No medical, therapeutic or productivity-miracle claims.
