#!/usr/bin/env python3
#
# Strumma (2026)
# © Akumaki
# GPL-3.0 License | Contributors: see git history
#
"""Packages a Strumma module provider directory into an `.arch` file.

Usage:
    python3 scripts/package_module.py <provider-directory> <output.arch>

The provider directory holds the authoring `manifest.json`, the implemented
`provider.js` and, when `module.icon` is declared, `icon.png`. The script
validates the envelope fields the app checks before running any JavaScript,
writes `sha256` (and `iconSha256` for a declared icon) into the packaged
manifest, and writes the archive atomically. The source manifest is not changed.

It does not execute the provider or validate its service integration; the app
remains the authority for manifest, settings and capability validation.
"""

from __future__ import annotations

import hashlib
import json
import os
import re
import sys
import tempfile
import zipfile
from pathlib import Path

FORMATS = {"strumma.module", "archivetune.module"}
MANIFEST_LIMIT = 128 * 1024
SCRIPT_LIMIT = 3 * 1024 * 1024
ICON_LIMIT = 256 * 1024
MODULE_ID = re.compile(r"[a-z0-9][a-z0-9._-]{0,127}")
PNG_SIGNATURE = b"\x89PNG\r\n\x1a\n"


class PackageError(Exception):
    pass


def read_limited(path: Path, limit: int) -> bytes:
    if not path.is_file():
        raise PackageError(f"{path.name} is missing")
    data = path.read_bytes()
    if len(data) > limit:
        raise PackageError(f"{path.name} is {len(data)} bytes, the limit is {limit}")
    return data


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def build_manifest(source: Path) -> tuple[dict, dict[str, bytes]]:
    try:
        manifest = json.loads(read_limited(source / "manifest.json", MANIFEST_LIMIT).decode("utf-8"))
    except (UnicodeDecodeError, json.JSONDecodeError) as error:
        raise PackageError(f"manifest.json is not valid UTF-8 JSON: {error}") from error
    if not isinstance(manifest, dict):
        raise PackageError("manifest.json must contain a JSON object")
    if manifest.get("format") not in FORMATS:
        raise PackageError('"format" must be "strumma.module"')
    for key in ("formatVersion", "apiVersion"):
        if manifest.get(key) != 1 or isinstance(manifest.get(key), bool):
            raise PackageError(f'"{key}" must be the integer 1')
    if manifest.get("entry") != "provider.js":
        raise PackageError('"entry" must be "provider.js"')
    module = manifest.get("module")
    if not isinstance(module, dict):
        raise PackageError('"module" must be an object')
    for key in ("id", "name", "version"):
        if not isinstance(module.get(key), str) or not module[key].strip():
            raise PackageError(f'"module.{key}" must be a non-blank string')
    if not MODULE_ID.fullmatch(module["id"]):
        raise PackageError('"module.id" must match [a-z0-9][a-z0-9._-]{0,127}')

    script = read_limited(source / "provider.js", SCRIPT_LIMIT)
    try:
        script.decode("utf-8")
    except UnicodeDecodeError as error:
        raise PackageError(f"provider.js is not valid UTF-8: {error}") from error

    files = {"provider.js": script}
    manifest["sha256"] = sha256(script)
    manifest.pop("iconSha256", None)
    if "icon" in module:
        if module["icon"] != "icon.png":
            raise PackageError('"module.icon" must be "icon.png" when present')
        icon = read_limited(source / "icon.png", ICON_LIMIT)
        if not icon.startswith(PNG_SIGNATURE):
            raise PackageError("icon.png is not a PNG file")
        files["icon.png"] = icon
        manifest["iconSha256"] = sha256(icon)
    return manifest, files


def write_package(target: Path, manifest: dict, files: dict[str, bytes]) -> None:
    if not target.parent.is_dir():
        raise PackageError(f"output directory {target.parent} does not exist")
    manifest_bytes = json.dumps(manifest, ensure_ascii=False, indent=2).encode("utf-8") + b"\n"
    if len(manifest_bytes) > MANIFEST_LIMIT:
        raise PackageError("packaged manifest.json exceeds the size limit")
    handle, temporary = tempfile.mkstemp(prefix=".package-", suffix=".arch", dir=target.parent)
    try:
        with os.fdopen(handle, "wb") as stream, zipfile.ZipFile(stream, "w", zipfile.ZIP_DEFLATED) as archive:
            archive.writestr("manifest.json", manifest_bytes)
            for name, data in files.items():
                archive.writestr(name, data)
        os.replace(temporary, target)
    except BaseException:
        Path(temporary).unlink(missing_ok=True)
        raise


def main(arguments: list[str]) -> int:
    if len(arguments) != 2:
        print("usage: package_module.py <provider-directory> <output.arch>", file=sys.stderr)
        return 2
    source, target = Path(arguments[0]), Path(arguments[1])
    try:
        manifest, files = build_manifest(source)
        write_package(target, manifest, files)
    except (PackageError, OSError) as error:
        print(f"error: {error}", file=sys.stderr)
        return 1
    print(f"wrote {target} ({target.stat().st_size} bytes, provider.js sha256 {manifest['sha256']})")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
