#!/usr/bin/env python3
"""Check the Room v1 -> v2 migration SQL against a real SQLite database (no Android needed).

Usage:  python3 tools/check_migration_sql.py

1. Creates the v1 schema from app/schemas/.../1.json (the same file the Robolectric test uses).
2. Inserts two v1 profiles.
3. Runs the statements from MigrationSql.FROM_1_TO_2 (parsed from the Kotlin source).
4. Compares the migrated table with the columns, types, nullability, defaults and index that
   ProfileEntity.kt declares (parsed from its @ColumnInfo annotations), the way Room validates.
5. Checks the data: rows kept, oldest profile primary, nulls preserved.

The authoritative check is MigrationTest (Room validates against generated code); this script
gives the same signal in environments without the Android SDK.
"""
from __future__ import annotations

import json
import re
import sqlite3
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DB_PKG = ROOT / "app/src/main/kotlin/com/rasijyothi/app/data/db"
SCHEMA_V1 = ROOT / "app/schemas/com.rasijyothi.app.data.db.AppDatabase/1.json"
AFFINITY = {"String": "TEXT", "Long": "INTEGER", "Int": "INTEGER", "Boolean": "INTEGER", "Double": "REAL",
            "Float": "REAL"}


def migration_statements() -> list[str]:
    src = (DB_PKG / "MigrationSql.kt").read_text(encoding="utf-8")
    block = re.search(r"FROM_1_TO_2[^=]*=\s*listOf\((.*?)\n\s*\)", src, re.S).group(1)
    return re.findall(r'"((?:[^"\\]|\\.)*)"', block)


def entity_columns() -> tuple[dict[str, tuple[str, bool, str | None]], list[str]]:
    src = (DB_PKG / "ProfileEntity.kt").read_text(encoding="utf-8")
    cols = {}
    for m in re.finditer(r'@ColumnInfo\(name = "(\w+)"(?:, defaultValue = "([^"]*)")?\)\s*'
                         r'val \w+: (\w+)(\?)?', src):
        name, default, ktype, nullable = m.groups()
        cols[name] = (AFFINITY[ktype], nullable is None, default)
    indices = re.findall(r'Index\(value = \["(\w+)"\]\)', src)
    return cols, indices


def main() -> int:
    errors: list[str] = []
    schema = json.loads(SCHEMA_V1.read_text(encoding="utf-8"))["database"]
    con = sqlite3.connect(":memory:")
    for entity in schema["entities"]:
        con.execute(entity["createSql"].replace("${TABLE_NAME}", entity["tableName"]))
    for q in schema["setupQueries"]:
        con.execute(q)
    con.execute("INSERT INTO profiles (name, birth_date, birth_time, zone_id, latitude, longitude, "
                "place_name, created_at) VALUES ('Meena','1990-04-14','06:15:00','Asia/Kolkata',"
                "13.0827,80.2707,'Chennai',1700000000000)")
    con.execute("INSERT INTO profiles (name, birth_date, birth_time, zone_id, latitude, longitude, "
                "place_name, created_at) VALUES ('Arun','1988-11-02',NULL,'Asia/Kolkata',"
                "9.9252,78.1198,'Madurai',1700000000001)")

    statements = migration_statements()
    print(f"Running {len(statements)} migration statements from MigrationSql.kt")
    for s in statements:
        print(f"  {s}")
        con.execute(s)

    expected, expected_indices = entity_columns()
    actual = {row[1]: (row[2].upper(), bool(row[3]), row[4]) for row in con.execute("PRAGMA table_info(profiles)")}
    pk = [row[1] for row in con.execute("PRAGMA table_info(profiles)") if row[5]]
    if pk != ["id"]:
        errors.append(f"primary key is {pk}, expected ['id']")
    for name, (aff, not_null, default) in expected.items():
        if name not in actual:
            errors.append(f"column {name} missing after migration")
            continue
        a_aff, a_nn, a_def = actual[name]
        if a_aff != aff:
            errors.append(f"{name}: type {a_aff}, entity expects {aff}")
        if name != "id" and a_nn != not_null:
            errors.append(f"{name}: NOT NULL={a_nn}, entity expects {not_null}")
        if default is not None and a_def != default:
            errors.append(f"{name}: DEFAULT {a_def}, entity expects {default}")
    for extra in sorted(set(actual) - set(expected)):
        errors.append(f"column {extra} exists in the database but not in ProfileEntity")
    index_cols = {}
    for _, iname, *_ in con.execute("PRAGMA index_list(profiles)"):
        if iname.startswith("sqlite_autoindex"):
            continue
        index_cols[iname] = [r[2] for r in con.execute(f"PRAGMA index_info({iname})")]
    for col in expected_indices:
        name = f"index_profiles_{col}"
        if index_cols.get(name) != [col]:
            errors.append(f"index {name} on ({col}) missing; found {index_cols}")

    rows = con.execute("SELECT name, birth_time, relation, is_primary FROM profiles ORDER BY id").fetchall()
    print(f"Rows after migration: {rows}")
    if rows != [("Meena", "06:15:00", None, 1), ("Arun", None, None, 0)]:
        errors.append("data after migration is not as expected")

    print(f"Columns checked: {len(expected)}; indices checked: {len(expected_indices)}")
    for e in errors:
        print(f"ERROR {e}")
    if errors:
        print("FAILED")
        return 1
    print("OK: v1 -> v2 migration produces exactly the v2 entity schema and keeps the data")
    return 0


if __name__ == "__main__":
    sys.exit(main())
