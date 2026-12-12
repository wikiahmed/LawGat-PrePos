/**
 * Per-academy config for this deployment.
 *
 * Increment 1: static example values mirroring
 * config/lawgat-prep.academy.json. At provisioning time this is generated
 * from the validated academy config; secrets are never part of it.
 */
export const academyConfig = {
  slug: "lawgat-prep",
  displayName: "LawGAT Prep",
  demoContent: true,
} as const;
