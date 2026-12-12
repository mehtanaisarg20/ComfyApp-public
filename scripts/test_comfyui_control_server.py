import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parent))
import comfyui_control_server as control


class ControllerStatusTest(unittest.TestCase):
    def test_status_advertises_tailscale_comfyui_endpoint(self):
        controller = control.ComfyController()
        with patch.object(control, "comfy_healthy", return_value=True), patch.object(
            control, "tailscale_ipv4", return_value="203.0.113.42"
        ):
            status = controller.status()
        self.assertEqual("http://203.0.113.42:8188", status["comfyui_address"])
        self.assertEqual("running", status["comfyui"])

    def test_status_does_not_advertise_loopback_as_phone_address(self):
        controller = control.ComfyController()
        with patch.object(control, "comfy_healthy", return_value=False), patch.object(
            control, "tailscale_ipv4", return_value="127.0.0.1"
        ):
            status = controller.status()
        self.assertIsNone(status["comfyui_address"])
        self.assertEqual("stopped", status["comfyui"])

    def test_launcher_writes_current_controller_link_without_personal_hostnames(self):
        with tempfile.TemporaryDirectory() as folder:
            link_file = Path(folder) / "controller-url.txt"
            with patch.object(control, "PHONE_LINK_FILE", link_file), patch.object(
                control, "tailscale_ipv4", return_value="100.64.0.2"
            ):
                control.write_phone_link()
            self.assertEqual("http://100.64.0.2:8768\n", link_file.read_text())

    def test_launcher_explains_missing_tailscale_in_link_file(self):
        with tempfile.TemporaryDirectory() as folder:
            link_file = Path(folder) / "controller-url.txt"
            with patch.object(control, "PHONE_LINK_FILE", link_file), patch.object(
                control, "tailscale_ipv4", return_value="127.0.0.1"
            ):
                control.write_phone_link()
            self.assertIn("Tailscale is not connected", link_file.read_text())

    def test_tailscale_command_is_resolved_from_path(self):
        completed = type("Completed", (), {"stdout": "100.64.0.2\n", "returncode": 0})()
        with patch.dict(control.CONFIG, {"tailscale_exe": "tailscale"}), patch.object(
            control.shutil, "which", return_value="/usr/bin/tailscale"
        ), patch.object(control.subprocess, "run", return_value=completed) as run:
            self.assertEqual("100.64.0.2", control.tailscale_ipv4())
        self.assertEqual("/usr/bin/tailscale", run.call_args.args[0][0])


if __name__ == "__main__":
    unittest.main()
