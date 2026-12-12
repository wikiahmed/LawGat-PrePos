/**
 * Persistent, non-dismissible demo banner (owner-approved exact wording,
 * DEMO_LABEL_SPEC.md). Shown on every admin page while the deployment's
 * content pack is demo; driven by config, never hard-coded per page.
 */
export const DEMO_LABEL =
  "DEMO VERSION — This content is for demonstration only. It is not official LAW-GAT material and has not been approved by the academy.";

export function DemoBanner({ demoContent }: { demoContent: boolean }) {
  if (!demoContent) return null;
  return (
    <div
      role="note"
      style={{
        background: "#7c2d12",
        color: "#fff7ed",
        padding: "0.6rem 1rem",
        fontWeight: 600,
        textAlign: "center",
      }}
    >
      {DEMO_LABEL}
    </div>
  );
}
