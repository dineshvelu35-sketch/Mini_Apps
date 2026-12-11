#!/usr/bin/env python3
"""Project consistency check (M1 acceptance): everything that is referenced must exist.

Usage:  python3 tools/check_structure.py [--allow-missing-fonts]

Checks
  1. Kotlin imports of project code resolve to a real top-level declaration.
  2. External imports come from a declared dependency (tools/known_imports.json lists every
     external symbol in use, with its artifact; new ones must be added deliberately).
  3. :engine and files marked "pure-kotlin" import no Android/AndroidX code.
  4. Every R.<type>.<name> in Kotlin and every @type/name in XML exists in res/.
  5. All XML files are well-formed; manifest classes exist; permissions are on the allowlist
     and android.permission.INTERNET is absent.
  6. Gradle version-catalog aliases used in build files exist; settings include :app, :engine.
  7. Kotlin files stay under 400 lines; workflow scripts it calls exist; Room schemas present.
--allow-missing-fonts: res/font/*.ttf listed in tools/fonts.json may be absent (CI fetches them).
"""
from __future__ import annotations

import json
import re
import sys
import tomllib
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
APP = ROOT / "app"
RES = APP / "src" / "main" / "res"
MANIFEST = APP / "src" / "main" / "AndroidManifest.xml"
APP_PACKAGE = "com.rasijyothi.app"
PROJECT_PREFIX = "com.rasijyothi."
GENERATED = {f"{APP_PACKAGE}.R", f"{APP_PACKAGE}.BuildConfig"}
ALLOWED_PERMISSIONS = {"android.permission.POST_NOTIFICATIONS", "android.permission.RECEIVE_BOOT_COMPLETED"}
ANDROID_NS = "{http://schemas.android.com/apk/res/android}"
MAX_LINES = 400

DECL = re.compile(
    r"^(?:(?:public|internal|private|protected|data|enum|sealed|abstract|open|inline|value|"
    r"annotation|const|suspend|operator|infix|tailrec|fun\s+interface)\s+)*"
    r"(class|object|interface|fun|val|var|typealias)\s+(?:<[^>]+>\s*)?(?:[\w.]+\.)?(\w+)"
)
IMPORT = re.compile(r"^import\s+([\w.]+)(?:\s+as\s+\w+)?\s*$")
R_REF = re.compile(r"\bR\.(\w+)\.(\w+)")
XML_REF = re.compile(r"@(?:\+)?(string|drawable|mipmap|color|xml|style|font|dimen)/([\w.]+)")
ALIAS = re.compile(r"\blibs\.((?:plugins\.)?[\w.]+)")

errors: list[str] = []
notes: list[str] = []


def rel(p: Path) -> str:
    return str(p.relative_to(ROOT))


def kotlin_files() -> list[Path]:
    return sorted(p for p in ROOT.glob("*/src/**/*.kt"))


def parse_kotlin(path: Path) -> tuple[str, set[str], list[str], bool]:
    package, decls, imports = "", set(), []
    text = path.read_text(encoding="utf-8")
    for line in text.splitlines():
        if line.startswith("package "):
            package = line.split()[1]
        elif m := IMPORT.match(line):
            imports.append(m.group(1))
        elif m := DECL.match(line):
            decls.add(m.group(2))
    return package, decls, imports, "pure-kotlin" in text.splitlines()[0] if text else False


def check_kotlin(known: dict) -> None:
    files = kotlin_files()
    index: dict[str, set[str]] = {}
    parsed = {}
    for f in files:
        pkg, decls, imports, pure = parse_kotlin(f)
        if not pkg:
            errors.append(f"{rel(f)}: no package declaration")
        index.setdefault(pkg, set()).update(decls)
        parsed[f] = (pkg, imports, pure)
        lines = f.read_text(encoding="utf-8").count("\n") + 1
        if lines > MAX_LINES:
            errors.append(f"{rel(f)}: {lines} lines (limit {MAX_LINES}); split it")
        expected_dir = pkg.replace(".", "/")
        if expected_dir not in str(f.parent).replace("\\", "/"):
            errors.append(f"{rel(f)}: package {pkg} does not match its folder")

    external_ok = set(known["symbols"])
    for f, (pkg, imports, pure) in parsed.items():
        in_engine = rel(f).startswith("engine/")
        for imp in imports:
            if imp.startswith(PROJECT_PREFIX):
                if imp in GENERATED:
                    continue
                parts = imp.split(".")
                resolved = False
                for cut in range(len(parts) - 1, 1, -1):
                    package, symbol = ".".join(parts[:cut]), parts[cut]
                    if package in index and symbol in index[package]:
                        resolved = True
                        break
                if not resolved:
                    errors.append(f"{rel(f)}: unresolved project import {imp}")
                if in_engine and not imp.startswith("com.rasijyothi.engine"):
                    errors.append(f"{rel(f)}: :engine must not import app code ({imp})")
                continue
            if imp.startswith(("kotlin.", "java.")):
                continue
            if in_engine or pure:
                if not imp.startswith("org.junit."):
                    errors.append(f"{rel(f)}: pure/engine file imports {imp}")
                continue
            if imp not in external_ok:
                errors.append(f"{rel(f)}: external import {imp} is not in tools/known_imports.json")
    used = {i for _, (_, imps, _) in parsed.items() for i in imps}
    for stale in sorted(external_ok - used):
        notes.append(f"known_imports.json lists an unused symbol: {stale}")
    notes.append(f"{len(files)} Kotlin files, {sum(len(v) for v in index.values())} top-level declarations")


def resource_index(allow_missing_fonts: bool) -> dict[str, set[str]]:
    idx: dict[str, set[str]] = {t: set() for t in
                                ("string", "drawable", "mipmap", "color", "xml", "style", "font", "dimen")}
    for xml_file in RES.rglob("*.xml"):
        try:
            ET.parse(xml_file)
        except ET.ParseError as exc:
            errors.append(f"{rel(xml_file)}: malformed XML ({exc})")
            continue
        folder = xml_file.parent.name.split("-")[0]
        if folder == "values":
            for node in ET.parse(xml_file).getroot():
                if node.tag in idx and node.get("name"):
                    idx[node.tag].add(node.get("name"))
        elif folder in idx:
            idx[folder].add(xml_file.stem)
    for f in RES.glob("font/*"):
        idx["font"].add(f.stem)
    fonts_cfg = json.loads((ROOT / "tools" / "fonts.json").read_text(encoding="utf-8"))
    for entry in fonts_cfg["fonts"]:
        if entry["res"] not in idx["font"]:
            if allow_missing_fonts:
                idx["font"].add(entry["res"])
                notes.append(f"font {entry['res']}.ttf not present yet (fetched by tools/fetch_fonts.py)")
            else:
                errors.append(f"font {entry['res']}.ttf missing; run python3 tools/fetch_fonts.py")
    return idx


def check_resources(idx: dict[str, set[str]]) -> None:
    for f in kotlin_files():
        for rtype, name in R_REF.findall(f.read_text(encoding="utf-8")):
            names = {n.replace(".", "_") for n in idx.get(rtype, set())}
            if name not in names:
                errors.append(f"{rel(f)}: R.{rtype}.{name} does not exist")
    for xml_file in [MANIFEST, *RES.rglob("*.xml")]:
        for rtype, name in XML_REF.findall(xml_file.read_text(encoding="utf-8")):
            if name not in idx.get(rtype, set()):
                errors.append(f"{rel(xml_file)}: @{rtype}/{name} does not exist")
    notes.append("resources: " + ", ".join(f"{k}={len(v)}" for k, v in idx.items() if v))


def check_manifest(index_pkgs: dict[str, set[str]]) -> None:
    try:
        root = ET.parse(MANIFEST).getroot()
    except ET.ParseError as exc:
        errors.append(f"AndroidManifest.xml malformed: {exc}")
        return
    perms = {p.get(f"{ANDROID_NS}name") for p in root.iter("uses-permission")}
    if "android.permission.INTERNET" in perms:
        errors.append("manifest declares android.permission.INTERNET (forbidden)")
    for p in sorted(perms - ALLOWED_PERMISSIONS):
        errors.append(f"manifest permission not on allowlist: {p}")
    for tag in ("application", "activity", "service", "receiver", "provider"):
        for node in root.iter(tag):
            name = node.get(f"{ANDROID_NS}name")
            if not name or name.startswith("androidx."):
                continue
            fq = APP_PACKAGE + name if name.startswith(".") else name
            pkg, _, cls = fq.rpartition(".")
            if cls not in index_pkgs.get(pkg, set()):
                errors.append(f"manifest {tag} class not found in sources: {fq}")
    notes.append(f"manifest permissions: {sorted(perms)}")


def check_gradle() -> None:
    catalog = tomllib.loads((ROOT / "gradle" / "libs.versions.toml").read_text(encoding="utf-8"))
    versions = set(catalog.get("versions", {}))
    libs = {k.replace("_", "-") for k in catalog.get("libraries", {})}
    plugins = {k.replace("_", "-") for k in catalog.get("plugins", {})}
    for section in ("libraries", "plugins"):
        for key, spec in catalog.get(section, {}).items():
            ref = spec.get("version", {}).get("ref") if isinstance(spec.get("version"), dict) else None
            if ref and ref not in versions:
                errors.append(f"libs.versions.toml: {section}.{key} uses unknown version.ref {ref}")
    for build in ROOT.glob("**/build.gradle.kts"):
        if "/build/" in str(build):
            continue
        code = "\n".join(line.split("//")[0] for line in build.read_text(encoding="utf-8").splitlines())
        for alias in ALIAS.findall(code):
            if alias.startswith("plugins."):
                key = alias[len("plugins."):].replace(".", "-")
                if key not in plugins:
                    errors.append(f"{rel(build)}: libs.{alias} not in [plugins]")
            elif alias.replace(".", "-") not in libs:
                errors.append(f"{rel(build)}: libs.{alias} not in [libraries]")
    settings = (ROOT / "settings.gradle.kts").read_text(encoding="utf-8")
    for module in ("app", "engine"):
        if f'":{module}"' not in settings or not (ROOT / module / "build.gradle.kts").exists():
            errors.append(f"module :{module} missing from settings or has no build file")
    engine_code = "\n".join(line.split("//")[0] for line in
                            (ROOT / "engine" / "build.gradle.kts").read_text(encoding="utf-8").splitlines())
    for forbidden in ("libs.plugins.android", "com.android", "libs.androidx", "androidx."):
        if forbidden in engine_code:
            errors.append(f"engine/build.gradle.kts must stay pure JVM but references {forbidden}")
    wrapper = ROOT / "gradle" / "wrapper"
    for f in ("gradle-wrapper.jar", "gradle-wrapper.properties"):
        if not (wrapper / f).exists():
            errors.append(f"gradle wrapper file missing: {f}")


def check_misc() -> None:
    for wf in (ROOT / ".github" / "workflows").glob("*.yml"):
        for script in re.findall(r"python3\s+(tools/[\w/]+\.py)", wf.read_text(encoding="utf-8")):
            if not (ROOT / script).exists():
                errors.append(f"{rel(wf)} calls missing script {script}")
    schema_dir = APP / "schemas" / f"{APP_PACKAGE}.data.db.AppDatabase"
    db_src = (APP / "src/main/kotlin/com/rasijyothi/app/data/db/AppDatabase.kt").read_text(encoding="utf-8")
    version = int(re.search(r"version\s*=\s*(\d+)", db_src).group(1))
    for v in range(1, version):
        f = schema_dir / f"{v}.json"
        if not f.exists():
            errors.append(f"Room schema for historical version {v} missing: {rel(f)}")
        elif json.loads(f.read_text(encoding="utf-8"))["database"]["version"] != v:
            errors.append(f"{rel(f)} declares the wrong version")
    notes.append(f"Room database version {version}; historical schemas 1..{version - 1} present")


def main(argv: list[str]) -> int:
    known = json.loads((ROOT / "tools" / "known_imports.json").read_text(encoding="utf-8"))
    check_kotlin(known)
    index_pkgs: dict[str, set[str]] = {}
    for f in kotlin_files():
        pkg, decls, _, _ = parse_kotlin(f)
        index_pkgs.setdefault(pkg, set()).update(decls)
    check_resources(resource_index("--allow-missing-fonts" in argv))
    check_manifest(index_pkgs)
    check_gradle()
    check_misc()
    for n in notes:
        print(f"note  {n}")
    for e in errors:
        print(f"ERROR {e}")
    if errors:
        print(f"FAILED: {len(errors)} error(s)")
        return 1
    print("OK: structure, imports, resources, manifest and Gradle aliases are consistent")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
