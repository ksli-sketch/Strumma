#
# Strumma (2026)
# © Akumaki
# GPL-3.0 License | Contributors: see git history
#
"""Checks that a new release raises versionCode in app/build.gradle.kts.

The release workflow publishes a release when app/build.gradle.kts names a
versionName that has no v<versionName> tag yet. Every release needs a higher
versionCode than the release before it, or Android does not treat it as an
update. This script compares the versionCode in the working tree with the one
in the newest v* tag and exits with status 1 when a new release would not
raise it. When the versionName is already tagged, no release is made and the
check passes.
"""

import os
import re
import subprocess
import sys
from pathlib import Path
from typing import Callable

ROOT = Path(__file__).resolve().parents[1]
BUILD_FILE = "app/build.gradle.kts"
VERSION_CODE = re.compile(r"^\s*versionCode\s*=\s*(\d+)\s*$", re.MULTILINE)
VERSION_NAME = re.compile(r'^\s*versionName\s*=\s*"([^"]+)"\s*$', re.MULTILINE)
RELEASE_TAG = re.compile(r"^v(\d+(?:\.\d+)*)$")


def read_version(build_file: str) -> tuple[int, str]:
    """Returns the first versionCode and versionName assigned in a build file."""
    code = VERSION_CODE.search(build_file)
    name = VERSION_NAME.search(build_file)
    if code is None or name is None:
        raise ValueError(f"{BUILD_FILE} does not assign both versionCode and versionName")
    return int(code.group(1)), name.group(1)


def latest_release_tag(tags: list[str]) -> str | None:
    """Returns the tag with the highest version among tags such as v16.1.0."""
    releases = []
    for tag in tags:
        match = RELEASE_TAG.match(tag)
        if match:
            releases.append((tuple(int(part) for part in match.group(1).split(".")), tag))
    return max(releases)[1] if releases else None


def check(
    current_code: int,
    current_name: str,
    tags: list[str],
    read_tagged_build_file: Callable[[str], str],
) -> tuple[bool, str]:
    """Returns whether the versions may be released, and a message explaining why."""
    if f"v{current_name}" in tags:
        return True, f"v{current_name} is already tagged, so no release will be made."
    latest = latest_release_tag(tags)
    if latest is None:
        return True, "There is no earlier release tag to compare with."
    previous_code, _ = read_version(read_tagged_build_file(latest))
    if current_code > previous_code:
        return True, f"versionCode {current_code} is higher than {previous_code} in {latest}."
    return False, (
        f"versionName {current_name} would be released, but versionCode {current_code} "
        f"is not higher than {previous_code} in {latest}. Raise versionCode in {BUILD_FILE}."
    )


def git(root: Path, *args: str) -> str:
    return subprocess.run(
        ["git", *args], cwd=root, check=True, capture_output=True,
        text=True, encoding="utf-8", timeout=120,
    ).stdout


def main(root: Path = ROOT) -> int:
    current_code, current_name = read_version((root / BUILD_FILE).read_text(encoding="utf-8"))
    tags = git(root, "tag", "--list", "v*").split()
    ok, message = check(
        current_code,
        current_name,
        tags,
        lambda tag: git(root, "show", f"{tag}:{BUILD_FILE}"),
    )
    if ok:
        print(message)
        return 0
    prefix = "::error::" if os.environ.get("GITHUB_ACTIONS") == "true" else "error: "
    print(prefix + message, file=sys.stderr)
    return 1


if __name__ == "__main__":
    sys.exit(main())
