import { requireAcademyAdmin } from "@/lib/auth-guard";

/**
 * Access-request review queue (Phase 1 Increment 1b).
 *
 * Flow (owner decision 2026-12-12): a student submits their email; the
 * academy activates it here; only then are login credentials issued.
 * See AUTH_FLOW.md at the foundation root.
 *
 * STATUS: UI SHELL ONLY. Auth and the Supabase backend are not wired yet,
 * so requireAcademyAdmin() redirects to /login and this page is
 * unreachable. The table below shows the intended columns with an honest
 * empty state — no sample requests are fabricated — and the approve /
 * reject buttons are disabled until Increment 2 wires:
 *   1. Server-side query of public.access_requests where status='pending'
 *      (RLS already restricts select/update to academy_admin).
 *   2. Approve action (server-only): create/invite the Supabase Auth user
 *      for the request email, then update the request to approved with
 *      approved_profile_id — the database guard + audit trigger enforce
 *      reviewer, timestamp, and single-review.
 *   3. Reject action: update status to rejected (audited by trigger).
 */
export default async function AccessRequestsPage() {
  await requireAcademyAdmin();
  return (
    <section>
      <h1>Access requests</h1>
      <p>
        Students who submitted their email for activation will appear here.
        Approving a request issues their login credentials; rejecting it
        leaves them without account access. There is no open self-signup.
      </p>
      <p role="note">
        <strong>Not wired yet:</strong> auth/backend connection is pending the
        academy Supabase project, so no requests can be loaded or reviewed
        here yet.
      </p>
      <table>
        <thead>
          <tr>
            <th scope="col">Email</th>
            <th scope="col">Name</th>
            <th scope="col">Phone</th>
            <th scope="col">Message</th>
            <th scope="col">Requested</th>
            <th scope="col">Decision</th>
          </tr>
        </thead>
        <tbody>
          <tr>
            <td colSpan={6}>No pending requests loaded (backend not connected).</td>
          </tr>
        </tbody>
      </table>
      <p>
        <button type="button" disabled>
          Approve &amp; issue login
        </button>{" "}
        <button type="button" disabled>
          Reject
        </button>
      </p>
    </section>
  );
}
