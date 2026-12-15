# Data

Everything is on the phone. Android's own cloud backup and device transfer are off for the journal
(`res/xml/data_extraction_rules.xml`); the only copy that leaves is the person's own export or the
optional sealed Drive backup.

## Database (`data/db`, Room, version 1)

| Table | Columns | Notes |
|---|---|---|
| `entries` | `id`, `date` (epoch day, **unique**), `prompt`, `body`, `mood` (1 Heavy … 5 Bright, nullable), `learned`, `goalId`, `goalTitle`, `createdAt`, `updatedAt` (epoch ms) | One page per calendar day; the prompt is stored as it read that day |
| `entries_fts` | `body`, `learned` | FTS4 over `entries`, kept in step by Room |
| `tags` | `id`, `name` (unique, NOCASE) | |
| `entry_tags` | `entryId`, `tagId` | Cascades on delete of either side |
| `prompts` | `id`, `text`, `position`, `enabled`, `builtIn` | Twelve built-in prompts seeded on first run |

The schema is exported to `app/schemas/` and committed. Every schema change bumps the version and
adds a real `Migration` with a test in `MigrationTest`. Never `fallbackToDestructiveMigration`.

## Drafts (`data/drafts/DraftStore.kt`)

An unsaved page, one JSON file per day in the app's no-backup folder (`noBackupFilesDir/drafts/<date>.json`,
written whole through a temporary file): `body`, `learned`, `mood` (1–5), `tags`, `goalId`, `goalTitle`.
The store flushes the temporary file before atomically replacing the previous draft. If a
write fails, the editor retries once after 400 ms if the same changes are still pending.
Later edits can still be written. Opening a day removes any interrupted temporary copy.
Saving or choosing "Leave" clears both files for that day. Drafts are never exported or backed up.

## Settings (`data/settings/SettingsStore.kt`, DataStore Preferences)

`theme`, `cover_at_start`, `widget_transparency`, `reminder_on`, `reminder_minute` (minutes after
midnight), `lock_on`, `biometric_on`, `lock_after`, `hide_recents`, `hide_widget`, `pin_record`,
`pin_fails`, `pin_last_fail`, `backup_mode`, `last_backup`, `backup_note`, `stagira_on`. Defaults
are in [features.md](features.md).

## Export format (`backup/JournalCodec.kt`)

Plain JSON, versioned. Version 1:

```json
{ "format": "lyceum", "version": 1, "exportedAt": 0,
  "entries": [ { "date": "2026-03-10", "prompt": "…", "body": "…", "mood": "Good", "learned": "…",
                 "tags": ["walk"], "goal": { "id": "…", "title": "…" }, "createdAt": 0, "updatedAt": 0 } ],
  "prompts": [ { "text": "…", "enabled": true, "builtIn": true } ] }
```

Unknown keys are ignored. A new version must keep reading every older one, with a test in
`JournalCodecTest`.

## Merging (`domain/MergePolicy.kt`)

Import and restore go day by day: a day only in the file is added; a day in both keeps the page
with the newer `updatedAt`, tags and all; identical pages are left alone. Nothing on the phone is
ever deleted. The pages are written in one transaction, so an import or restore that fails
part-way changes nothing. A picked file over 128 MB is refused before it is read
(`backup/DocumentIo.kt`).

## Sealed Drive backup (`backup/Envelope.kt`, `backup/KeyVault.kt`, `backup/drive`)

- The export JSON, sealed with AES-256-GCM under a key from the person's passphrase
  (PBKDF2-HMAC-SHA256, 210,000 iterations, 16-byte random salt, 8 characters minimum). The file
  records `format: "lyceum-sealed"`, `version`, cipher, KDF, iterations, salt, IV and data; files
  with iteration counts outside 10,000–5,000,000 are refused as damaged.
- The derived key (not the passphrase) is kept on the phone wrapped by an Android Keystore key
  (`lyceum-backup-wrap`), so weekly backups run without asking.
- One file in Drive's hidden `appDataFolder`, scope `drive.appdata`. Weekly runs need Wi-Fi
  (unmetered) and battery not low. Setup of the OAuth client: `docs/drive-setup.md`.

## PIN record (`security/PinHasher.kt`)

Only a salted PBKDF2-SHA256 hash: `v1:iterations:salt:hash` (Base64), 120,000 iterations, compared
in constant time. Back-off rule in `domain/PinRules.kt`.

_Last checked against the code: 15 December 2026._
