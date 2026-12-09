# Quotations

After a page is saved, Lyceum shows one short passage. The site may quote the same passages.

## Where they live

`app/src/main/resources/quotes.json`: a `works` map and a `quotes` list. Loaded by
`quotes/Quotes.kt`. Today: **43 passages**.

| Key | Work | Translator (year) | Passages |
|---|---|---|---|
| `ne` | Aristotle, *Nicomachean Ethics* | H. Rackham (1926) | 30 |
| `rhetoric` | Aristotle, *Rhetoric* | J. H. Freese (1926) | 3 |
| `apology` | Plato, *Apology* | H. N. Fowler (1914) | 3 |
| `crito` | Plato, *Crito* | H. N. Fowler (1914) | 2 |
| `phaedrus` | Plato, *Phaedrus* | H. N. Fowler (1914) | 1 |
| `theaetetus` | Plato, *Theaetetus* | H. N. Fowler (1921) | 1 |
| `gorgias` | Plato, *Gorgias* | W. R. M. Lamb (1925) | 1 |
| `laws` | Plato, *Laws* | R. G. Bury (1926) | 1 |
| `republic` | Plato, *Republic*, books I–V only | P. Shorey (1930) | 1 |

Texts are the Perseus Digital Library editions (CC BY-SA 4.0); credited in About, on the site
footer (`credits` in `docs/_config.yml`) and in `third_party/README.md`.

Each quote: `text`, `work`, `ref` (Bekker page for Aristotle, e.g. `II.1, 1103b`; Stephanus
section for Plato, e.g. `38a`), `theme`, and optionally `speaker`.

## The rules (`docs/family-look.md`, "Quotations")

- Only the works agreed there. Add a work to the family file (in all five repos) first.
- The translator's words, as a whole sentence: a capital first, a full stop last, no leading
  connective or "…"; "…" only for a cut in the middle.
- Shown in inverted commas with one attribution line:
  "Aristotle, Nicomachean Ethics II.1, 1103a, tr. H. Rackham" or
  "Socrates, in Plato's Apology 38a, tr. H. N. Fowler".
- Translations first published in 1930 or earlier only.

## Checking

`python3 tools/verify_quotes.py` downloads the Perseus texts and checks every passage word for word
at its cited place and speaker, allowing only the edits above. CI runs it on every push. Find
candidates with `python3 tools/verify_quotes.py --find WORK "words"`. Never add a passage it can't
verify.

## Choosing one (`domain/QuoteChooser.kt`)

Themes: Reflection, Habit, Endurance, Balance, Practice, Joy, Choice, Friendship.

1. Mood Heavy or Low → Endurance.
2. Otherwise the first theme whose keywords appear in the page, learned line or tags (Balance,
   Endurance, Choice, Practice, Joy, Friendship, Habit, in that order).
3. Otherwise: a learned line → Practice; mood Good or Bright → Joy; else Reflection.

Within the theme the pick follows the date, so the same day always shows the same passage.

Passages by theme today: Practice 7, Choice 7, Habit 6, Endurance 5, Balance 5, Joy 5,
Reflection 5, Friendship 3.

_Last checked against the code: 9 December 2026._
