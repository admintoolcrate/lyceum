# Third-party material

| What | Where in the app | Source | Licence |
|---|---|---|---|
| Inter (body typeface) | `app/src/main/res/font/inter.ttf` | [google/fonts](https://github.com/google/fonts/tree/main/ofl/inter), Copyright 2016 The Inter Project Authors | SIL Open Font License 1.1 (`inter-OFL.txt`) |
| Aristotle, *Nicomachean Ethics* (tr. H. Rackham, 1926) and *Rhetoric* (tr. J. H. Freese, 1926); Plato, *Apology*, *Crito*, *Phaedrus* (tr. H. N. Fowler, 1914), *Theaetetus* (tr. Fowler, 1921), *Gorgias* (tr. W. R. M. Lamb, 1925), *Laws* (tr. R. G. Bury, 1926) | passages in `app/src/main/resources/quotes.json` | [Perseus Digital Library](https://github.com/PerseusDL/canonical-greekLit) | Translations published 1930 or earlier (public domain in the US); Perseus digital text CC BY-SA 4.0 |
| EB Garamond (headings, prompts, quotations) | `app/src/main/res/font/eb_garamond_*.ttf` | [google/fonts](https://github.com/google/fonts/tree/main/ofl/ebgaramond), Copyright 2017 The EB Garamond Project Authors | SIL Open Font License 1.1 (`eb-garamond-OFL.txt`) |

The licences also ship inside the app under `assets/licenses/` and are shown in Settings → About.

Every passage is checked word for word, at the place it cites, by `tools/verify_quotes.py`, which
also refuses any translation published after 1930. Socrates wrote nothing; passages he speaks are
credited to Plato's dialogue, with Socrates named as the speaker.
