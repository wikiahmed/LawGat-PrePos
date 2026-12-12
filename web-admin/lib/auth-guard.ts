import { redirect } from "next/navigation";

/**
 * Server-side auth guard for protected admin routes.
 *
 * STATUS: STUB — auth is NOT wired yet. There is no Supabase project for
 * this academy, so no session can exist and every protected route redirects
 * to /login. This is deliberate: the shell must not pretend to authenticate.
 *
 * TODO(Phase 1 Increment 2, after owner creates the Supabase project):
 *   1. Read NEXT_PUBLIC_SUPABASE_URL + NEXT_PUBLIC_SUPABASE_ANON_KEY from
 *      the environment (names only here; values live in the secret manager).
 *   2. Create a Supabase server client from request cookies and call
 *      supabase.auth.getUser() — never trust client-supplied role claims.
 *   3. Load public.profiles for the user; require is_active and
 *      role = 'academy_admin' (or 'instructor' where a route allows it).
 *      RLS in the database remains the enforcement layer; this guard is the
 *      route-level check, not a substitute for it.
 *   4. SUPABASE_SERVICE_ROLE_KEY stays server-only and is never imported
 *      into any client component or NEXT_PUBLIC_* variable.
 */
export async function requireAcademyAdmin(): Promise<never> {
  redirect("/login?reason=auth-not-configured");
}
