# Lyceum documentation

How the app and its website work, for anyone changing them. The public website is `docs/`;
this folder is not published.

| Page | Covers |
|---|---|
| [features.md](features.md) | What a person sees: every screen, setting and default |
| [architecture.md](architecture.md) | Packages, navigation, state, dependency injection, where logic lives |
| [data.md](data.md) | The database, settings keys, the export format, the sealed Drive backup, merging, the PIN record |
| [quotations.md](quotations.md) | Where the passages come from, the rules they follow, how one is chosen |
| [website.md](website.md) | The site in `docs/`: pages, config, shared files, what must stay in step with the app |
| [build-and-release.md](build-and-release.md) | Building, tests, renders, store graphics, CI and Play |

Elsewhere: `STATUS.md` (where the work stands), `CLAUDE.md` (the rules for every change),
`docs/family-look.md` (the ToolCrate design language), `docs/drive-setup.md`,
`docs/stagira-intent.md`, `docs/play-store/RELEASE.md`.

## Keeping it current

These pages describe the code as it is, not plans. Update them in the same commit as the change
they describe:

- A feature, screen, setting or default changes: `features.md` (and the website, per `CLAUDE.md`).
- A package, route, or the way screens get their data changes: `architecture.md`.
- A table, column, settings key, export or backup format changes: `data.md`.
- Passages, themes, the chooser or `tools/verify_quotes.py` change: `quotations.md`.
- A site page, `_config.yml` key or shared site file changes: `website.md`.
- The build, CI, test commands or release steps change: `build-and-release.md`.

Each page ends with the date it was last checked against the code.
