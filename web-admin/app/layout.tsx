import type { Metadata } from "next";
import type { ReactNode } from "react";
import { DemoBanner } from "@/components/DemoBanner";
import { academyConfig } from "@/lib/academy-config";

export const metadata: Metadata = {
  title: `${academyConfig.displayName} — Academy Admin`,
};

export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang="en">
      <body style={{ margin: 0, fontFamily: "system-ui, sans-serif" }}>
        <DemoBanner demoContent={academyConfig.demoContent} />
        <main style={{ maxWidth: 960, margin: "0 auto", padding: "2rem 1rem" }}>
          {children}
        </main>
      </body>
    </html>
  );
}
