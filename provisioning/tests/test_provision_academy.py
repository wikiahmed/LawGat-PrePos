import json
import pathlib
import sys
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent.parent))
from provision_academy import build_plan, main  # noqa: E402

CONFIG = (pathlib.Path(__file__).resolve().parents[2]
          / "config" / "lawgat-prep.academy.json")


class ProvisioningDryRunTest(unittest.TestCase):
    def setUp(self):
        self.cfg = json.loads(CONFIG.read_text(encoding="utf-8"))

    def test_plan_covers_isolated_backend_and_rls_gate(self):
        plan = "\n".join(build_plan(self.cfg))
        self.assertIn("academy-lawgat-prep", plan)
        self.assertIn("rls_test.sql", plan)
        self.assertIn("com.lawgat.prep", plan)

    def test_plan_names_env_vars_without_values(self):
        plan = "\n".join(build_plan(self.cfg))
        self.assertIn("SUPABASE_SERVICE_ROLE_KEY", plan)
        self.assertNotIn("eyJ", plan)  # no JWT-shaped value anywhere

    def test_refuses_without_dry_run(self):
        self.assertEqual(main(["--config", str(CONFIG)]), 2)

    def test_dry_run_succeeds(self):
        self.assertEqual(main(["--config", str(CONFIG), "--dry-run"]), 0)


if __name__ == "__main__":
    unittest.main()
