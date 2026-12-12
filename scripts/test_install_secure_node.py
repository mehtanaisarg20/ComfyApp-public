import contextlib
import io
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parent))
import install_secure_node


class SecureNodeInstallerTest(unittest.TestCase):
    def test_installs_without_overwriting_existing_comfyui_files(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            (root / "main.py").write_text("# existing ComfyUI", encoding="utf-8")
            with patch.object(sys, "argv", ["install_secure_node.py", "--comfy-root", str(root)]):
                self.assertEqual(0, install_secure_node.main())
            installed = root / "custom_nodes" / "ComfyAppSecure"
            self.assertTrue((installed / "__init__.py").is_file())
            self.assertEqual("# existing ComfyUI", (root / "main.py").read_text(encoding="utf-8"))

    def test_refuses_to_replace_a_different_existing_node(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            (root / "main.py").touch()
            target = root / "custom_nodes" / "ComfyAppSecure"
            target.mkdir(parents=True)
            (target / "custom.py").write_text("user file", encoding="utf-8")
            with patch.object(sys, "argv", ["install_secure_node.py", "--comfy-root", str(root)]), contextlib.redirect_stderr(io.StringIO()):
                with self.assertRaises(SystemExit):
                    install_secure_node.main()
            self.assertEqual("user file", (target / "custom.py").read_text(encoding="utf-8"))


if __name__ == "__main__":
    unittest.main()
