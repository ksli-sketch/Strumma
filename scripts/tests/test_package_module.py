#
# Strumma (2026)
# © Akumaki
# GPL-3.0 License | Contributors: see git history
#
import hashlib
import json
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import package_module  # noqa: E402

PNG = b"\x89PNG\r\n\x1a\n" + b"\x00" * 16
SCRIPT = b"export default {};\n"


def manifest(**overrides):
    data = {
        "format": "strumma.module",
        "formatVersion": 1,
        "apiVersion": 1,
        "entry": "provider.js",
        "module": {"id": "example.provider", "name": "Example", "version": "1.0.0"},
    }
    data.update(overrides)
    return data


class PackageModuleTest(unittest.TestCase):
    def setUp(self):
        self.directory = tempfile.TemporaryDirectory()
        self.root = Path(self.directory.name)
        self.source = self.root / "provider"
        self.source.mkdir()
        (self.source / "provider.js").write_bytes(SCRIPT)

    def tearDown(self):
        self.directory.cleanup()

    def write_manifest(self, data):
        (self.source / "manifest.json").write_text(json.dumps(data), encoding="utf-8")

    def test_packages_manifest_with_hashes(self):
        data = manifest()
        data["module"]["icon"] = "icon.png"
        self.write_manifest(data)
        (self.source / "icon.png").write_bytes(PNG)
        target = self.root / "out.arch"

        self.assertEqual(0, package_module.main([str(self.source), str(target)]))

        with zipfile.ZipFile(target) as archive:
            self.assertEqual({"manifest.json", "provider.js", "icon.png"}, set(archive.namelist()))
            packaged = json.loads(archive.read("manifest.json"))
        self.assertEqual(hashlib.sha256(SCRIPT).hexdigest(), packaged["sha256"])
        self.assertEqual(hashlib.sha256(PNG).hexdigest(), packaged["iconSha256"])
        self.assertNotIn("sha256", json.loads((self.source / "manifest.json").read_text(encoding="utf-8")))

    def test_accepts_legacy_format(self):
        self.write_manifest(manifest(format="archivetune.module"))
        self.assertEqual(0, package_module.main([str(self.source), str(self.root / "out.arch")]))

    def test_rejects_invalid_envelopes(self):
        cases = [
            manifest(format="other.module"),
            manifest(formatVersion=True),
            manifest(apiVersion=2),
            manifest(entry="main.js"),
            manifest(module={"id": "Bad Id", "name": "Example", "version": "1"}),
            manifest(module={"id": "example", "name": " ", "version": "1"}),
        ]
        for data in cases:
            with self.subTest(data=data):
                self.write_manifest(data)
                with self.assertRaises(package_module.PackageError):
                    package_module.build_manifest(self.source)

    def test_rejects_icon_that_is_not_png(self):
        data = manifest()
        data["module"]["icon"] = "icon.png"
        self.write_manifest(data)
        (self.source / "icon.png").write_bytes(b"GIF89a")
        with self.assertRaises(package_module.PackageError):
            package_module.build_manifest(self.source)

    def test_failure_leaves_no_partial_archive(self):
        self.write_manifest(manifest(entry="main.js"))
        target = self.root / "out.arch"
        self.assertEqual(1, package_module.main([str(self.source), str(target)]))
        self.assertEqual([], [path.name for path in self.root.iterdir() if path.suffix == ".arch"])

    def test_wrong_argument_count_is_a_usage_error(self):
        self.assertEqual(2, package_module.main([str(self.source)]))


if __name__ == "__main__":
    unittest.main()
