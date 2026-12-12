# Phase 1 Increment 1 Report — Foundation Scaffolding (2026-12-12)

Local-only scaffolding in `hidden_files/phase1-foundation/`. Nothing was
pushed, no external account was created or touched, `repo-ready` was not
modified, and no secrets exist anywhere in this tree (env vars by name only).

## What was built

### 1. Supabase migrations (`supabase/migrations/`)
- `202612120001_identity_and_settings.sql` — `app_role` enum
  (academy_admin/instructor/student); `profiles` linked to `auth.users`
  (cascade delete); `academy_settings` singleton (branding jsonb,
  demo_content flag, exact approved demo label as default, feature flags);
  append-only `audit_log`; `current_role()` / `is_admin()` SECURITY DEFINER
  helpers with pinned empty `search_path`; `handle_new_user()` trigger that
  always creates a **student** profile — role is never taken from
  user-supplied metadata.
- `202612120002_rls_policies.sql` — RLS enabled deny-by-default on all three
  tables; anon revoked. Policies: users read own profile; instructor/admin
  read all profiles; profile insert/delete admin-only (admin cannot delete
  self); settings readable by authenticated, writable by admin, no delete;
  audit log admin-read, insert only as self, no update/delete policy or
  grant, plus triggers that raise on any audit UPDATE/DELETE. A guard
  trigger stops non-admins changing their own role/is_active/email
  (column-level rule RLS alone cannot express).

### 2. RLS tests (`supabase/tests/`)
- `rls_assertions.sql` — 23 dependency-free assertions (cross-user denial,
  self-escalation denial, metadata role-claim ignored, instructor/admin
  scope, forged audit actor denied, audit immutability, anon denied, …).
- `rls_test.sql` — pgTAP equivalent for `supabase test db` on a real project.
- `00_local_stub.sql` — local-only fake of the Supabase auth surface.
  **Never apply to a real Supabase database.**
- `run_local.mjs` + README with both run paths.

### 3. Academy config (`config/`)
- `academy.schema.json` (JSON Schema 2020-12), `lawgat-prep.academy.json`
  example (com.lawgat.prep, demo label exact, feature flags off until their
  phases, setup-fee model, recurring undecided, costs tracked separately).
- `validate_academy_config.py` — dependency-free validator; also rejects
  secret-looking keys and non-exact demo label while demo_content is true.
- 6 unit tests.

### 4. Provisioning dry-run (`provisioning/`)
- `provision_academy.py` refuses to run without `--dry-run` (exit 2),
  validates the config, prints the 10-step plan (isolated Supabase project,
  migrations, RLS gate, settings seed, private buckets, auth config,
  web-admin deploy with env var **names**, Android flavour, first admin
  invite, central registry record). No API calls, no secrets.
- 4 unit tests.

### 5. Web admin shell (`web-admin/`)
- Next.js 15 + TypeScript: root layout with persistent exact-wording
  `DemoBanner`, home page, disabled login form that states auth is pending,
  `/dashboard` behind `requireAcademyAdmin()` server guard stub that always
  redirects to `/login?reason=auth-not-configured` until Increment 2.
  **Auth does not work yet and is not presented as working.**
- `.env.example` with variable names only.

## What was actually tested (commands + results)
| Check | Command | Result |
|---|---|---|
| Migrations + RLS | `cd supabase/tests && node run_local.mjs` (PGlite = PostgreSQL WASM; no local Postgres/Docker on this machine) | exit 0 — stub, both migrations, all 23 assertions passed |
| Config validator | `python3 config/validate_academy_config.py config/lawgat-prep.academy.json` | OK |
| Config tests | `python3 -m unittest discover -s config` | 6 tests OK |
| Provisioning tests | `python3 -m unittest discover -s provisioning/tests` | 4 tests OK |
| Provisioning refusal | `provision_academy.py --config …` (no flag) | REFUSED, exit 2 |
| Provisioning plan | `provision_academy.py --config … --dry-run` | 10-step plan printed |
| Web typecheck | `npm run typecheck` | pass |
| Web build | `npm run build` | pass (routes /, /login, /dashboard) |
| Web runtime | `npm run start` + curl | `/` 200; `/dashboard` 307 → `/login?reason=auth-not-configured`; login HTML contains exact demo banner wording |
| Secret scan | grep for JWT-shaped/service-role values | clean |

`node_modules`/`.next` were removed after testing; `package-lock.json` kept.

## Limitations (honest)
- RLS was executed on PGlite with a stubbed auth surface, **not** on a real
  Supabase project. The pgTAP suite must pass via `supabase test db` on the
  real project before any user is invited — that gate is in the plan.
- Audit immutability holds for API roles; a database superuser could drop
  the trigger. That is an operations/access control, not an RLS guarantee.
- Web admin has no working auth, no Supabase client, static example config.
- Provisioning creates nothing; real run needs owner-created Supabase
  account/project and secret-manager wiring.
- Binary assets (icons/logo/wrapper jar) still absent from the GitHub repo;
  Android shell work must not ship placeholder branding.

## Next increment (Increment 2 — Android shell + auth wiring)
1. Android: persistent demo banner from config, **remove one-tap in-app
   admin entry**, branded shell from academy config.
2. Supabase Auth client in Android + web admin (after owner decisions below
   and owner-created project); wire `requireAcademyAdmin()` to real session
   + profile role check.
3. Push foundation to the repo (monorepo layout decision) with CI for
   migrations/RLS tests + web build alongside existing Android CI.
4. Provision two throwaway test academies and run cross-academy isolation
   tests (Phase 1 acceptance).

## Decisions needed from owner
1. **Auth policy:** email/password vs phone/OTP; invite-only vs self-signup;
   academy-admin MFA required or optional?
2. **Supabase account:** owner creates the account (and first project when
   ready), chooses plan + region; keys go to the secret manager / secure
   flow — **never shared in chat**.
3. Monorepo layout confirmation before pushing this foundation to GitHub.

## Increment 1b — Student access-request + academy activation (2026-12-12)

Owner decision: student provides email → academy activates that email →
student is given login/password. No open self-signup access. Full flow:
`AUTH_FLOW.md`.

### Built
- Migration `202612120003_access_requests.sql` — `access_requests`
  (email format check, one pending per email case-insensitive, status
  enum pending/approved/rejected, reviewed_by/at, approved_profile_id);
  `profiles.must_change_password` for temporary-password issuance.
  Guard trigger: requests born pending/unreviewed, single review only
  (pending→approved/rejected), submitted details immutable, reviewer =
  caller, approval requires linked profile, rejection cannot link one.
  Audit trigger writes `access_request.approved/rejected` entries.
  RLS deny-by-default: anon INSERT pending only (no read grant — no
  enumeration), academy_admin select/update, student/instructor zero
  rows, no delete for anyone. Captcha + rate-limit requirement noted in
  migration header (deployment control, not SQL).
- Tests extended: +15 plain assertions (anon submit OK, duplicate
  pending denied, pre-approved denied, invalid email denied, anon read
  denied, student/instructor read+review denied, admin read/approve/
  reject, approval-without-profile denied, double-review denied, audit
  entries written, re-apply after rejection) and +10 pgTAP tests
  (plan 20).
- Web admin `/access-requests` server page: pending-queue UI shell,
  approve/reject buttons disabled with honest not-wired note, no
  fabricated sample data; nav link from `/dashboard`. Guard still
  redirects to login until auth wiring.
- `AUTH_FLOW.md` — exact flow, rejection/duplicate/reset paths,
  implemented-vs-pending table. Admin MFA: skipped during development per owner 2026-12-12; mandatory Phase 7 hardening.
  confirmation.

### Tested
| Check | Result |
|---|---|
| `node supabase/tests/run_local.mjs` (PGlite, stub + 3 migrations) | exit 0 — **38/38 assertions pass** (23 Increment 1 + 15 Increment 1b) |
| Web `npm run typecheck` / `npm run build` | pass; routes /, /login, /dashboard, /access-requests |
| Web runtime curl | `/access-requests` 307 → `/login?reason=auth-not-configured`; `/dashboard` same |
| Secret scan | clean (only `service_role` role-name mentions in comments/stub) |

`node_modules`/`.next` removed after testing. Nothing pushed, no
external accounts, no secrets.

### Still pending (honest)
- Invite-email sending / temporary-password issuance, student request
  form + captcha/rate limiting, login/reset/forced-change enforcement:
  all need the real Supabase project + Increment 2 wiring.
- pgTAP suite (plan 20) must pass on the real project before inviting
  users; locally only the plain-assertion suite was executed.
- Owner: admin MFA required or optional? Supabase account/plan/region;
  monorepo layout before push. Auth policy otherwise decided
  (email + academy activation, no open self-signup).
