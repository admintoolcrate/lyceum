# Build, test and release

## Set-up

JDK 17+ and the Android SDK with `platforms;android-37.2` (Android Gradle plugin 9 fetches the
build tools it needs). Gradle 9 comes from the wrapper.
`local.properties` holds `sdk.dir` and is never committed. Builds fetch from Google's Maven
Central mirror first (`settings.gradle.kts`); Robolectric uses it too. In a cloud session the SDK
download host `dl.google.com` must be allowed (see `STATUS.md`).

## Everyday commands

```bash
./gradlew assembleDebug
```

```bash
./gradlew testDebugUnitTest
```

```bash
python3 tools/verify_quotes.py
```

`assembleDebug` must pass before every commit; run the tests too. After UI changes, look at
`app/build/screens/` (drawn by `RenderTest`, light and dark). `docs/screens/` keeps copies for the
README.

## Store graphics

- Screenshots: `./gradlew testDebugUnitTest -Pstore=true` draws them to `app/build/store/`; copy
  them to `docs/play-store/screenshots/` and check the website's slide captions
  ([website.md](website.md)).
- Play icon (512) and feature graphic (1024x500), from the launcher vector:

```bash
python3 tools/family_graphics.py Lyceum "THE DAILY JOURNAL" "One quiet page a day." app/src/main/res/font docs/play-store/graphics app/src/main/res/drawable/ic_launcher_foreground.xml
```

## CI (`.github/workflows/build.yml`)

Every push: verify the quotations, run the unit tests, build the debug APK, run Android lint
(`lintDebug`, which fails on errors), and upload the APK, the renders and the lint report as artifacts. A release run ("Run workflow" with *release* ticked, or a pushed
`v*` tag) also builds the signed bundle and uploads it to Play's Internal testing track, if the
upload key and Play credentials are in the repository secrets. versionCode is 1000 + the run
number.

## Release

Signing comes from `keystore.properties` locally or `RELEASE_*` variables in CI (see
`keystore.properties.example`). `tools/upload_key.sh <folder>` makes the upload key outside the repository
and sets the four `UPLOAD_*` signing secrets with the GitHub CLI, in one step for the owner. The full path to Google Play, including the owner's console steps,
is `docs/play-store/RELEASE.md`. `app/debug.keystore` is committed on purpose (debug only), so the
Drive OAuth client sees a stable SHA-1 (`docs/drive-setup.md`).

_Last checked: 17 December 2026._
