#!/usr/bin/env python3
"""Fail if any UI string is missing, empty or malformed in any of the six languages.

Usage:  python3 tools/validate_translations.py

Checks app/src/main/res/values*/strings.xml:
  * every key in values/ (English) exists in ta, te, hi, ml, kn, and no locale has extra keys
  * no empty strings
  * format placeholders (%1$s, %2$d, ...) are identical in every language
  * no unescaped apostrophes (aapt2 rejects them)
  * a translated value identical to English is reported as a warning (likely untranslated)
  * each locale's text is mostly in its own script (catches strings pasted into the wrong file)

M4 extends this script to the rules/content files.
"""
from __future__ import annotations

import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "app" / "src" / "main" / "res"
LOCALES = {"ta": (0x0B80, 0x0BFF), "te": (0x0C00, 0x0C7F), "hi": (0x0900, 0x097F),
           "ml": (0x0D00, 0x0D7F), "kn": (0x0C80, 0x0CFF)}
PLACEHOLDER = re.compile(r"%(\d+\$)?[-#+ 0,(]*\d*(\.\d+)?[sdfx%]")
SAME_AS_ENGLISH_OK = {"about_fonts"}  # contains a licence name that stays in English by design


def load(path: Path) -> dict[str, str]:
    tree = ET.parse(path)
    out: dict[str, str] = {}
    for node in tree.getroot().findall("string"):
        if node.get("translatable") == "false":
            continue
        out[node.get("name")] = "".join(node.itertext())
    return out


def script_share(text: str, lo: int, hi: int) -> float:
    letters = [c for c in text if c.isalpha()]
    if not letters:
        return 1.0
    return sum(lo <= ord(c) <= hi for c in letters) / len(letters)


def main() -> int:
    errors: list[str] = []
    warnings: list[str] = []
    base = load(RES / "values" / "strings.xml")
    for key, value in base.items():
        if not value.strip():
            errors.append(f"en: '{key}' is empty")

    for loc, (lo, hi) in LOCALES.items():
        path = RES / f"values-{loc}" / "strings.xml"
        if not path.exists():
            errors.append(f"{loc}: missing file {path.relative_to(ROOT)}")
            continue
        tr = load(path)
        for key in sorted(set(base) - set(tr)):
            errors.append(f"{loc}: missing key '{key}'")
        for key in sorted(set(tr) - set(base)):
            errors.append(f"{loc}: extra key '{key}' not in values/strings.xml")
        for key in sorted(set(base) & set(tr)):
            value = tr[key]
            if not value.strip():
                errors.append(f"{loc}: '{key}' is empty")
                continue
            if sorted(PLACEHOLDER.findall(base[key])) != sorted(PLACEHOLDER.findall(value)):
                errors.append(f"{loc}: '{key}' placeholders differ from English")
            if value == base[key] and key not in SAME_AS_ENGLISH_OK:
                warnings.append(f"{loc}: '{key}' is identical to English")
            share = script_share(PLACEHOLDER.sub("", value), lo, hi)
            if share < 0.5 and key not in SAME_AS_ENGLISH_OK:
                warnings.append(f"{loc}: '{key}' is only {share:.0%} in the {loc} script")

    for path in sorted(RES.glob("values*/strings.xml")):
        raw = path.read_text(encoding="utf-8")
        for match in re.finditer(r"<string[^>]*>(.*?)</string>", raw, re.S):
            if re.search(r"(?<!\\)'", match.group(1)):
                errors.append(f"{path.parent.name}: unescaped apostrophe in: {match.group(1)[:40]}")

    print(f"Keys in English: {len(base)}; languages checked: en + {', '.join(LOCALES)}")
    for w in warnings:
        print(f"WARN  {w}")
    for e in errors:
        print(f"ERROR {e}")
    if errors:
        print(f"FAILED: {len(errors)} error(s)")
        return 1
    print(f"OK: all {len(base)} keys present and well-formed in 6 languages "
          f"({len(warnings)} warning(s))")
    return 0


if __name__ == "__main__":
    sys.exit(main())
