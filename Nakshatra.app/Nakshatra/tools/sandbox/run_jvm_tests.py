#!/usr/bin/env python3
"""Compile and run the plain-JVM tests without Gradle or the Android SDK.

Usage:  python3 tools/sandbox/run_jvm_tests.py [--gradle-home /opt/gradle]

Compiles, with the Kotlin compiler bundled inside a local Gradle distribution:
  * all of engine/src/main and engine/src/test
  * every app source/test file whose first line contains "pure-kotlin"
then runs the tests with JUnit 4 (JUnitCore) and writes sandbox-out/TEST-REPORT-sandbox.txt.

This exists because Claude's build sandbox cannot download the Android SDK or Maven
dependencies. CI runs the same tests (plus the Android ones) through Gradle.
"""
from __future__ import annotations

import argparse
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "sandbox-out"


def gradle_jars(gradle_home: Path) -> dict[str, Path]:
    lib = gradle_home / "lib"
    want = ["kotlin-compiler-embeddable", "kotlin-stdlib", "kotlin-script-runtime", "kotlin-reflect",
            "kotlin-daemon-embeddable", "trove4j", "kotlinx-coroutines-core-jvm", "annotations", "junit"]
    found = {}
    for name in want:
        matches = sorted(p for p in lib.glob(f"{name}-[0-9]*.jar"))
        if not matches:
            sys.exit(f"missing {name}-*.jar in {lib}")
        found[name] = matches[-1]
    hamcrest = sorted(lib.glob("hamcrest*.jar"))
    if hamcrest:
        found["hamcrest"] = hamcrest[-1]
    return found


def pure(path: Path) -> bool:
    first = path.read_text(encoding="utf-8").splitlines()[:1]
    return bool(first) and "pure-kotlin" in first[0]


def kotlinc(jars: dict[str, Path], sources: list[Path], dest: Path, classpath: list[Path]) -> None:
    dest.mkdir(parents=True, exist_ok=True)
    compiler_cp = ":".join(str(jars[k]) for k in
                           ["kotlin-compiler-embeddable", "kotlin-stdlib", "kotlin-script-runtime",
                            "kotlin-reflect", "kotlin-daemon-embeddable", "trove4j",
                            "kotlinx-coroutines-core-jvm", "annotations"])
    cmd = ["java", "-cp", compiler_cp, "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler",
           "-no-reflect", "-jvm-target", "17", "-d", str(dest),
           "-cp", ":".join(str(p) for p in classpath), *map(str, sources)]
    result = subprocess.run(cmd, capture_output=True, text=True)
    noise = ("Picked up", "warning: unable to find kotlin-")
    for line in (result.stdout + result.stderr).splitlines():
        if line.strip() and not line.startswith(noise):
            print(f"    {line}")
    if result.returncode != 0:
        sys.exit(f"kotlinc failed for {dest.name}")


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--gradle-home", default="/opt/gradle")
    args = ap.parse_args()
    jars = gradle_jars(Path(args.gradle_home))

    main_src = sorted((ROOT / "engine/src/main").rglob("*.kt")) + \
        sorted(p for p in (ROOT / "app/src/main").rglob("*.kt") if pure(p))
    test_src = sorted((ROOT / "engine/src/test").rglob("*.kt")) + \
        sorted(p for p in (ROOT / "app/src/test").rglob("*.kt") if pure(p))

    print(f"Compiling {len(main_src)} main files:")
    for p in main_src:
        print(f"  {p.relative_to(ROOT)}")
    kotlinc(jars, main_src, OUT / "main", [jars["kotlin-stdlib"]])

    print(f"Compiling {len(test_src)} test files:")
    for p in test_src:
        print(f"  {p.relative_to(ROOT)}")
    test_cp = [OUT / "main", jars["kotlin-stdlib"], jars["junit"]]
    kotlinc(jars, test_src, OUT / "test", test_cp)

    classes = []
    for p in test_src:
        text = p.read_text(encoding="utf-8")
        pkg = re.search(r"^package\s+([\w.]+)", text, re.M).group(1)
        classes += [f"{pkg}.{c}" for c in re.findall(r"^class\s+(\w+)", text, re.M)]

    run_cp = [OUT / "test", OUT / "main", jars["kotlin-stdlib"], jars["junit"]]
    if "hamcrest" in jars:
        run_cp.append(jars["hamcrest"])
    cmd = ["java", "-cp", ":".join(map(str, run_cp)), "org.junit.runner.JUnitCore", *classes]
    result = subprocess.run(cmd, capture_output=True, text=True)
    output = "\n".join(l for l in (result.stdout + result.stderr).splitlines() if not l.startswith("Picked up"))
    print(output)

    report = OUT / "TEST-REPORT-sandbox.txt"
    report.write_text(
        "Sandbox JVM test run (Kotlin compiler from local Gradle distribution, JUnit 4)\n"
        f"Test classes: {', '.join(classes)}\n\n{output}\n", encoding="utf-8")
    print(f"Report written to {report.relative_to(ROOT)}")
    return result.returncode


if __name__ == "__main__":
    sys.exit(main())
