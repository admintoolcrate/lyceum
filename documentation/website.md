# Website (lyceum.toolcrate.cc)

`docs/` is a Jekyll site served by GitHub Pages from `main` (Settings → Pages → Deploy from a
branch → `main`, `/docs`; domain in `docs/CNAME`). It is live only once the work is on `main`.

## Pages

| URL | Source | Holds |
|---|---|---|
| `/` | `index.html` | Journal page, phone slideshow, How it works, What it does, Privacy, Questions, The family |
| `/support/` | `support.html` | Optional donation (Ko-fi), other ways to help, a passage |
| `/privacy/` | `play-store/privacy-policy.md` | The privacy policy Play links to |
| `/delete-data/` | `delete-data.md` | How to delete your data, for Play's data-deletion requirement |
| `/404.html` | `404.html` | Not found |

Every page uses `_layouts/default.html` (the 64 px header bar with a hairline under it, footer, theme toggle). `sitemap.xml` comes from
`jekyll-sitemap`; `jekyll-redirect-from` is available for moved pages.

Excluded from the build (`exclude` in `_config.yml`): the Play drafting notes
(`RELEASE.md`, `data-safety.md`, `store-listing.md`), `drive-setup.md`, `stagira-intent.md`,
`family-look.md` and `screens/`.

## Config (`docs/_config.yml`)

`title`, `tagline`, `url`, `description`, `repo`, `footer_blurb`, `og_alt`, `credits` (quotation
sources), `kofi`, `cloth` and `foil` (kept, but no longer used: the sites are black and white), `theme_key` (remembers
light or dark), and `family` (name, URL, mark and one line for each ToolCrate app).

## Shared with the family

`assets/site.css`, `assets/site.js` and `_layouts/default.html` are identical in Stagira, Lyceum,
Telos, Kairos and Galene: they come from `admintoolcrate/toolcrate-family`, never edited here. The look and voice are `docs/family-look.md`.

## The passage section

The home page no longer has a "From the book" passage section; the owner asked for it to go.
The support page keeps its passage.

## The journal page

The opening is the family `journal-page` without its try-it field (removed at the owner's
request): the margin holds the app's name and the local date in mono, beside the headline,
one line and the Play button. It has no field, sends nothing and uses no browser storage;
the shared script skips the demo when its elements are absent. The site uses Mono and follows
the system theme unless the visitor has chosen one.

## The phone slideshow

Shows `play-store/screenshots/1-today.png` … `5-search.png` directly. Each `<figure class="slide">`
has `data-name` and `data-desc` (the caption under the phone) and an `alt` describing what that
image shows. When the screenshots are redrawn, check every caption and alt text; when the set
changes, add or drop a slide and its dot. A dark screenshot's figure gets the `dark` class.

## Keeping it true

When a change adds, removes or renames something a person would notice (feature, screen, setting,
what's stored or sent, supported Android versions, Play availability), update in the same change:
the home page (features, steps, FAQ, privacy panel), `README.md`, `play-store/store-listing.md`
and `play-store/privacy-policy.md` where they say the same thing. Passages on the site come only
from `quotes.json`, word for word, with the same attribution line. No streaks, no guilt copy, no
claims the app doesn't back up.

## Previewing

```bash
gem install jekyll jekyll-redirect-from jekyll-sitemap
```

```bash
cd docs && jekyll serve
```

Look at the home page in light, dark and at phone width (390 px), and check the console is clean.

The words on the home page, the footer blurb, the family lines and the store listing are the
approved ones in toolcrate-family's `design/copy.md` (section "Lyceum" and "The family row").
Change them there first.

_Last checked against the site: 16 December 2026._
