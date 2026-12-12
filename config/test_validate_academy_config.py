import copy
import json
import pathlib
import unittest

from validate_academy_config import DEMO_LABEL, validate

HERE = pathlib.Path(__file__).parent
EXAMPLE = json.loads((HERE / "lawgat-prep.academy.json").read_text(encoding="utf-8"))


class AcademyConfigTest(unittest.TestCase):
    def test_example_config_is_valid(self):
        self.assertEqual(validate(EXAMPLE), [])

    def test_demo_label_must_be_exact(self):
        cfg = copy.deepcopy(EXAMPLE)
        cfg["content"]["demo_label"] = "Demo"
        self.assertTrue(any("demo_label" in e for e in validate(cfg)))

    def test_secret_keys_rejected(self):
        cfg = copy.deepcopy(EXAMPLE)
        cfg["branding"]["api_key"] = "should-not-be-here"
        self.assertTrue(any("secret" in e for e in validate(cfg)))

    def test_bad_slug_and_app_id_rejected(self):
        cfg = copy.deepcopy(EXAMPLE)
        cfg["slug"] = "LawGAT Prep!"
        cfg["android"]["application_id"] = "LawGatPrep"
        errors = validate(cfg)
        self.assertTrue(any("slug" in e for e in errors))
        self.assertTrue(any("application_id" in e for e in errors))

    def test_missing_required_field_rejected(self):
        cfg = copy.deepcopy(EXAMPLE)
        del cfg["commercial"]
        self.assertTrue(any("commercial" in e for e in validate(cfg)))

    def test_demo_label_constant_matches_example(self):
        self.assertEqual(EXAMPLE["content"]["demo_label"], DEMO_LABEL)


if __name__ == "__main__":
    unittest.main()
