# Quotations

After a page is saved, Lyceum shows one short passage. The site may quote the same passages.

## Where they live

`app/src/main/resources/quotes.json`: a `works` map and a `quotes` list. Loaded by
`quotes/Quotes.kt`. Today: **517 passages** from 40 works.

| Key | Work | Translator (year) | Passages |
|---|---|---|---|
| `ne` | Aristotle, *Nicomachean Ethics* | H. Rackham (1926) | 81 |
| `rhetoric` | Aristotle, *Rhetoric* | J. H. Freese (1926) | 13 |
| `apology` | Plato, *Apology* | H. N. Fowler (1914) | 4 |
| `phaedrus` | Plato, *Phaedrus* | H. N. Fowler (1914) | 4 |
| `republic` | Plato, *Republic* (books I–V only) | P. Shorey (1930) | 3 |
| `crito` | Plato, *Crito* | H. N. Fowler (1914) | 4 |
| `theaetetus` | Plato, *Theaetetus* | H. N. Fowler (1921) | 2 |
| `gorgias` | Plato, *Gorgias* | W. R. M. Lamb (1925) | 5 |
| `laws` | Plato, *Laws* | R. G. Bury (1926) | 7 |
| `philebus` | Plato, *Philebus* | H. N. Fowler (1925) | 1 |
| `symposium` | Plato, *Symposium* | W. R. M. Lamb (1925) | 1 |
| `laches` | Plato, *Laches* | W. R. M. Lamb (1924) | 1 |
| `euthydemus` | Plato, *Euthydemus* | W. R. M. Lamb (1924) | 1 |
| `discourses` | Epictetus, *Discourses* | G. Long (1890) | 101 |
| `enchiridion` | Epictetus, *Enchiridion* | G. Long (1890) | 31 |
| `memorabilia` | Xenophon, *Memorabilia* | E. C. Marchant (1923) | 4 |
| `lives` | Diogenes Laertius, *Lives of Eminent Philosophers* | R. D. Hicks (1925) | 19 |
| `duties` | Cicero, *On Duties* | W. Miller (1913) | 34 |
| `oldage` | Cicero, *On Old Age* | W. A. Falconer (1923) | 17 |
| `friendship` | Cicero, *On Friendship* | W. A. Falconer (1923) | 20 |
| `children` | Plutarch, *The Education of Children* | F. C. Babbitt (1927) | 21 |
| `listening` | Plutarch, *On Listening to Lectures* | F. C. Babbitt (1927) | 2 |
| `flatterer` | Plutarch, *How to Tell a Flatterer from a Friend* | F. C. Babbitt (1927) | 10 |
| `progress` | Plutarch, *On Progress in Virtue* | F. C. Babbitt (1927) | 1 |
| `enemies` | Plutarch, *How to Profit by One's Enemies* | F. C. Babbitt (1928) | 1 |
| `manyfriends` | Plutarch, *On Having Many Friends* | F. C. Babbitt (1928) | 1 |
| `virtuevice` | Plutarch, *Virtue and Vice* | F. C. Babbitt (1928) | 4 |
| `apollonius` | Plutarch, *A Letter of Condolence to Apollonius* | F. C. Babbitt (1928) | 19 |
| `keepingwell` | Plutarch, *Advice About Keeping Well* | F. C. Babbitt (1928) | 3 |
| `demonicus` | Isocrates, *To Demonicus* | G. Norlin (1928) | 49 |
| `nicocles` | Isocrates, *To Nicocles* | G. Norlin (1928) | 15 |
| `poetry` | Plutarch, *How the Young Man Should Study Poetry* | F. C. Babbitt (1927) | 1 |
| `anger` | Plutarch, *On the Cure of Anger* | W. Dillingham, rev. W. W. Goodwin (1874) | 2 |
| `tranquillity` | Plutarch, *On the Tranquillity of the Mind* | M. Morgan, rev. W. W. Goodwin (1874) | 8 |
| `brotherly` | Plutarch, *On Brotherly Love* | J. Thomson, rev. W. W. Goodwin (1874) | 2 |
| `talkativeness` | Plutarch, *On Talkativeness* | J. Philips, rev. W. W. Goodwin (1874) | 1 |
| `cyprians` | Isocrates, *Nicocles or the Cyprians* | G. Norlin (1928) | 9 |
| `antidosis` | Isocrates, *Antidosis* | G. Norlin (1928) | 1 |
| `agesilaus` | Xenophon, *Agesilaus* | E. C. Marchant (1925) | 13 |
| `cyropaedia` | Xenophon, *Cyropaedia* | W. Miller (1914) | 1 |

Texts are the Perseus Digital Library editions (CC BY-SA 4.0); credited in About, on the site
footer (`credits` in `docs/_config.yml`) and in `third_party/README.md`.

Each quote: `text`, `work`, `ref`, `theme`, and optionally `speaker`. The `ref` is the Bekker page
for Aristotle (`II.1, 1103b`), the Stephanus section for Plato (`38a`), and otherwise the work's own
parts as its `cite` lists them (`refs: "parts"`): book and chapter for Epictetus (`I.2`), section
for Isocrates and Plutarch (`14`), book and section for Cicero and Diogenes Laertius (`X.132`).
A work's `speakerNames` maps the TEI speaker ids to names; `onlySections` limits Diogenes Laertius
to Epicurus's own words (his letter to Menoeceus and the Principal Doctrines). In Xenophon only
the narration is used, since speech there carries no speaker.

## The rules (`docs/family-look.md`, "Quotations")

- Only the works agreed there. Add a work to the family file (in toolcrate-family, then sync) first.
- The translator's words, as a whole sentence: a capital first, a full stop last, no leading
  connective or "…"; "…" only for a cut in the middle.
- Shown in inverted commas with one attribution line:
  "Aristotle, Nicomachean Ethics II.1, 1103a, tr. H. Rackham" or
  "Socrates, in Plato's Apology 38a, tr. H. N. Fowler".
- Translations first published in 1930 or earlier only (the checker reads each file's own
  date; some Perseus Plutarch files are 1939 and are refused).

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

Passages by theme today: Friendship 99, Balance 78, Reflection 73, Practice 69, Endurance 64, Choice 60, Joy 39, Habit 35.

_Last checked against the code: 16 December 2026._
