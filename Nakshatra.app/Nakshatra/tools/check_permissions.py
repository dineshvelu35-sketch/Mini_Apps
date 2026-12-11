#!/usr/bin/env python3
"""CI gate: fail if the built APK or merged manifest asks for INTERNET or any unexpected permission.

Usage:  python3 tools/check_permissions.py <aapt2-badging.txt> <app/build/intermediates>

Reads `aapt2 dump badging` output (the ground truth: what the APK really requests) and also
scans every merged AndroidManifest.xml under the intermediates folder.
Allowed: POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED, and the signature-level
<applicationId>.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION that androidx.core adds for its own
receivers (it grants nothing to other apps).
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

ALLOWED = {"android.permission.POST_NOTIFICATIONS", "android.permission.RECEIVE_BOOT_COMPLETED"}
ALLOWED_SUFFIX = ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
FORBIDDEN = "android.permission.INTERNET"


def main(argv: list[str]) -> int:
    if len(argv) != 2:
        print(__doc__)
        return 2
    badging = Path(argv[0]).read_text(encoding="utf-8")
    perms = sorted(set(re.findall(r"uses-permission: name='([^']+)'", badging)))
    print("APK requests:")
    for p in perms:
        print(f"  {p}")

    errors = []
    if FORBIDDEN in perms:
        errors.append(f"APK requests {FORBIDDEN}")
    for p in perms:
        if p not in ALLOWED and not p.endswith(ALLOWED_SUFFIX) and p != FORBIDDEN:
            errors.append(f"APK requests a permission outside the allowlist: {p}")

    merged = [m for m in Path(argv[1]).rglob("AndroidManifest.xml") if "merged" in str(m)]
    for manifest in merged:
        if FORBIDDEN in manifest.read_text(encoding="utf-8"):
            errors.append(f"{manifest} contains {FORBIDDEN}")
    print(f"Merged manifests scanned: {len(merged)}")

    for e in errors:
        print(f"::error::{e}")
    if errors:
        return 1
    print("OK: no INTERNET permission; only allowlisted permissions")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
