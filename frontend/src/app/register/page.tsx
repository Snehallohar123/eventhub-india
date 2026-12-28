"use client";
import Link from "next/link";
import { useState } from "react";
import { useRouter } from "next/navigation";
import { useTranslation } from "react-i18next";
import { homeFor, useAuth } from "@/lib/auth";
import { errorMessage } from "@/lib/api";
import { Button, Card, Field, Input, Notice, Select } from "@/components/ui";

export default function RegisterPage() {
  const { t } = useTranslation();
  const { register } = useAuth();
  const router = useRouter();
  const [form, setForm] = useState({ fullName: "", email: "", phone: "", password: "", role: "CUSTOMER" as "CUSTOMER" | "VENDOR" });
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const set = (k: keyof typeof form) => (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setBusy(true); setError(null);
    try {
      const u = await register(form);
      // A new vendor still has to submit their business profile before they can be listed.
      router.push(form.role === "VENDOR" ? "/vendor-dashboard" : homeFor(u));
    } catch (err) { setError(errorMessage(err)); } finally { setBusy(false); }
  };

  return (
    <div className="mx-auto max-w-md">
      <h1 className="mb-6 text-3xl font-bold">{t("nav.register")}</h1>
      <Card>
        <form onSubmit={submit} className="space-y-4">
          {error && <Notice>{error}</Notice>}
          <Field label={t("auth.role")}>
            <Select value={form.role} onChange={set("role")}>
              <option value="CUSTOMER">{t("auth.asCustomer")}</option>
              <option value="VENDOR">{t("auth.asVendor")}</option>
            </Select>
          </Field>
          <Field label={t("auth.fullName")}><Input required autoComplete="name" value={form.fullName} onChange={set("fullName")} /></Field>
          <Field label={t("auth.email")}><Input type="email" required autoComplete="email" value={form.email} onChange={set("email")} /></Field>
          <Field label={t("auth.phone")} hint="10-digit Indian mobile number, starting with 6–9">
            <Input inputMode="numeric" required pattern="[6-9][0-9]{9}" maxLength={10} autoComplete="tel" value={form.phone} onChange={set("phone")} />
          </Field>
          <Field label={t("auth.password")} hint="At least 8 characters">
            <Input type="password" required minLength={8} autoComplete="new-password" value={form.password} onChange={set("password")} />
          </Field>
          <Button className="w-full" disabled={busy}>{busy ? "…" : t("nav.register")}</Button>
        </form>
      </Card>
      <p className="mt-4 text-center text-sm text-muted">Already have an account? <Link href="/login" className="font-semibold text-peacock">{t("nav.login")}</Link></p>
    </div>
  );
}
