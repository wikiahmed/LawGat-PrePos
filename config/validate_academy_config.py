#!/usr/bin/env python3
"""Validate an academy config against academy.schema.json rules.

Dependency-free (no jsonschema package): implements the subset of checks the
schema declares, plus two product rules JSON Schema cannot express well:
  1. No secret-looking keys anywhere (config is non-secret by design).
  2. demo_content=true requires the exact owner-approved demo label.
Usage: validate_academy_config.py <config.json>  (exit 1 + messages on error)
"""
import json
import re
import sys

DEMO_LABEL = (
    "DEMO VERSION — This content is for demonstration only. "
    "It is not official LAW-GAT material and has not been approved by the academy."
)
SECRET_KEY_RE = re.compile(r"(secret|password|passwd|api[_-]?key|token|private[_-]?key|service[_-]?role)", re.I)
SLUG_RE = re.compile(r"^[a-z0-9][a-z0-9-]*$")
APP_ID_RE = re.compile(r"^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$")
COLOR_RE = re.compile(r"^#[0-9A-Fa-f]{6}$")


def _scan_secrets(node, path, errors):
    if isinstance(node, dict):
        for key, value in node.items():
            if SECRET_KEY_RE.search(key):
                errors.append(f"{path}.{key}: secret-looking key forbidden in academy config")
            _scan_secrets(value, f"{path}.{key}", errors)
    elif isinstance(node, list):
        for i, value in enumerate(node):
            _scan_secrets(value, f"{path}[{i}]", errors)


def validate(cfg):
    """Return a list of error strings; empty list means valid."""
    errors = []
    if not isinstance(cfg, dict):
        return ["config root must be a JSON object"]

    for field in ("slug", "display_name", "android", "admin", "branding",
                  "content", "feature_flags", "commercial"):
        if field not in cfg:
            errors.append(f"missing required field: {field}")

    if "slug" in cfg and not SLUG_RE.match(str(cfg["slug"])):
        errors.append("slug must match ^[a-z0-9][a-z0-9-]*$")
    if "display_name" in cfg and not str(cfg["display_name"]).strip():
        errors.append("display_name must be non-empty")

    android = cfg.get("android") or {}
    if not APP_ID_RE.match(str(android.get("application_id", ""))):
        errors.append("android.application_id must be a reverse-domain id, e.g. com.lawgat.prep")
    if not str(android.get("app_name", "")).strip():
        errors.append("android.app_name must be non-empty")

    if not str((cfg.get("admin") or {}).get("domain", "")).strip():
        errors.append("admin.domain must be non-empty")

    branding = cfg.get("branding") or {}
    for field in ("primary_color", "accent_color"):
        if not COLOR_RE.match(str(branding.get(field, ""))):
            errors.append(f"branding.{field} must be a #RRGGBB hex colour")

    content = cfg.get("content") or {}
    if not isinstance(content.get("demo_content"), bool):
        errors.append("content.demo_content must be a boolean")
    elif content["demo_content"] and content.get("demo_label") != DEMO_LABEL:
        errors.append("content.demo_label must be the exact approved demo wording while demo_content is true")

    flags = cfg.get("feature_flags") or {}
    if not isinstance(flags, dict) or not all(isinstance(v, bool) for v in flags.values()):
        errors.append("feature_flags must map names to booleans")

    commercial = cfg.get("commercial") or {}
    if commercial.get("model") != "one_time_setup_fee":
        errors.append("commercial.model must be 'one_time_setup_fee'")
    if commercial.get("recurring_terms") not in (
            "undecided", "monthly_licence", "feature_based", "support_retainer"):
        errors.append("commercial.recurring_terms is not an allowed value")
    if commercial.get("operating_costs_tracked_separately") is not True:
        errors.append("commercial.operating_costs_tracked_separately must be true")

    _scan_secrets(cfg, "$", errors)
    return errors


def main(argv):
    if len(argv) != 2:
        print(__doc__)
        return 2
    with open(argv[1], encoding="utf-8") as fh:
        cfg = json.load(fh)
    errors = validate(cfg)
    if errors:
        for err in errors:
            print(f"INVALID: {err}")
        return 1
    print(f"OK: {argv[1]} is a valid academy config (slug={cfg['slug']})")
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
