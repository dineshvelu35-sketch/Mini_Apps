#!/usr/bin/env python3
"""Offline check of .github/workflows/android-build.yml against the Part 4 spec.

Usage:  python3 tools/check_workflow.py     (needs PyYAML; CI uses actionlint instead)

Checks: valid YAML; triggers push(main)/pull_request/workflow_dispatch; ubuntu-latest; every
`uses:` pinned to a version; no secrets; every `run:` block passes `bash -n`; the build job
contains the required steps in the required order.
"""
from __future__ import annotations

import subprocess
import sys
from pathlib import Path

import yaml

ROOT = Path(__file__).resolve().parent.parent
WF = ROOT / ".github/workflows/android-build.yml"
REQUIRED_ORDER = [
    "actions/checkout", "actions/setup-java", "android-actions/setup-android",
    "platforms;android-36", "gradle/actions/setup-gradle", "chmod +x gradlew", "./gradlew --version",
    ":engine:test :app:testDebugUnitTest", ":app:assembleDebug", "! -s", "aapt2",
    "check_permissions.py", "make_delivery.py", "Astrology-App-Delivery.zip", "git archive",
    "Astrology-App-APK", "Astrology-App-Source",
]


def main() -> int:
    errors = []
    text = WF.read_text(encoding="utf-8")
    doc = yaml.safe_load(text)
    on = doc.get(True) or doc.get("on")  # PyYAML parses the key `on` as boolean True
    if on.get("push", {}).get("branches") != ["main"] or "pull_request" not in on or "workflow_dispatch" not in on:
        errors.append("triggers must be push(main), pull_request, workflow_dispatch")
    if "secrets." in text:
        errors.append("workflow references secrets")

    steps_text = []
    for job_name, job in doc["jobs"].items():
        if job.get("runs-on") != "ubuntu-latest":
            errors.append(f"job {job_name} does not run on ubuntu-latest")
        for step in job["steps"]:
            uses = step.get("uses")
            if uses:
                ref = uses.split("@")[-1] if "@" in uses else ""
                if not ref or ref in ("main", "master", "latest"):
                    errors.append(f"{job_name}: action not pinned: {uses}")
            run = step.get("run")
            if run:
                check = subprocess.run(["bash", "-n"], input=run, capture_output=True, text=True)
                if check.returncode != 0:
                    errors.append(f"{job_name}/{step.get('name')}: bash syntax error: {check.stderr.strip()}")
            if job_name == "build":
                steps_text.append(" ".join(str(v) for v in (uses, run, step.get("with"))))

    position = 0
    for needle in REQUIRED_ORDER:
        hit = next((i for i, s in enumerate(steps_text) if i >= position and needle in s), None)
        if hit is None:
            errors.append(f"build job: required step '{needle}' missing or out of order")
        else:
            position = hit
    print(f"Jobs: {list(doc['jobs'])}; build steps: {len(doc['jobs']['build']['steps'])}")
    for e in errors:
        print(f"ERROR {e}")
    if errors:
        return 1
    print("OK: workflow is valid YAML, pinned, secret-free, shell-clean and follows the Part 4 order")
    return 0


if __name__ == "__main__":
    sys.exit(main())
