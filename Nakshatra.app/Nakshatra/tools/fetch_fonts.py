#!/usr/bin/env python3
"""Download the bundled Noto Sans fonts (SIL OFL 1.1) and their licence files.

Usage:  python3 tools/fetch_fonts.py [--force]

Writes:
  app/src/main/res/font/<res>.ttf          one variable TTF per script
  app/src/main/assets/licenses/<res>_OFL.txt
  tools/fonts.lock.json                    source URL, size and SHA-256 of every file

Needs network access to raw.githubusercontent.com (and api.github.com as a fallback).
Uses only the Python standard library. Exits non-zero with a clear message on failure.
"""
from __future__ import annotations

import hashlib
import json
import sys
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CONFIG = ROOT / "tools" / "fonts.json"
FONT_DIR = ROOT / "app" / "src" / "main" / "res" / "font"
LICENSE_DIR = ROOT / "app" / "src" / "main" / "assets" / "licenses"
LOCK = ROOT / "tools" / "fonts.lock.json"

TTF_MAGIC = (b"\x00\x01\x00\x00", b"true", b"OTTO")
MIN_FONT_BYTES = 20_000
UA = {"User-Agent": "nakshatra-fetch-fonts"}


def http_get(url: str, timeout: int = 60) -> bytes:
    req = urllib.request.Request(url, headers=UA)
    with urllib.request.urlopen(req, timeout=timeout) as resp:  # noqa: S310 (fixed https hosts)
        return resp.read()


def raw_url(repo: str, branch: str, directory: str, name: str) -> str:
    return f"https://raw.githubusercontent.com/{repo}/{branch}/{directory}/{urllib.parse.quote(name)}"


def is_font(data: bytes) -> bool:
    return len(data) >= MIN_FONT_BYTES and data[:4] in TTF_MAGIC


def discover_ttf(repo: str, branch: str, directory: str) -> str | None:
    """Fallback: list the directory with the GitHub contents API, return the upright TTF name."""
    url = f"https://api.github.com/repos/{repo}/contents/{directory}?ref={branch}"
    try:
        listing = json.loads(http_get(url))
    except (urllib.error.URLError, ValueError) as exc:
        print(f"    contents API failed: {exc}")
        return None
    names = [e["name"] for e in listing if e.get("name", "").endswith(".ttf")]
    upright = [n for n in names if "Italic" not in n]
    return sorted(upright)[0] if upright else None


def fetch_one(repo: str, branch: str, entry: dict, force: bool) -> dict:
    target = FONT_DIR / f"{entry['res']}.ttf"
    if target.exists() and not force and is_font(target.read_bytes()):
        data = target.read_bytes()
        print(f"  = {target.name} already present ({len(data)} bytes)")
        return {"res": entry["res"], "file": target.name, "source": "existing file",
                "bytes": len(data), "sha256": hashlib.sha256(data).hexdigest()}

    tried = []
    names = list(entry["candidates"])
    for attempt in range(2):
        for name in names:
            url = raw_url(repo, branch, entry["dir"], name)
            tried.append(url)
            try:
                data = http_get(url)
            except urllib.error.URLError as exc:
                print(f"    miss {url} ({exc})")
                continue
            if not is_font(data):
                print(f"    not a font: {url}")
                continue
            target.write_bytes(data)
            print(f"  + {target.name} <- {url} ({len(data)} bytes)")
            return {"res": entry["res"], "file": target.name, "source": url,
                    "bytes": len(data), "sha256": hashlib.sha256(data).hexdigest()}
        if attempt == 0:
            found = discover_ttf(repo, branch, entry["dir"])
            if not found or found in names:
                break
            names = [found]
    raise RuntimeError(f"could not download {entry['res']}; tried:\n    " + "\n    ".join(tried))


def fetch_license(repo: str, branch: str, entry: dict) -> None:
    target = LICENSE_DIR / f"{entry['res']}_OFL.txt"
    url = raw_url(repo, branch, entry["dir"], "OFL.txt")
    try:
        text = http_get(url)
    except urllib.error.URLError as exc:
        raise RuntimeError(f"licence download failed for {entry['res']}: {url} ({exc})") from exc
    if b"SIL OPEN FONT LICENSE" not in text.upper():
        raise RuntimeError(f"{url} does not look like the SIL Open Font License")
    target.write_bytes(text)
    print(f"  + {target.name}")


def main(argv: list[str]) -> int:
    force = "--force" in argv
    cfg = json.loads(CONFIG.read_text(encoding="utf-8"))
    FONT_DIR.mkdir(parents=True, exist_ok=True)
    LICENSE_DIR.mkdir(parents=True, exist_ok=True)

    results, errors = [], []
    for entry in cfg["fonts"]:
        print(f"* {entry['res']}")
        try:
            results.append(fetch_one(cfg["repo"], cfg["branch"], entry, force))
            fetch_license(cfg["repo"], cfg["branch"], entry)
        except RuntimeError as exc:
            errors.append(str(exc))
            print(f"  ! {exc}")

    LOCK.write_text(json.dumps({"fonts": results}, indent=2) + "\n", encoding="utf-8")
    if errors:
        print("\nFAILED. Add these files by hand (SIL OFL 1.1, from github.com/google/fonts):")
        for entry in cfg["fonts"]:
            print(f"  app/src/main/res/font/{entry['res']}.ttf   <- {entry['dir']}/{entry['candidates'][0]}")
        return 1
    print(f"\nOK: {len(results)} fonts in {FONT_DIR.relative_to(ROOT)}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
