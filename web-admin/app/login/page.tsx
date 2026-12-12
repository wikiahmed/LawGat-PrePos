/**
 * Login page UI only. The form is disabled on purpose: submitting it must
 * not simulate authentication. It becomes functional in Increment 2 once
 * the academy's Supabase project exists and the auth policy (email vs
 * phone/OTP, invite-only vs self-signup, admin MFA) is decided by the owner.
 */
export default function LoginPage() {
  return (
    <section>
      <h1>Academy Admin Sign-In</h1>
      <p role="note">
        Sign-in is not available yet — auth wiring is pending creation of this
        academy&apos;s Supabase project. No credentials are accepted or stored
        by this page.
      </p>
      <form aria-disabled="true">
        <label style={{ display: "block", marginBottom: "1rem" }}>
          Email
          <input
            type="email"
            name="email"
            autoComplete="username"
            disabled
            style={{ display: "block", marginTop: "0.25rem", padding: "0.5rem", width: 320 }}
          />
        </label>
        <label style={{ display: "block", marginBottom: "1rem" }}>
          Password
          <input
            type="password"
            name="password"
            autoComplete="current-password"
            disabled
            style={{ display: "block", marginTop: "0.25rem", padding: "0.5rem", width: 320 }}
          />
        </label>
        <button type="submit" disabled>
          Sign in (not yet available)
        </button>
      </form>
    </section>
  );
}
