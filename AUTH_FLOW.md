# Auth Flow — Student Access Request + Academy Activation

Owner decision (2026-12-12): **the student provides their email, the
academy activates that email, and only then is the student given a
login/password.** There is no open self-signup access to any academy.

## The flow

1. **Student submits a request** (Android app or web form): email
   (required), full name (required), phone and message (optional).
   This inserts one `pending` row into `public.access_requests`.
   It creates **no auth user, no profile, and no session** — the student
   has no account access at this point and cannot read anything back
   (the public role has insert-only access; requests cannot be listed
   or enumerated).
2. **Academy admin reviews** the pending queue in the web admin
   (`/access-requests`). Only `academy_admin` can read or review
   requests — instructors and students see nothing (RLS-enforced).
3. **On approval**, server-side code (service role, after the admin's
   authorization check) creates the account for that email, one of:
   - **Supabase invite email** (preferred): the student receives an
     invite link and sets their own password; or
   - **Admin-set temporary password**, delivered to the student by the
     academy through its own channel, with
     `profiles.must_change_password = true` so the app forces a change
     on first login.
   The profile is created by the signup trigger with role `student` and
   `is_active = true` (role is never taken from user metadata). The
   request is then marked `approved` with `approved_profile_id`,
   `reviewed_by`, and `reviewed_at`; the database guard rejects
   approval without a linked profile and any second review, and an
   audit-log entry is written automatically.
4. **Student logs in** with email + password in the Android app.
5. **On rejection**, the request is marked `rejected` (reviewer +
   timestamp recorded, audit entry written). No account is created.
   The same email may submit a fresh request later.
6. **Duplicates:** only one *pending* request per email (case-insensitive
   unique index). A second submission while one is pending is rejected
   by the database; the UI should say "already received, awaiting
   academy review" without revealing anything else.
7. **Password reset:** standard Supabase email reset flow for activated
   students. Reset never activates a pending/rejected request.
8. **Admin MFA:** recommended as required for `academy_admin` accounts —
   **pending owner confirmation** (not yet decided/enforced).

## Abuse controls (deployment requirements)

The public insert endpoint must sit behind a captcha and per-IP /
per-email rate limiting (Edge Function or API route), with admin
alerting on volume spikes. SQL alone cannot rate-limit; this is a
launch checklist item, noted in the migration header.

## Implemented now vs pending

| Part | Status |
|---|---|
| `access_requests` schema, status lifecycle guard, audit trigger | ✅ Implemented (migration `202612120003`), tested locally |
| RLS: public insert-pending-only; admin-only read/review; student/instructor none | ✅ Implemented, 15 new assertions pass (38 total) |
| `profiles.must_change_password` flag | ✅ Column added; enforcement in app at auth wiring |
| Web admin `/access-requests` review UI | ✅ Shell with disabled actions + honest not-wired note |
| Invite-email sending / temporary-password issuance | ⏳ Pending real Supabase project (server code, Increment 2) |
| Student request form (Android/web) + captcha + rate limiting | ⏳ Pending app shell + deployment |
| Login, password reset, forced password change | ⏳ Pending Supabase Auth wiring |
| Admin MFA policy | ⏳ Pending owner confirmation |
