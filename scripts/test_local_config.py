import importlib
import json
import unittest
from unittest.mock import patch

import local_config


class LocalConfigTest(unittest.TestCase):
    def test_relative_paths_resolve_from_application_root(self):
        with patch.dict(local_config.CONFIG, {"fixture": "build/apks/file.apk"}):
            self.assertEqual(local_config.configured_path("fixture", "unused"),
                             local_config.APP_ROOT / "build/apks/file.apk")

    def test_default_relative_path(self):
        self.assertEqual(local_config.configured_path("missing_test_key", "tmp/test"),
                         local_config.APP_ROOT / "tmp/test")

    def test_empty_local_path_uses_portable_default(self):
        with patch.dict(local_config.CONFIG, {"empty_test_key": ""}):
            self.assertEqual(local_config.configured_path("empty_test_key", "build/apks/test.apk"),
                             local_config.APP_ROOT / "build/apks/test.apk")

    def test_sanitized_templates_parse(self):
        template = json.loads((local_config.APP_ROOT / "runtime.example.json").read_text())
        self.assertIn("comfy_root", template)
        self.assertIn("tailscale_exe", template)


if __name__ == "__main__":
    unittest.main()
