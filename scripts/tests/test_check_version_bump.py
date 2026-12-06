#
# Strumma (2026)
# © Akumaki
# GPL-3.0 License | Contributors: see git history
#
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import check_version_bump as bump  # noqa: E402


def build_file(code: int, name: str) -> str:
    return (
        "android {\n"
        "    defaultConfig {\n"
        f"        versionCode = {code}\n"
        f'        versionName = "{name}"\n'
        "    }\n"
        "    if (nightly) {\n"
        "        versionName = nightlyVersionName\n"
        "    }\n"
        "}\n"
    )


class ReadVersionTest(unittest.TestCase):
    def test_reads_first_literal_version(self):
        self.assertEqual((144, "16.1.0"), bump.read_version(build_file(144, "16.1.0")))

    def test_reads_the_repository_build_file(self):
        text = (bump.ROOT / bump.BUILD_FILE).read_text(encoding="utf-8")
        code, name = bump.read_version(text)
        self.assertGreater(code, 0)
        self.assertRegex(name, r"^\d+\.\d+\.\d+$")

    def test_rejects_file_without_version(self):
        with self.assertRaises(ValueError):
            bump.read_version("android {}\n")


class LatestReleaseTagTest(unittest.TestCase):
    def test_compares_versions_numerically(self):
        self.assertEqual("v16.10.0", bump.latest_release_tag(["v16.9.0", "v16.10.0", "v2.0.0"]))

    def test_ignores_other_tags(self):
        self.assertEqual("v1.0.0", bump.latest_release_tag(["v1.0.0", "v2.0.0-beta", "nightly"]))

    def test_no_release_tags(self):
        self.assertIsNone(bump.latest_release_tag(["nightly"]))


class CheckTest(unittest.TestCase):
    def tagged(self, files: dict[str, str]):
        return lambda tag: files[tag]

    def test_already_tagged_version_passes(self):
        ok, _ = bump.check(144, "16.1.0", ["v16.1.0"], self.tagged({}))
        self.assertTrue(ok)

    def test_first_release_passes(self):
        ok, _ = bump.check(1, "1.0.0", [], self.tagged({}))
        self.assertTrue(ok)

    def test_raised_version_code_passes(self):
        ok, _ = bump.check(145, "16.1.1", ["v16.1.0"], self.tagged({"v16.1.0": build_file(144, "16.1.0")}))
        self.assertTrue(ok)

    def test_unchanged_version_code_fails(self):
        ok, message = bump.check(144, "16.1.1", ["v16.1.0"], self.tagged({"v16.1.0": build_file(144, "16.1.0")}))
        self.assertFalse(ok)
        self.assertIn("Raise versionCode", message)

    def test_lower_version_code_fails(self):
        ok, _ = bump.check(143, "16.1.1", ["v16.1.0"], self.tagged({"v16.1.0": build_file(144, "16.1.0")}))
        self.assertFalse(ok)

    def test_compares_with_newest_release(self):
        files = {"v16.0.0": build_file(100, "16.0.0"), "v16.1.0": build_file(144, "16.1.0")}
        ok, _ = bump.check(120, "16.2.0", ["v16.0.0", "v16.1.0"], self.tagged(files))
        self.assertFalse(ok)


class MainTest(unittest.TestCase):
    def git(self, root: Path, *args: str) -> None:
        subprocess.run(
            ["git", "-c", "user.name=Test", "-c", "user.email=test@example.invalid", *args],
            cwd=root, check=True, capture_output=True,
        )

    def write(self, root: Path, code: int, name: str) -> None:
        path = root / bump.BUILD_FILE
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(build_file(code, name), encoding="utf-8")

    def test_reads_tags_from_git(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            self.git(root, "init", "-q")
            self.write(root, 1, "1.0.0")
            self.git(root, "add", ".")
            self.git(root, "commit", "-q", "-m", "Release 1.0.0")
            self.git(root, "tag", "v1.0.0")

            self.assertEqual(0, bump.main(root))
            self.write(root, 1, "1.0.1")
            self.assertEqual(1, bump.main(root))
            self.write(root, 2, "1.0.1")
            self.assertEqual(0, bump.main(root))


if __name__ == "__main__":
    unittest.main()
