# RLS tests

Two equivalent suites; keep them in sync when policies change.

## Local (no Supabase project) — executed for Increment 1
`rls_assertions.sql` is dependency-free plain SQL: every check raises
`FAIL: ...` on violation. `run_local.mjs` runs stub + migrations +
assertions against PGlite (PostgreSQL in WASM):

```sh
cd supabase/tests
npm install
node run_local.mjs   # exit 0 = all assertions passed
```

`00_local_stub.sql` fakes the Supabase auth surface (`auth.users`,
`auth.uid()`, anon/authenticated/service_role roles) for plain PostgreSQL.
**Never apply the stub to a real Supabase database.**

With a local PostgreSQL instead:
```sh
psql "$DATABASE_URL" -v ON_ERROR_STOP=1 \
  -f 00_local_stub.sql \
  -f ../migrations/202612120001_identity_and_settings.sql \
  -f ../migrations/202612120002_rls_policies.sql \
  -f rls_assertions.sql
```

## Real Supabase project (pgTAP)
Once the owner has created the academy project and linked the CLI
(`supabase link --project-ref <ref>`; keys stay in the secret manager,
never in chat or git):

```sh
supabase db push        # applies ../migrations
supabase test db        # runs rls_test.sql (pgTAP, rolls back)
```

The pgTAP suite must pass on the real project before any user is invited;
the local PGlite run does not substitute for that gate.
