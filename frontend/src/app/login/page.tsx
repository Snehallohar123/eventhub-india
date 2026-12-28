"use client";
import Link from "next/link";
import { Suspense, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { useTranslation } from "react-i18next";
import { homeFor, useAuth } from "@/lib/auth";
import { errorMessage } from "@/lib/api";
import { Button, Card, Field, Input, Notice } from "@/components/ui";

function LoginForm() {
  const { t } = useTranslation();
  const { login } = useAuth();
  const router = useRouter();
  const next = useSearchParams().get("next");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setBusy(true); setError(null);
    try {
      const u = await login(email, password);
      router.push(next && next.startsWith("/") ? next : homeFor(u));
    } catch (err) { setError(errorMessage(err)); } finally { setBusy(false); }
  };

  return (
    <div className="mx-auto max-w-md">
      <h1 className="mb-6 text-3xl font-bold">{t("nav.login")}</h1>
      <Card>
        <form onSubmit={submit} className="space-y-4">
          {error && <Notice>{error}</Notice>}
          <Field label={t("auth.email")}><Input type="email" required autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} /></Field>
          <Field label={t("auth.password")}><Input type="password" required autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} /></Field>
          <Button className="w-full" disabled={busy}>{busy ? "…" : t("nav.login")}</Button>
        </form>
      </Card>
      <p className="mt-4 text-center text-sm text-muted">New here? <Link href="/register" className="font-semibold text-peacock">{t("nav.register")}</Link></p>
    </div>
  );
}

export default function LoginPage() {
  return <Suspense><LoginForm /></Suspense>;
}
