import Link from "next/link";
import { academyConfig } from "@/lib/academy-config";

export default function HomePage() {
  return (
    <section>
      <h1>{academyConfig.displayName} — Academy Admin</h1>
      <p>
        Phase 1 Increment 1 shell. Authentication is not wired yet: no
        Supabase project exists for this academy, so sign-in is disabled and
        protected pages redirect to the login notice.
      </p>
      <p>
        <Link href="/login">Go to sign-in</Link>
      </p>
    </section>
  );
}
