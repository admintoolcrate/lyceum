#!/usr/bin/env python3
"""Checks every quotation in app/src/main/resources/quotes.json against the translation it cites.

For each passage it checks that
  * the text appears word for word in the cited work (typographic quotes and runs of
    whitespace aside; a leading or trailing "…" marks where a sentence is entered or left);
  * the cited place is right: the Stephanus section (Plato, e.g. "38a") or the book, chapter
    and Bekker page (Aristotle, e.g. "II.1, 1103b") in force where the passage starts;
  * a passage credited to a speaker (e.g. Socrates) is spoken by them in the dialogue;
  * the translation was first published in 1930 or earlier, so it is in the public domain in
    the US (and, where only part of it is, the passage lies in that part); the digital text is
    the Perseus Digital Library edition (CC BY-SA 4.0).

Only the works agreed in docs/family-look.md belong in quotes.json; add a work there first.

    python3 tools/verify_quotes.py            # check everything
    python3 tools/verify_quotes.py --find WORK "words"   # search a work, to choose passages

Downloads the Perseus texts from GitHub.
"""
import json
import re
import sys
import urllib.request
import xml.etree.ElementTree as ET
from pathlib import Path

QUOTES = Path(__file__).resolve().parent.parent / "app/src/main/resources/quotes.json"
TEI = "{http://www.tei-c.org/ns/1.0}"
XML_BASE = "{http://www.w3.org/XML/1998/namespace}base"
ROMAN = {"I": 1, "II": 2, "III": 3, "IV": 4, "V": 5, "VI": 6, "VII": 7, "VIII": 8, "IX": 9, "X": 10}
LATEST_YEAR = 1930


def norm(s):
    s = s.replace("’", "'").replace("‘", "'").replace("“", '"').replace("”", '"')
    return re.sub(r"\s+", " ", s)


def flatten(url):
    """The work as one string, with, for each character run, the place in force:
    book, chapter, Bekker page, Stephanus section and speaker."""
    with urllib.request.urlopen(url) as response:
        root = ET.fromstring(response.read())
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
        if tag == "div" and el.get("subtype") == "book":
            state["book"] = el.get("n")
        # Chapters: "chapter" divs in the Rhetoric; in the Ethics, "section" divs directly inside a
        # book (their base names only the book, e.g. ":8"). Sections inside a chapter (base ":1.11")
        # are smaller units and leave the chapter alone. Plato is cited by Stephanus section instead.
        if tag == "div" and el.get("subtype") == "chapter":
            state["chapter"] = el.get("n")
        if tag == "div" and el.get("subtype") == "section" and re.search(r":\d+$", el.get(XML_BASE) or ""):
            state["chapter"] = el.get("n")
        # Dialogues mark speech as <said who="#Socrates">; the innermost one speaks.
        if tag == "said" and el.get("who"):
            saved = state["speaker"]
            state["speaker"] = el.get("who").lstrip("#")
        emit(el.text)
        for child in el:
            walk(child)
        if tag == "said" and el.get("who"):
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
            print(f"[{st['book']}.{st['chapter']} {st['page'] or ''}{st['steph'] or ''} {st['speaker'] or ''}] "
                  f"{joined[max(0, m.start() - 300):m.end() + 300]}\n")
        return

    failures = 0
    for key, work in works.items():
        if work["year"] > LATEST_YEAR:
            failures += 1
            print(f"FAIL  {key}: translation published {work['year']}, after {LATEST_YEAR}")
    for q in data["quotes"]:
        work = works.get(q["work"])
        label = f"{q['work']} {q['ref']}"
        if work is None:
            failures += 1
            print(f"FAIL  {label}: unknown work")
            continue
        joined, mapped = text_of(q["work"])
        text = norm(q["text"]).strip().strip("…").strip()
        at = joined.find(text)
        if at < 0:
            failures += 1
            print(f"FAIL  {label}: not found word for word: {text[:70]}")
            continue
        st = place_at(mapped, at)
        problems = []
        if work["refs"] == "stephanus":
            if st["steph"] != q["ref"]:
                problems.append(f"starts at {st['steph']}, not {q['ref']}")
            # Only part of some translations is public domain (Shorey's Republic I-V, to 480).
            limit = work.get("maxStephanus")
            if limit and int(re.match(r"\d+", q["ref"]).group()) > limit:
                problems.append(f"beyond Stephanus {limit}, the public-domain part of this translation")
        else:
            book, rest = q["ref"].split(".", 1)
            chapter, page = rest.split(", ")
            if (st["book"], st["chapter"], st["page"]) != (str(ROMAN[book]), chapter, page):
                problems.append(f"starts at {st['book']}.{st['chapter']}, {st['page']}")
        speaker = q.get("speaker")
        # A work given by one voice throughout (the Apology is Socrates' speech) names it.
        actual = st["speaker"] or work.get("speaker")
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
