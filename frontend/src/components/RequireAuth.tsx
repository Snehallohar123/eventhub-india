"use client";
import { ReactNode, useEffect } from "react";
import { useRouter, usePathname } from "next/navigation";
import { useAuth } from "@/lib/auth";
import { Loading, Notice } from "./ui";

/** Wraps a page that needs a signed-in user, optionally restricted to certain roles. */
export default function RequireAuth({ roles, children }: { roles?: string[]; children: ReactNode }) {
  const { user, ready, hasRole } = useAuth();
  const router = useRouter();
  const path = usePathname();

  useEffect(() => {
    if (ready && !user) router.replace(`/login?next=${encodeURIComponent(path)}`);
  }, [ready, user, router, path]);

  if (!ready || !user) return <Loading />;
  if (roles && !hasRole(...roles)) {
    return <div className="mx-auto max-w-xl py-16"><Notice>You don&apos;t have access to this page with your account type.</Notice></div>;
  }
  return <>{children}</>;
}
