# Lyceum specialist

Start with `CLAUDE.md`, `STATUS.md` and `documentation/`. Read the
[family working conventions](https://github.com/admintoolcrate/toolcrate-family/blob/main/CLAUDE.md)
and the lead instructions and approved identity and copy in `toolcrate-family`. Use `docs/family-look.md` for the
shared rules in this checkout. Treat the Android app and its website in `docs/` as one product.

Preserve the page and its margin. Android sources live under `app/src/main/java/cc/toolcrate/lyceum/`. Follow `ui/editor`, `ui/journal`, `ui/week` and the domain and data layers. Preserve private drafts and app-lock behavior, gentle copy, and verified quotation sources and attribution.

Run `./gradlew assembleDebug testDebugUnitTest` and follow the test and screenshot instructions in `CLAUDE.md`.
For visible changes, verify accessibility and responsive behavior where applicable. Use an
independent branch and open a PR against the current published branch. Leave shared files and
family Todoist coordination with the lead.

## First assignment

Implement the approved journal-page website opening. Check keyboard input, reduced motion and that the demo retains no writing after reload or close.
