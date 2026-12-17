import os
import subprocess
import sys
import tempfile
import unittest

APP = os.path.join(os.path.dirname(__file__), "..", "app")


class CliTest(unittest.TestCase):
    def run_cli(self, *args):
        return subprocess.run([sys.executable, APP] + list(args),
                              capture_output=True, text=True)

    def test_exit_code(self):
        with tempfile.TemporaryDirectory() as d:
            a = os.path.join(d, "a.csv")
            b = os.path.join(d, "b.csv")
            with open(a, "w", encoding="utf-8") as f:
                f.write("tx_id,amount\nT1,100\n")
            with open(b, "w", encoding="utf-8") as f:
                f.write("tx_id,amount\nT1,100\n")
            self.assertEqual(self.run_cli(a, b).returncode, 0)
            with open(b, "a", encoding="utf-8") as f:
                f.write("T2,5\n")
            r = self.run_cli(a, b)
            self.assertEqual(r.returncode, 1)
            self.assertIn("B에만 1건", r.stdout)


if __name__ == "__main__":
    unittest.main()
