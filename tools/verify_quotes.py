#!/usr/bin/env python3
"""Checks every quotation in app/src/main/resources/quotes.json against the translation it cites.

For each passage it checks that
  * it reads as a whole sentence (docs/family-look.md, "Quotations"): it starts with a capital,
    ends with a full stop (or the source's own question mark), has no leading connective
    ("And", "For", "Hence", "This is why"…) and uses "…" only for words left out in the middle;
  * apart from exactly those changes, the text is the translator's, word for word (typographic
    quotes and runs of whitespace aside): each piece between cuts is found in order, close
    together, and the first may differ from the source only in the case of its first letter;
  * the cited place is right: the Stephanus section (Plato, e.g. "38a"), the book, chapter
    and Bekker page (Aristotle, e.g. "II.1, 1103b"), or the work's own parts as its "cite" lists
    them (Epictetus "I.2", Isocrates "14") in force where the passage starts;
  * a passage credited to a speaker (e.g. Socrates) is spoken by them in the dialogue;
  * the translation was first published in 1930 or earlier, so it is in the public domain in
    the US, and that year is the one the Perseus file itself gives for its edition (and, where only part of it is, the passage lies in that part); the digital text is
    the Perseus Digital Library edition (CC BY-SA 4.0).

Only the works agreed in docs/family-look.md belong in quotes.json; add a work there first.

    python3 tools/verify_quotes.py            # check everything
    python3 tools/verify_quotes.py --find WORK "words"   # search a work, to choose passages

Downloads the Perseus texts from GitHub.
"""
import json
import os
import re
import sys
import time
import urllib.error
import urllib.request
import xml.etree.ElementTree as ET
from pathlib import Path

QUOTES = Path(__file__).resolve().parent.parent / "app/src/main/resources/quotes.json"
TEI = "{http://www.tei-c.org/ns/1.0}"
XML_BASE = "{http://www.w3.org/XML/1998/namespace}base"
ROMAN = {"I": 1, "II": 2, "III": 3, "IV": 4, "V": 5, "VI": 6, "VII": 7, "VIII": 8, "IX": 9, "X": 10}
NUMERAL = {v: k for k, v in ROMAN.items()}


def parts_ref(work, st):
    """The citation of a work cited by its own parts: the levels in "cite" joined with dots, the
    first as a Roman numeral when "roman" is set (Epictetus I.2, Cicero On Duties I.20)."""
    levels = [st.get(level) for level in work["cite"]]
    if any(v is None for v in levels):
        return None
    if work.get("roman") and levels[0].isdigit():
        levels[0] = NUMERAL.get(int(levels[0]), levels[0])
    return ".".join(levels)
LATEST_YEAR = 1930


def norm(s):
    s = s.replace("’", "'").replace("‘", "'").replace("“", '"').replace("”", '"')
    return re.sub(r"\s+", " ", s)


def fetch(url):
    """The source text; kept in $VERIFY_QUOTES_CACHE, if set, so repeated runs download it once."""
    cache = os.environ.get("VERIFY_QUOTES_CACHE")
    path = Path(cache) / re.sub(r"[^A-Za-z0-9.]+", "_", url) if cache else None
    if path and path.exists():
        return path.read_bytes()
    for attempt in range(4):
        try:
            with urllib.request.urlopen(url) as response:
                data = response.read()
            break
        except urllib.error.HTTPError as e:
            if e.code != 429 or attempt == 3:
                raise
            time.sleep(5 * (attempt + 1))
    if path:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
    return data


def source_years(url):
    """The years in the TEI file's own account of the printed translation (its sourceDesc), so a
    work cannot claim the year of a different edition than the one Perseus transcribed."""
    root = ET.fromstring(fetch(url))
    desc = root.find(f".//{TEI}sourceDesc")
    if desc is None:
        return []
    return [int(m) for d in desc.iter(f"{TEI}date") for m in re.findall(r"\b(1[5-9]\d\d|20\d\d)\b", "".join(d.itertext()))]


def flatten(url):
    """The work as one string, with, for each character run, the place in force:
    book, chapter, Bekker page, Stephanus section and speaker."""
    root = ET.fromstring(fetch(url))
    state = {"book": None, "chapter": None, "page": None, "steph": None, "speaker": None}
    runs = []  # (start offset, state copy)
    text = []
    length = 0

    def emit(s):
        nonlocal length
        if not s:
            return
        runs.append((length, dict(state)))
        text.append(s)
        length += len(s)

    def walk(el):
        tag = el.tag.replace(TEI, "")
        saved = None
        if tag in ("note", "bibl", "head", "teiHeader"):
            emit_tail(el)
            return
        if tag == "milestone":
            if el.get("resp") == "Bekker" and el.get("unit") == "page":
                state["page"] = el.get("n")
            if el.get("resp") == "Stephanus" and el.get("unit") == "section":
                state["steph"] = el.get("n")
        # Any other milestone (Cicero's chapters and sections) and every textpart div, by name, for
        # works cited by their own parts ("refs": "parts").
        if tag == "milestone" and el.get("unit") and el.get("resp") not in ("Bekker", "Stephanus"):
            state["ms:" + el.get("unit")] = el.get("n")
        if tag == "div" and el.get("type") == "textpart" and el.get("subtype"):
            state["div:" + el.get("subtype")] = el.get("n")
        if tag == "div" and el.get("subtype") == "book":
            state["book"] = el.get("n")
        # Chapters: "chapter" divs in the Rhetoric; in the Ethics, "section" divs directly inside a
        # book (their base names only the book, e.g. ":8"). Sections inside a chapter (base ":1.11")
        # are smaller units and leave the chapter alone. Plato is cited by Stephanus section instead.
        if tag == "div" and el.get("subtype") == "chapter":
            state["chapter"] = el.get("n")
        if tag == "div" and el.get("subtype") == "section" and re.search(r":\d+$", el.get(XML_BASE) or ""):
            state["chapter"] = el.get("n")
        # Dialogues mark speech as <said who="#Socrates">; the innermost one speaks. Speech with no
        # name ("?") is someone's quoted words (Xenophon's, Epictetus's interlocutors) and can't be
        # credited to anyone.
        if tag == "said":
            saved = state["speaker"]
            state["speaker"] = el.get("who").lstrip("#") if el.get("who") else "?"
        emit(el.text)
        for child in el:
            walk(child)
        if tag == "said":
            state["speaker"] = saved
        emit_tail(el)

    def emit_tail(el):
        emit(el.tail)

    body = root.find(f".//{TEI}body")
    walk(body)
    raw = "".join(text)
    # Map raw offsets to normalised offsets.
    out = []
    norm_runs = []
    pos = 0
    for i, (start, st) in enumerate(runs):
        end = runs[i + 1][0] if i + 1 < len(runs) else len(raw)
        piece = raw[start:end]
        norm_runs.append((pos, st))
        out.append(piece)
        pos += len(piece)
    # Collapse whitespace while keeping the map: do it piecewise.
    joined = ""
    mapped = []
    for (start, st), piece in zip(norm_runs, out):
        piece_n = norm(piece)
        if joined.endswith(" ") and piece_n.startswith(" "):
            piece_n = piece_n[1:]
        mapped.append((len(joined), st))
        joined += piece_n
    return joined, mapped


# Words that point back to text the reader can't see; a passage must not start with one.
CONNECTIVES = ("and", "for", "hence", "similarly", "thus", "therefore", "also", "so", "still", "however",
               "yet", "further", "moreover", "but", "then", "that", "this is why")
MAX_GAP = 400  # characters a "…" may leave out


def sentence_problems(raw):
    """The family's whole-sentence rules (docs/family-look.md)."""
    t = norm(raw).strip()
    problems = []
    if t.startswith("…") or t.endswith("…"):
        problems.append('"…" only in the middle, never at the start or end')
    if not t[:1].isupper():
        problems.append("should start with a capital")
    if t[-1:] not in (".", "?", "!"):
        problems.append("should end with a full stop")
    first = re.match(r"[A-Za-z']+(?: is why)?", t)
    if first and first.group().lower() in CONNECTIVES:
        problems.append(f'starts with the connective "{first.group()}"; leave it off')
    if t[:1] in "\"'" or t[-1:] in "\"'":
        problems.append("stored without its inverted commas; the app adds them")
    return problems


def locate(joined, text):
    """Where the passage starts and ends in the source, allowing only the whole-sentence edits:
    a capitalised first letter, an early full stop, and "…" for words left out in the middle.
    Returns (-1, -1) if it isn't there."""
    body = text
    question = body.endswith("?")
    if body[-1:] in (".", "!"):
        body = body[:-1]
    pieces = [p.strip() for p in body.split("…")]
    if any(not p for p in pieces):
        return -1, -1
    first = pieces[0]
    # The first letter may be capitalised; a first word set in capitals ("EVERY habit", the opening
    # of a chapter) may be given in ordinary case.
    head, _, tail = first.partition(" ")
    shouted = head.upper() + (" " + tail if tail else "")
    for candidate in (first, first[:1].lower() + first[1:], shouted):
        start = 0
        while True:
            at = joined.find(candidate, start)
            if at < 0:
                break
            start = at + 1
            # Must begin at a word boundary, not inside a word.
            if at > 0 and joined[at - 1].isalnum():
                continue
            pos = at + len(candidate)
            ok = True
            for piece in pieces[1:]:
                nxt = joined.find(piece, pos)
                if nxt < 0 or nxt - pos > MAX_GAP:
                    ok = False
                    break
                pos = nxt + len(piece)
            # An early full stop may only end it where a word ends.
            if ok and pos < len(joined) and joined[pos].isalnum():
                ok = False
            if ok and question and not joined[pos - 1:pos] == "?":
                ok = False
            if ok:
                return at, pos
    return -1, -1


def place_at(mapped, offset):
    found = mapped[0][1]
    for start, st in mapped:
        if start > offset:
            break
        found = st
    return found


def main():
    data = json.loads(QUOTES.read_text(encoding="utf-8"))
    works = data["works"]
    cache = {}

    def text_of(key):
        if key not in cache:
            cache[key] = flatten(works[key]["source"])
        return cache[key]

    if len(sys.argv) >= 4 and sys.argv[1] == "--find":
        joined, mapped = text_of(sys.argv[2])
        needle = norm(sys.argv[3])
        for m in re.finditer(re.escape(needle), joined, re.IGNORECASE):
            st = place_at(mapped, m.start())
            where = parts_ref(works[sys.argv[2]], st) if works[sys.argv[2]]["refs"] == "parts" else \
                f"{st['book']}.{st['chapter']} {st['page'] or ''}{st['steph'] or ''}"
            print(f"[{where} {st['speaker'] or ''}] "
                  f"{joined[max(0, m.start() - 300):m.end() + 300]}\n")
        return

    failures = 0
    for key, work in works.items():
        if work["year"] > LATEST_YEAR:
            failures += 1
            print(f"FAIL  {key}: translation published {work['year']}, after {LATEST_YEAR}")
            continue
        years = source_years(work["source"])
        # A later reprint is fine; the year claimed must be the file's own edition, unless the work
        # is limited to an earlier volume (Republic I-V, 1930, in a file dated by its 1935 volume).
        if work["year"] not in years and "maxStephanus" not in work:
            failures += 1
            print(f"FAIL  {key}: the source file's edition is dated {years or 'nowhere'}, not {work['year']}")
    for q in data["quotes"]:
        work = works.get(q["work"])
        label = f"{q['work']} {q['ref']}"
        if work is None:
            failures += 1
            print(f"FAIL  {label}: unknown work")
            continue
        joined, mapped = text_of(q["work"])
        problems = sentence_problems(q["text"])
        at, end = locate(joined, norm(q["text"]).strip())
        if at < 0:
            failures += 1
            print(f"FAIL  {label}: not found word for word: {norm(q['text'])[:70]}")
            continue
        names = work.get("speakerNames", {})

        def voice(i):
            v = place_at(mapped, i)["speaker"]
            v = names.get(v, v) or work.get("speaker")
            return work["speaker"] if v == "?" and work.get("speaker") else v
        speakers = {voice(i) for i in (at, max(at, end - 1))}
        if len(speakers) > 1:
            problems.append(f"spans more than one speaker: {speakers}")
        text = norm(q["text"])
        st = place_at(mapped, at)
        if work["refs"] == "stephanus":
            if st["steph"] != q["ref"]:
                problems.append(f"starts at {st['steph']}, not {q['ref']}")
            # Only part of some translations is public domain (Shorey's Republic I-V, to 480).
            limit = work.get("maxStephanus")
            if limit and int(re.match(r"\d+", q["ref"]).group()) > limit:
                problems.append(f"beyond Stephanus {limit}, the public-domain part of this translation")
        elif work["refs"] == "parts":
            at_ref = parts_ref(work, st)
            if at_ref != q["ref"]:
                problems.append(f"starts at {at_ref}, not {q['ref']}")
            # Only part of some works is in the voice credited (Epicurus's letters and Principal
            # Doctrines in Diogenes Laertius).
            spans = work.get("onlySections")
            if spans:
                last = st.get(work["cite"][-1]) or ""
                if not any(st.get(work["cite"][0]) == book and last.isdigit() and lo <= int(last) <= hi
                           for book, lo, hi in spans):
                    problems.append(f"outside {work.get('speaker')}'s own words")
        else:
            book, rest = q["ref"].split(".", 1)
            chapter, page = rest.split(", ")
            if (st["book"], st["chapter"], st["page"]) != (str(ROMAN[book]), chapter, page):
                problems.append(f"starts at {st['book']}.{st['chapter']}, {st['page']}")
        speaker = q.get("speaker")
        # A work given by one voice throughout (the Apology is Socrates' speech) names it.
        actual = names.get(st["speaker"], st["speaker"]) or work.get("speaker")
        # In a work given by one voice (the Apology), words it quotes without a name are that voice's.
        if actual == "?" and work.get("speaker"):
            actual = work["speaker"]
        if actual == "?":
            problems.append("inside quoted speech with no named speaker")
        if speaker and (actual or "") != speaker:
            problems.append(f"spoken by {st['speaker']!r}, not {speaker!r}")
        if len(q["text"]) > 260:
            problems.append(f"too long for the sheet ({len(q['text'])} characters)")
        if problems:
            failures += 1
            print(f"FAIL  {label}: " + "; ".join(problems))
        else:
            print(f"ok    {label:22} {(speaker or ''):9} {text[:55]}")
    print(f"{len(data['quotes']) - failures}/{len(data['quotes'])} verified")
    sys.exit(1 if failures or not data["quotes"] else 0)


if __name__ == "__main__":
    main()
