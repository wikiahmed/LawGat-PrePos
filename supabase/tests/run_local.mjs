// Local RLS test runner: executes stub + migrations + assertions against
// PGlite (PostgreSQL compiled to WASM). No Supabase project, no network,
// no secrets. Usage: npm install && node run_local.mjs
import { readFileSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";
import { PGlite } from "@electric-sql/pglite";
import { pgcrypto } from "@electric-sql/pglite/contrib/pgcrypto";

const here = dirname(fileURLToPath(import.meta.url));
const files = [
  join(here, "00_local_stub.sql"),
  join(here, "../migrations/202612120001_identity_and_settings.sql"),
  join(here, "../migrations/202612120002_rls_policies.sql"),
  join(here, "../migrations/202612120003_access_requests.sql"),
  join(here, "rls_assertions.sql"),
];

const db = new PGlite({ extensions: { pgcrypto } });
db.onNotification((n) => console.log(n.message ?? n.payload ?? ""));

let failed = false;
for (const file of files) {
  try {
    await db.exec(readFileSync(file, "utf8"));
    console.log(`OK  ${file.split("/").slice(-2).join("/")}`);
  } catch (err) {
    failed = true;
    console.error(`FAIL ${file}: ${err.message}`);
    break;
  }
}
await db.close();
process.exit(failed ? 1 : 0);
