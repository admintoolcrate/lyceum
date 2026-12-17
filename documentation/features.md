# Features

What a person sees, screen by screen. Defaults are the values a fresh install starts with
(`data/settings/SettingsStore.kt`).

## Opening

- **The cover.** Opened from the launcher, Lyceum shows its cover for 1.4 s: true black, the
  open-book mark and the name in white, "One quiet page a day." and "ToolCrate" in mono. A tap lifts it at once. It
  never shows on rotation, on returning to the app, or when opened from the widget, a shortcut or a
  notification. Settings → Appearance → *Cover on opening* (default **off**, so
  the app opens straight to the page; the family look's default is on, with Kairos and Lyceum off). `ui/components/Cover.kt`.
- **The lock**, if turned on, comes next (see Privacy).

## The four tabs

### Today
- The header holds the mark, name and Settings. Below “Today”, a 44 dp margin shows
  the page date and the number of whitespace-separated words in the body. The count is
  calculated on screen and excludes tags and the optional lesson. Below 320 dp of
  available writing width or above 110% text size, the date and count move above the
  question. TalkBack gets the full date and word count without a live announcement.
- The day's prompt uses Geist Light at 28 / 34 sp. Prompts take
  turns by date in the order set on the Prompts screen, so a day keeps one prompt all day
  (`domain/PromptRotation.kt`).
- The page: plain text ("A few lines are plenty."), set at 17 / 27 sp so long entries read easily.
- *Mood · optional*: one of five words, Heavy, Low, Even, Good, Bright. Stored as a word, never
  shown as a score or a chart.
- *One thing I learned · optional*: a single line.
- *Tags · optional*: typed tags plus the ones used before. Tags are trimmed, lose a leading `#`, and
  are matched ignoring case (`domain/Tags.kt`).
- *Goal* (only when Stagira is installed and the link is on): link the page to a Stagira goal.
- *Keep this page* saves it (see "Keeping a page" below). After a short pause, the editor keeps a private draft.
  Reopening a day after a restart restores the last complete draft. If storage remains
  unavailable, recent edits may survive only in memory or Android saved state. A page still
  being written at midnight stays on its own day until it is saved or left. "Leave" without saving lets it go.
  Today rolls over to the new day after midnight, checked whenever the app comes back.

### Journal
- A month calendar, Monday first; a small dot under each day with a page. No counts.
- The pages beneath it, newest first, each with its mood word, learned line and tags.
- Tapping a day opens its page, or a blank page for that day if there is none; past days can be
  written.
- A month with no pages says "No pages this month. The calendar keeps no score."

### Search
- Matches words in the page and the learned line as prefixes ("kind wor" finds "kindness" and
  "words"), and tags too (`domain/SearchQuery.kt`). Tags already used are offered as chips.
- Results show an excerpt around the first match. With none: "Nothing matches that. Try a single
  word or a tag."

### Week
- Monday to Sunday, with arrows for earlier weeks. The week lives in the margin: each day in mono
  in the 44 dp margin column, the first eight words of its page beside it (or its learned line,
  if that is all it has) and the page's word count on the right. A tap opens the page. A past day
  without one says "No page."; today without one says "Nothing yet today."; days still to come
  are blank. Below 320 dp or above 110 % text, the day sits above its words instead. TalkBack
  reads each day as one line ("Monday 16 November: A long walk…, 12 words").
- Under the days: *What you learned*, *How the days felt* (mood words by day) and *Threads* (tags
  of the week). No totals or scores (`domain/WeekReview.kt`).
- A week with no pages at all says "No pages this week. Whenever you like, there's room for a few
  lines." instead of seven empty days.

## A page (Entry)

Read-only view of one day, with Edit and Delete. Delete asks first.

## Keeping a page: the passage

Lyceum's signature (`ui/editor/KeptPassage.kt`). *Keep this page* saves the page; then the words
(page and learned line) step back from ink to muted, a hairline draws across under the button, and
the passage appears below it in inverted commas beside its accent line, with one attribution
line. It takes 200 ms with no bounce, and happens at once when the phone's animations are off
(Remove animations, or the animator scale at 0). The screen scrolls to the passage, and TalkBack
reads it as it appears. "Kept." sits beside the button. Writing again brings the words back to
ink and hides the passage until the page is kept again. On Today the passage stays; a past day's
page shows *Done* under it, which goes back. The passage suits the page's theme and is the same
each time that day is kept. See [quotations.md](quotations.md).

## Settings

In the family's section order:

| Section | Setting | Default |
|---|---|---|
| Appearance | Theme: Light · Dark (follows the phone until chosen) | follows the phone |
| | Accent: Mono · Slate · Sage · Dusk · Tide, each a swatch beside its name | Mono (Lyceum's home accent) |
| | Cover on opening | off |
| | Widget transparency, 0–100 % with a live preview | 0 % |
| Journal | Prompts: edit, reorder, switch off, add your own, restore the built-in twelve | twelve built-in, all on |
| Reminders | Evening reminder, with a time | off, 21:00 |
| Privacy | App lock (PIN) | off |
| | Change PIN | |
| | Fingerprint or face | off |
| | Lock after: Immediately · 1 minute · 5 minutes (a trip Lyceum starts itself, such as the file picker, Google sign-in or Stagira, doesn't lock if it begins within 30 s and lasts under 10 minutes) | 1 minute |
| | Hide in recent apps (always on while the lock is on) | off |
| | Hide the widget while locked (it then says only "Locked") | off |
| Your data | Export to a file (JSON) | |
| | Export as plain text (every page in date order, for reading; not importable) | |
| | Import from a file (merges day by day) | |
| | Backup to Google Drive: Off · Manual · Weekly, with a passphrase | Off |
| About | Version, privacy, licences, and the other ToolCrate apps, each with its one-line promise (the same lines as `family:` in `docs/_config.yml`) | |

### Reminder
One gentle notification at the chosen time, only on days with no page yet; never mentions missed
days. Rescheduled after reboot, app update, and clock or time-zone changes
(`reminder/`, `domain/ReminderSchedule.kt`).

### App lock
A 4–8 digit PIN, stored only as a salted hash. After five wrong tries in a row each further miss
waits 30 s, doubling, up to an hour (`domain/PinRules.kt`). Fingerprint or face can stand in for the
PIN. While the lock is on, the app switcher preview is blank and screenshots are blocked.

### Export, import, backup
- Export writes every page and prompt as plain JSON wherever the person chooses.
- Export as plain text writes every page in date order with its prompt, mood, learned line, tags
  and goal (`domain/PlainText.kt`): a copy to read in any app, for good. Only the JSON is imported.
- Import adds pages from a Lyceum export; where a day exists in both, the newer page is kept.
  Nothing on the phone is deleted.
- Drive backup is the only network use. It writes one encrypted file to the app's hidden folder in
  the person's own Drive: on demand (Manual) or weekly on Wi-Fi with battery not low (Weekly). If the weekly backup
  meets a passing problem (no connection, Google busy), it tries again up to three times over the
  next hours before leaving a note in Settings.
  Restore merges like import. See [data.md](data.md) and `docs/drive-setup.md`.

## The widget

Today's prompt on the home screen, in the family widget style, at the chosen transparency. A tap
opens Today. With the lock on and *Hide the widget while locked*, it says only "Locked"
(`widget/TodayWidget.kt`).

## Stagira

If Stagira is installed, a page can be linked to one of its goals, and the linked goal opens in
Stagira. The contract is `docs/stagira-intent.md`. Stagira can also open a new Lyceum page with
`cc.toolcrate.lyceum.action.NEW_ENTRY`.

## Not in Lyceum, on purpose

Streaks, day counts, badges, scores, charts of mood, ads, accounts, analytics, crash reporting,
social features, AI analysis. See `CLAUDE.md`.

## Accessibility

- Screen titles and section names are headings, so TalkBack can jump between them.
- Calendar days are read as one item ("Wednesday 18 November, a page"), with "Read" or "Write" as
  the action. The PIN keys read as "Delete", "Enter" and the digits; the number of digits entered
  and a wrong PIN are announced.
- A setting with a switch is one control, read with its title and detail.
- Text fields, chips, outlined buttons and the accent choices have an outline of at least 3:1
  against the page (`outline` in `ui/theme/Color.kt`, also the Material outline role), so a field
  can be seen as a field; `ContrastTest` holds it. Cards keep the soft `line`.
- The page, "One thing I learned" and the tag field keep their names after the hint disappears.
- The lock screen and the PIN dialog scroll when large text or landscape doesn't fit, so Enter
  is always reachable (`ui/AccessibilityTest`).

_Last checked against the code: 17 December 2026 (outline as the Material role)._
