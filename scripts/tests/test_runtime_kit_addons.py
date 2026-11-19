import hashlib
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPTS_DIR = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(SCRIPTS_DIR))

from verify_runtime_kit import verify_addons


class RuntimeKitAddonsTest(unittest.TestCase):

    def setUp(self) -> None:
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        addon_dir = self.root / "addons" / "dex-compiler"
        (addon_dir / "resources").mkdir(parents=True)
        self.files = {"classes.dex": b"dex\n035\x00payload", "resources/new_api_database.ser": b"database"}
        for path, content in self.files.items():
            (addon_dir / path).write_bytes(content)

    def tearDown(self) -> None:
        self.temp.cleanup()

    def entry(self, path: str) -> dict:
        content = self.files[path]
        return {"path": path, "sizeBytes": len(content), "sha256": hashlib.sha256(content).hexdigest()}

    def meta(self, **overrides) -> dict:
        addon = {
            "id": "dex-compiler",
            "directory": "addons/dex-compiler",
            "dexFiles": [self.entry("classes.dex")],
            "resources": [self.entry("resources/new_api_database.ser")],
        }
        addon.update(overrides)
        return {"addons": [addon]}

    def test_old_kits_without_addons_pass(self) -> None:
        self.assertEqual(verify_addons(self.root, {}), [])

    def test_complete_addon_is_verified(self) -> None:
        self.assertEqual(verify_addons(self.root, self.meta()), ["dex-compiler"])

    def test_size_and_digest_mismatches_are_rejected(self) -> None:
        wrong_size = dict(self.entry("classes.dex"), sizeBytes=1)
        with self.assertRaisesRegex(SystemExit, "size mismatch"):
            verify_addons(self.root, self.meta(dexFiles=[wrong_size]))
        wrong_sha = dict(self.entry("classes.dex"), sha256="0" * 64)
        with self.assertRaisesRegex(SystemExit, "SHA-256 mismatch"):
            verify_addons(self.root, self.meta(dexFiles=[wrong_sha]))

    def test_missing_files_and_escaping_paths_are_rejected(self) -> None:
        (self.root / "addons" / "dex-compiler" / "classes.dex").unlink()
        with self.assertRaisesRegex(SystemExit, "Missing Runtime Kit add-on file"):
            verify_addons(self.root, self.meta())
        with self.assertRaisesRegex(SystemExit, "invalid directory"):
            verify_addons(self.root, self.meta(directory="addons/../template"))
        with self.assertRaisesRegex(SystemExit, "declares no dex files"):
            verify_addons(self.root, self.meta(dexFiles=[]))


if __name__ == "__main__":
    unittest.main()
