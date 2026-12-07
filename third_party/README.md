# Third-party material

| What | Where in the app | Source | Licence |
|---|---|---|---|
| Inter (body typeface) | `app/src/main/res/font/inter.ttf` | [google/fonts](https://github.com/google/fonts/tree/main/ofl/inter), Copyright 2016 The Inter Project Authors | SIL Open Font License 1.1 (`inter-OFL.txt`) |
| Aristotle, *Nicomachean Ethics* (tr. H. Rackham, 1926) and *Rhetoric* (tr. J. H. Freese, 1926); Plato, *Apology*, *Crito* and *Phaedrus* (tr. H. N. Fowler, 1914), *Theaetetus* (tr. Fowler, 1921), *Gorgias* (tr. W. R. M. Lamb, 1925), *Laws* (tr. R. G. Bury, 1926), *Republic* Books I–V (tr. P. Shorey, 1930) | passages in `app/src/main/resources/quotes.json` | [Perseus Digital Library](https://github.com/PerseusDL/canonical-greekLit) | Translations published 1930 or earlier (public domain in the US); Perseus digital text CC BY-SA 4.0 |
| EB Garamond (headings, prompts, quotations) | `app/src/main/res/font/eb_garamond_*.ttf` | [google/fonts](https://github.com/google/fonts/tree/main/ofl/ebgaramond), Copyright 2017 The EB Garamond Project Authors | SIL Open Font License 1.1 (`eb-garamond-OFL.txt`) |

The licences also ship inside the app under `assets/licenses/` and are shown in Settings → About.

Every passage is the translator's words, shown as a whole sentence (a leading connective left off,
the first word capitalised, an early full stop, "…" only for words left out in the middle), and is
checked at the place it cites by `tools/verify_quotes.py`, which
also refuses any translation published after 1930 (and Shorey's *Republic* beyond Book V). Only the
works agreed in `docs/family-look.md` are used. Socrates wrote nothing; he is quoted only as he
speaks in Plato's dialogues ("Socrates, in Plato's *Apology* 38a").
