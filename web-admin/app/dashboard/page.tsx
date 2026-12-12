import Link from "next/link";
import { requireAcademyAdmin } from "@/lib/auth-guard";

/**
 * Protected dashboard placeholder. requireAcademyAdmin() currently always
 * redirects to /login because auth is not configured (see lib/auth-guard.ts);
 * the markup below is unreachable until Increment 2 wires Supabase Auth and
 * the academy_admin role check. Nothing here is presented as working.
 */
export default async function DashboardPage() {
  await requireAcademyAdmin();
  return (
    <section>
      <h1>Dashboard</h1>
      <p>Placeholder — course, student, and analytics modules arrive in later phases.</p>
      <nav>
        <ul>
          <li>
            <Link href="/access-requests">Access requests</Link> — review
            student emails awaiting academy activation.
          </li>
        </ul>
      </nav>
    </section>
  );
}
