"""Updates app/src/main/res/raw/translation_contributors.json from Git history.

Translator names are read from "Translated using Weblate" commits that touched
app/src/main/res/values-<language>/. They are merged into the committed file:
credits already recorded there are never removed, so a checkout whose history
lacks those commits (a shallow clone, or a repository that imported the code in
one commit) keeps every existing credit. Credits for a language whose values-*
folder no longer exists are dropped.
"""

import json
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RESOURCE_ROOT = ROOT / "app/src/main/res"
OUTPUT = RESOURCE_ROOT / "raw/translation_contributors.json"
IGNORED_AUTHORS = {"weblate:commit", "codeberg translate", "anonymous", "anynymous"}
MAX_CONTRIBUTORS = 6
RESOURCE_PATH = re.compile(r"app/src/main/res/values-([^/]+)/[^/]+\.xml")


def git(*args: str) -> str:
    return subprocess.run(
        ["git", *args], cwd=ROOT, check=True, capture_output=True,
        text=True, encoding="utf-8", timeout=300,
    ).stdout


def contributors_from_history(history: str, languages: set[str]) -> dict[str, list[str]]:
    """Parses `git log --format=%x1e%an%x00%s --name-only` output, newest commit first."""
    contributors: dict[str, list[str]] = {}
    for record in history.split("\x1e"):
        if not record.strip():
            continue
        header, *paths = record.splitlines()
        if "\x00" not in header:
            continue
        author, subject = header.split("\x00", 1)
        author = author.strip()
        if not author or author.casefold() in IGNORED_AUTHORS:
            continue
        if not subject.casefold().startswith("translated using weblate"):
            continue
        for path in paths:
            match = RESOURCE_PATH.fullmatch(path.strip())
            if match is None or match[1] not in languages:
                continue
            names = contributors.setdefault(match[1], [])
            if author not in names:
                names.append(author)
    return contributors


def load_existing(path: Path) -> dict[str, list[str]]:
    if not path.is_file():
        return {}
    try:
        entries = json.loads(path.read_text(encoding="utf-8"))
    except (UnicodeDecodeError, json.JSONDecodeError) as error:
        raise RuntimeError(f"{path} is not valid UTF-8 JSON: {error}") from error
    if not isinstance(entries, list):
        raise RuntimeError(f"{path} must contain a JSON array")
    existing: dict[str, list[str]] = {}
    for entry in entries:
        if not isinstance(entry, dict):
            raise RuntimeError(f"{path} holds an entry that is not an object")
        qualifier = entry.get("qualifier")
        names = entry.get("contributors")
        if not isinstance(qualifier, str) or not isinstance(names, list):
            raise RuntimeError(f"{path} holds an entry without a qualifier and a contributors list")
        merged = existing.setdefault(qualifier, [])
        for name in names:
            if isinstance(name, str) and name.strip() and name not in merged:
                merged.append(name)
    return existing


def merge(
    existing: dict[str, list[str]],
    found: dict[str, list[str]],
    languages: set[str],
) -> list[dict[str, object]]:
    """Keeps every existing credit and adds names from history up to MAX_CONTRIBUTORS per language."""
    merged: dict[str, list[str]] = {}
    for language in sorted((set(existing) | set(found)) & languages):
        names = list(existing.get(language, []))
        for name in found.get(language, []):
            if len(names) >= MAX_CONTRIBUTORS:
                break
            if name not in names:
                names.append(name)
        if names:
            merged[language] = names
    return [{"qualifier": language, "contributors": merged[language]} for language in sorted(merged)]


def main() -> int:
    languages = {
        path.name.removeprefix("values-")
        for path in RESOURCE_ROOT.glob("values-*")
        if path.is_dir()
    }
    if git("rev-parse", "--is-shallow-repository").strip() != "false":
        print("Shallow history: only credits found in the fetched commits are added", file=sys.stderr)
    history = git(
        "log", "HEAD", "--no-merges", "--format=%x1e%an%x00%s",
        "--name-only", "--regexp-ignore-case", "--grep=^Translated using Weblate",
        "--", "app/src/main/res",
    )
    data = merge(load_existing(OUTPUT), contributors_from_history(history, languages), languages)
    if not data:
        raise RuntimeError("No translation credits found in Git history or in the committed file")
    text = json.dumps(data, ensure_ascii=False, indent=2) + "\n"
    if OUTPUT.is_file() and OUTPUT.read_text(encoding="utf-8") == text:
        print(f"Translation credits unchanged ({len(data)} languages)")
        return 0
    OUTPUT.write_text(text, encoding="utf-8")
    print(f"Wrote translation credits for {len(data)} languages")
    return 0


if __name__ == "__main__":
    sys.exit(main())
