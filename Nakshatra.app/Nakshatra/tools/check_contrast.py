#!/usr/bin/env python3
"""Check WCAG 2.1 contrast of every text-on-colour pair in the Compose colour schemes.

Usage:  python3 tools/check_contrast.py

Parses app/src/main/kotlin/.../ui/theme/Color.kt, pairs each role with its on-role
(primary/onPrimary, surface/onSurface, ...) in both light and dark schemes, and requires at
least 4.5:1 (WCAG AA for normal text).
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
COLOR_KT = ROOT / "app/src/main/kotlin/com/rasijyothi/app/ui/theme/Color.kt"
MIN_RATIO = 4.5
PAIRS = [("primary", "onPrimary"), ("primaryContainer", "onPrimaryContainer"),
         ("secondary", "onSecondary"), ("secondaryContainer", "onSecondaryContainer"),
         ("tertiary", "onTertiary"), ("tertiaryContainer", "onTertiaryContainer"),
         ("background", "onBackground"), ("surface", "onSurface"),
         ("surfaceVariant", "onSurfaceVariant"), ("surfaceContainerLow", "onSurface"),
         ("surfaceContainerHighest", "onSurface"),
         # Text drawn in a role colour directly on the surface (titles, labels):
         ("surface", "primary"), ("surface", "tertiary"), ("surfaceContainerLow", "primary"),
         ("surfaceContainerLow", "tertiary"), ("surface", "onSurfaceVariant")]


def luminance(argb: int) -> float:
    def channel(c: int) -> float:
        s = c / 255
        return s / 12.92 if s <= 0.03928 else ((s + 0.055) / 1.055) ** 2.4
    r, g, b = (argb >> 16) & 255, (argb >> 8) & 255, argb & 255
    return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)


def ratio(a: int, b: int) -> float:
    la, lb = sorted((luminance(a), luminance(b)), reverse=True)
    return (la + 0.05) / (lb + 0.05)


def main() -> int:
    text = COLOR_KT.read_text(encoding="utf-8")
    failures = 0
    for scheme in ("LightColors", "DarkColors"):
        block = re.search(scheme + r" = \w+ColorScheme\((.*?)\n\)", text, re.S).group(1)
        colors = {k: int(v, 16) for k, v in re.findall(r"(\w+) = Color\(0x([0-9A-Fa-f]{8})\)", block)}
        print(f"{scheme}:")
        for bg, fg in PAIRS:
            r = ratio(colors[bg], colors[fg])
            ok = r >= MIN_RATIO
            failures += not ok
            print(f"  {'ok  ' if ok else 'FAIL'} {fg:>20} on {bg:<24} {r:5.2f}:1")
    if failures:
        print(f"FAILED: {failures} pair(s) below {MIN_RATIO}:1")
        return 1
    print(f"OK: all pairs at least {MIN_RATIO}:1")
    return 0


if __name__ == "__main__":
    sys.exit(main())
