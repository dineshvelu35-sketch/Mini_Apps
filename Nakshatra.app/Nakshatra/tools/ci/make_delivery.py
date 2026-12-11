#!/usr/bin/env python3
"""Assemble the delivery/ folder after a successful CI build.

Usage:  python3 tools/ci/make_delivery.py <aapt2-badging.txt>

delivery/
  Nakshatra-<version>-debug.apk   the APK
  README.txt                      how to install, what this build contains
  BUILD-INFO.txt                  commit, run, toolchain, SDK levels, APK facts, fonts
  TEST-REPORT.txt                 per-suite totals parsed from JUnit XML results
  SHA256SUMS.txt                  checksums of every file above
Uses only the Python standard library and environment variables GitHub Actions sets.
"""
from __future__ import annotations

import datetime as dt
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import tomllib
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "delivery"
APK = ROOT / "app/build/outputs/apk/debug/app-debug.apk"


def sha256(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def test_report() -> str:
    lines, totals = [], [0, 0, 0, 0]
    for module in ("engine", "app"):
        for xml in sorted((ROOT / module / "build" / "test-results").rglob("TEST-*.xml")):
            s = ET.parse(xml).getroot()
            t, f, e, sk = (int(s.get(k, 0)) for k in ("tests", "failures", "errors", "skipped"))
            totals = [a + b for a, b in zip(totals, (t, f, e, sk))]
            lines.append(f"  [{module}] {s.get('name')}: {t} tests, {f} failures, {e} errors, "
                         f"{sk} skipped ({s.get('time')} s)")
            for case in s.findall("testcase"):
                status = "FAIL" if case.find("failure") is not None or case.find("error") is not None else "pass"
                lines.append(f"      {status}  {case.get('name')}")
    head = (f"Nakshatra unit tests (Gradle: :engine:test :app:testDebugUnitTest)\n"
            f"TOTAL: {totals[0]} tests, {totals[1]} failures, {totals[2]} errors, {totals[3]} skipped\n")
    return head + "\n".join(lines) + "\n"


def main(argv: list[str]) -> int:
    badging = Path(argv[0]).read_text(encoding="utf-8") if argv else ""
    if not APK.is_file() or APK.stat().st_size == 0:
        print("APK missing or empty")
        return 1
    OUT.mkdir(exist_ok=True)
    version = re.search(r"versionName='([^']*)'", badging)
    version_name = version.group(1) if version else "unknown"
    apk_name = f"Nakshatra-{version_name}-debug.apk"
    shutil.copy2(APK, OUT / apk_name)

    catalog = tomllib.loads((ROOT / "gradle/libs.versions.toml").read_text(encoding="utf-8"))["versions"]
    gradle_version = subprocess.run(["./gradlew", "--version", "-q"], cwd=ROOT, capture_output=True,
                                    text=True).stdout
    fonts = []
    lock = ROOT / "tools/fonts.lock.json"
    if lock.exists():
        for f in json.loads(lock.read_text(encoding="utf-8"))["fonts"]:
            fonts.append(f"  {f['file']}: {f['bytes']} bytes, sha256 {f['sha256']}\n    from {f['source']}")
    def pick(pattern: str) -> str:
        match = re.search(pattern, badging)
        return match.group(1) if match else "?"

    package = pick(r"package: name='([^']*)'")
    version_code = pick(r"versionCode='([^']*)'")
    min_sdk = pick(r"sdkVersion:'([^']*)'")
    target_sdk = pick(r"targetSdkVersion:'([^']*)'")
    perms = sorted(set(re.findall(r"uses-permission: name='([^']+)'", badging)))

    env = os.environ.get
    (OUT / "BUILD-INFO.txt").write_text(
        "Nakshatra build information\n"
        f"Built (UTC):      {dt.datetime.now(dt.timezone.utc):%Y-%m-%d %H:%M:%S}\n"
        f"Commit:           {env('GITHUB_SHA', 'local')}  ref {env('GITHUB_REF', '-')}\n"
        f"Workflow run:     #{env('GITHUB_RUN_NUMBER', '-')} (id {env('GITHUB_RUN_ID', '-')})\n"
        f"APK:              {apk_name}, {APK.stat().st_size} bytes, sha256 {sha256(APK)}\n"
        f"Package:          {package} versionName {version_name} versionCode {version_code}\n"
        f"minSdk/targetSdk: {min_sdk} / {target_sdk}\n"
        f"Permissions:      {', '.join(perms) or 'none'}\n"
        f"AGP {catalog['agp']}, Kotlin {catalog['kotlin']}, KSP {catalog['ksp']}, "
        f"Compose BOM {catalog['composeBom']}, Room {catalog['room']}\n"
        f"Signing:          debug key (not for Play Store upload)\n\n"
        f"Gradle:\n{gradle_version}\nFonts (SIL OFL 1.1):\n" + "\n".join(fonts) + "\n",
        encoding="utf-8")
    (OUT / "TEST-REPORT.txt").write_text(test_report(), encoding="utf-8")
    (OUT / "README.txt").write_text(
        "Nakshatra - debug build\n\n"
        f"Install: copy {apk_name} to an Android 8.0+ phone, open it, and allow\n"
        "'Install unknown apps' for the app you opened it with when Android asks.\n\n"
        "This is a development build (milestone status in PROGRESS.md of the source).\n"
        "It is signed with a throwaway debug key: uninstall it before installing a\n"
        "release build signed with a different key.\n\n"
        "Privacy: the app has no INTERNET permission (checked by CI on this exact APK).\n",
        encoding="utf-8")
    sums = [f"{sha256(p)}  {p.name}" for p in sorted(OUT.iterdir()) if p.name != "SHA256SUMS.txt"]
    (OUT / "SHA256SUMS.txt").write_text("\n".join(sums) + "\n", encoding="utf-8")
    print(f"delivery/ ready: {', '.join(sorted(p.name for p in OUT.iterdir()))}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
