# Lyceum

A quiet daily reflection journal for Android.

Website: https://lyceum.toolcrate.cc (source in `docs/`).

One short prompt a day. Write a few lines, note your mood if you like, and one thing you learned.
After you save, a short passage from Aristotle or Plato chosen to suit the day.

- Free, no ads, no accounts, no analytics. Everything stays on your phone.
- No streaks, no scores, no guilt.
- Today shows the date and word count beside your writing or above it on smaller screens.
- Calendar, search, tags and a weekly review.
- Optional gentle evening reminder.
- App lock (PIN or biometric; locks again at once, after 1 or after 5 minutes), hide in recent apps, JSON export/import, and a plain-text export to read anywhere.
- A home-screen widget with today's prompt.
- Optional passphrase-encrypted backup to your own Google Drive (hidden app folder).
- Optional link to a goal in [Stagira](https://github.com/admintoolcrate/Stagira).

<p>
  <img src="docs/screens/today-light.png" width="200" alt="Today, light">
  <img src="docs/screens/journal-light.png" width="200" alt="Journal calendar, light">
  <img src="docs/screens/week-dark.png" width="200" alt="Weekly review, dark">
</p>

## Building

Requires JDK 17+ and the Android SDK (platform 36).

```bash
./gradlew assembleDebug
```

```bash
./gradlew testDebugUnitTest
```

`RenderTest` draws the real screens, light and dark, into `app/build/screens/`; `docs/screens/` holds copies.

## Docs

- `documentation/`: how the app and the website work (features, architecture, data, quotations,
  website, build and release), kept current with every change.
- `STATUS.md`: where the work stands and what's next (kept up to date).
- `CLAUDE.md`: project conventions.
- `docs/drive-setup.md`: registering the Google OAuth client for the optional Drive backup.
- `docs/stagira-intent.md`: the intent contract with Stagira.
- `docs/play-store/RELEASE.md`: getting onto Google Play, from upload key to internal testing
  (`tools/upload_key.sh` makes the key and sets the signing secrets in one step).
- `third_party/README.md`: bundled fonts and the source of the quotations.
