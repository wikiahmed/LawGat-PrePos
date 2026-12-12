#!/usr/bin/env python3
"""Dry-run provisioning plan for one academy environment.

Increment 1 is deliberately plan-only: this script NEVER calls any API and
refuses to run without --dry-run. It validates the academy config, then
prints the exact steps/resources a real provisioning run WOULD create, with
environment variables named only (values come from the secret manager at
provisioning time and are never printed, stored, or accepted here).

Usage:
  provision_academy.py --config config/lawgat-prep.academy.json --dry-run
"""
import argparse
import json
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent.parent / "config"))
from validate_academy_config import validate  # noqa: E402

MIGRATIONS = [
    "202612120001_identity_and_settings.sql",
    "202612120002_rls_policies.sql",
]
STORAGE_BUCKETS = ["branding", "course-media", "student-uploads"]
# Names only. Values are provisioned into the secret manager / hosting env
# by the real run; the service-role key must never reach any client build.
ENV_VAR_NAMES = [
    "NEXT_PUBLIC_SUPABASE_URL",
    "NEXT_PUBLIC_SUPABASE_ANON_KEY",
    "SUPABASE_SERVICE_ROLE_KEY",  # server-only
    "ACADEMY_SLUG",
]


def build_plan(cfg):
    """Return the ordered list of provisioning steps for a valid config."""
    slug = cfg["slug"]
    steps = [
        f"Create isolated Supabase project 'academy-{slug}' "
        "(own database, auth, storage; region/plan = owner decision, not set here)",
        "Apply SQL migrations in order: " + ", ".join(MIGRATIONS),
        "Verify RLS: run supabase/tests/rls_test.sql against the new project "
        "(must pass before any user is invited)",
        "Seed academy_settings singleton from config "
        f"(slug={slug}, demo_content={str(cfg['content']['demo_content']).lower()}, "
        "branding + feature flags from config)",
        "Create private storage buckets: " + ", ".join(STORAGE_BUCKETS)
        + " (signed-URL access only; no public buckets)",
        "Configure Supabase Auth: email/password (policy pending owner decision: "
        "email vs phone/OTP, invite-only vs self-signup, admin MFA); "
        "disable public sign-up until that decision is made",
        f"Deploy web admin shell to {cfg['admin']['domain']} with env vars by name: "
        + ", ".join(ENV_VAR_NAMES),
        f"Configure Android build flavour: application_id={cfg['android']['application_id']}, "
        f"app_name={cfg['android']['app_name']!r}, branding from config, demo banner "
        "driven by content.demo_content",
        "Create first academy_admin via server-side invite (never self-registered "
        "with a role; profiles default to student and are promoted by an admin)",
        "Record deployment in central platform registry (slug, versions, "
        "migration level, config hash) — no student data leaves the academy DB",
    ]
    return steps


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--config", required=True, help="path to academy config JSON")
    parser.add_argument(
        "--dry-run", action="store_true",
        help="required acknowledgement: print the plan, create nothing")
    args = parser.parse_args(argv)

    if not args.dry_run:
        print("REFUSED: provisioning is dry-run only in Phase 1 Increment 1. "
              "Re-run with --dry-run to print the plan; nothing was created.")
        return 2

    cfg = json.loads(pathlib.Path(args.config).read_text(encoding="utf-8"))
    errors = validate(cfg)
    if errors:
        for err in errors:
            print(f"INVALID CONFIG: {err}")
        return 1

    print(f"DRY RUN — provisioning plan for academy '{cfg['slug']}' "
          f"({cfg['display_name']}). Nothing will be created.\n")
    for i, step in enumerate(build_plan(cfg), 1):
        print(f"{i:2d}. {step}")
    print("\nNo API calls made. No secrets read, printed, or stored.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
