#
# Strumma (2026)
# © Akumaki
# GPL-3.0 License | Contributors: see git history
#
import json
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import generate_translation_contributors as credits  # noqa: E402


def record(author: str, subject: str, *paths: str) -> str:
    return "\x1e" + author + "\x00" + subject + "\n" + "\n".join(paths) + "\n"


class ContributorsFromHistoryTest(unittest.TestCase):
    def test_reads_weblate_commits_for_known_languages(self):
        history = (
            record("Ana", "Translated using Weblate (Spanish)", "app/src/main/res/values-es/strings.xml")
            + record("Bo", "Translated using Weblate (German)", "app/src/main/res/values-de/strings.xml")
            + record("Cy", "Translated using Weblate (Klingon)", "app/src/main/res/values-tlh/strings.xml")
        )
        found = credits.contributors_from_history(history, {"es", "de"})
        self.assertEqual({"es": ["Ana"], "de": ["Bo"]}, found)

    def test_ignores_other_commits_bots_and_duplicates(self):
        history = (
            record("Ana", "Fix layout", "app/src/main/res/values-es/strings.xml")
            + record("Weblate:commit", "Translated using Weblate (Spanish)", "app/src/main/res/values-es/strings.xml")
            + record("Bo", "translated using weblate (Spanish)", "app/src/main/res/values-es/strings.xml")
            + record("Bo", "Translated using Weblate (Spanish)", "app/src/main/res/values-es/strings.xml")
        )
        self.assertEqual({"es": ["Bo"]}, credits.contributors_from_history(history, {"es"}))

    def test_empty_history_finds_nothing(self):
        self.assertEqual({}, credits.contributors_from_history("", {"es"}))


class MergeTest(unittest.TestCase):
    def test_history_without_weblate_commits_keeps_existing_credits(self):
        existing = {"es": ["Ana", "Bo"], "de": ["Cy"]}
        merged = credits.merge(existing, {}, {"es", "de"})
        self.assertEqual(
            [{"qualifier": "de", "contributors": ["Cy"]}, {"qualifier": "es", "contributors": ["Ana", "Bo"]}],
            merged,
        )

    def test_new_names_are_appended_up_to_the_limit(self):
        existing = {"es": ["A", "B", "C", "D", "E"]}
        merged = credits.merge(existing, {"es": ["B", "F", "G"]}, {"es"})
        self.assertEqual(["A", "B", "C", "D", "E", "F"], merged[0]["contributors"])

    def test_credits_for_removed_languages_are_dropped(self):
        merged = credits.merge({"es": ["Ana"], "xx": ["Old"]}, {}, {"es"})
        self.assertEqual([{"qualifier": "es", "contributors": ["Ana"]}], merged)


class LoadExistingTest(unittest.TestCase):
    def test_missing_file_is_empty(self):
        with tempfile.TemporaryDirectory() as directory:
            self.assertEqual({}, credits.load_existing(Path(directory) / "missing.json"))

    def test_reads_entries_and_skips_blank_names(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "credits.json"
            path.write_text(json.dumps([{"qualifier": "es", "contributors": ["Ana", " ", "Ana", "Bo"]}]), encoding="utf-8")
            self.assertEqual({"es": ["Ana", "Bo"]}, credits.load_existing(path))

    def test_rejects_malformed_file(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "credits.json"
            path.write_text('{"es": []}', encoding="utf-8")
            with self.assertRaises(RuntimeError):
                credits.load_existing(path)

    def test_committed_file_is_valid(self):
        existing = credits.load_existing(credits.OUTPUT)
        self.assertTrue(existing)
        self.assertTrue(all(names for names in existing.values()))


if __name__ == "__main__":
    unittest.main()
