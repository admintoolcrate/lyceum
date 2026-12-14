# Third-party material

| What | Where in the app | Source | Licence |
|---|---|---|---|
| Geist and Geist Mono (all text; figures and short metadata) | `app/src/main/res/font/geist.ttf`, `geist_mono.ttf` | the [`geist`](https://www.npmjs.com/package/geist) package (`Geist-Variable`, `GeistMono-Variable`), Copyright 2023 Vercel, in collaboration with basement.studio | SIL Open Font License 1.1 (`geist-OFL.txt`) |
| Aristotle, *Nicomachean Ethics* (tr. H. Rackham, 1926) and *Rhetoric* (tr. J. H. Freese, 1926); Plato, *Apology*, *Crito* and *Phaedrus* (tr. H. N. Fowler, 1914), *Theaetetus* (tr. Fowler, 1921), *Gorgias* (tr. W. R. M. Lamb, 1925), *Laws* (tr. R. G. Bury, 1926), *Republic* Books I–V (tr. P. Shorey, 1930) | passages in `app/src/main/resources/quotes.json` | [Perseus Digital Library](https://github.com/PerseusDL/canonical-greekLit) | Translations published 1930 or earlier (public domain in the US); Perseus digital text CC BY-SA 4.0 |

The licences also ship inside the app under `assets/licenses/` and are shown in Settings → About.

Every passage is the translator's words, shown as a whole sentence (a leading connective left off,
the first word capitalised, an early full stop, "…" only for words left out in the middle), and is
checked at the place it cites by `tools/verify_quotes.py`, which
also refuses any translation published after 1930 (and Shorey's *Republic* beyond Book V). Only the
works agreed in `docs/family-look.md` are used. Socrates wrote nothing; he is quoted only as he
speaks in Plato's dialogues ("Socrates, in Plato's *Apology* 38a").
