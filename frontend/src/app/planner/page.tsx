"use client";
import Link from "next/link";
import { Suspense, useState } from "react";
import { useSearchParams } from "next/navigation";
import { asList, errorMessage, get, post } from "@/lib/api";
import { useLoad } from "@/lib/hooks";
import { dateLabel, rupees } from "@/lib/format";
import type { City, EventCategory, GeneratedPlan, PlanSummary } from "@/lib/types";
import RequireAuth from "@/components/RequireAuth";
import { Button, Card, Field, Input, Notice, PageHeader, Select, Stars } from "@/components/ui";

function PlannerView() {
  const preset = useSearchParams().get("category") ?? "";
  const categories = useLoad(() => get<EventCategory[]>("/catalog/event-categories"));
  const cities = useLoad(() => get<City[]>("/catalog/cities"));
  const plans = useLoad(async () => asList<PlanSummary>(await get("/planner/plans/mine")));

  const [form, setForm] = useState({ eventCategoryId: preset, cityId: "", eventDate: "", budgetTotal: "", guestCount: "", title: "", createPlan: true });
  const [result, setResult] = useState<GeneratedPlan | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const set = (k: keyof typeof form) => (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) =>
    setForm({ ...form, [k]: e.target.type === "checkbox" ? (e.target as HTMLInputElement).checked : e.target.value });

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setBusy(true); setError(null);
    try {
      const r = await post<GeneratedPlan>("/planner/ai/generate-plan", {
        eventCategoryId: form.eventCategoryId, cityId: form.cityId || null, eventDate: form.eventDate,
        budgetTotal: Number(form.budgetTotal), guestCount: form.guestCount ? Number(form.guestCount) : null,
        title: form.title || null, createPlan: form.createPlan,
      });
      setResult(r);
      if (r.createdPlanId) plans.reload();
    } catch (err) { setError(errorMessage(err)); } finally { setBusy(false); }
  };

  const today = new Date().toISOString().slice(0, 10);

  return (
    <>
      <PageHeader title="Event planner" sub="Tell us the basics. You get a budget split, a countdown of what to book when, and vendors worth contacting." />
      <div className="grid gap-8 lg:grid-cols-[380px_1fr]">
        <Card className="self-start">
          <form onSubmit={submit} className="space-y-4">
            {error && <Notice>{error}</Notice>}
            <Field label="Event type">
              <Select required value={form.eventCategoryId} onChange={set("eventCategoryId")}>
                <option value="">Choose one</option>
                {categories.data?.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </Select>
            </Field>
            <Field label="Plan name (optional)"><Input value={form.title} onChange={set("title")} placeholder="e.g. Riya's wedding" /></Field>
            <Field label="City">
              <Select value={form.cityId} onChange={set("cityId")}>
                <option value="">Anywhere</option>
                {cities.data?.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </Select>
            </Field>
            <Field label="Event date"><Input type="date" required min={today} value={form.eventDate} onChange={set("eventDate")} /></Field>
            <Field label="Total budget (₹)"><Input type="number" required min={1} value={form.budgetTotal} onChange={set("budgetTotal")} /></Field>
            <Field label="Expected guests"><Input type="number" min={1} value={form.guestCount} onChange={set("guestCount")} /></Field>
            <label className="flex items-center gap-2 text-sm">
              <input type="checkbox" checked={form.createPlan} onChange={set("createPlan")} className="h-4 w-4 accent-[rgb(var(--peacock))]" />
              Save this as a plan
            </label>
            <Button className="w-full" disabled={busy}>{busy ? "Building your plan…" : "Build my plan"}</Button>
          </form>
        </Card>

        <div className="space-y-8">
          {!result && plans.data && plans.data.length > 0 && (
            <section>
              <h2 className="mb-3 text-xl font-bold">Your saved plans</h2>
              <ul className="space-y-3">
                {plans.data.map((p) => (
                  <li key={p.id} className="flex items-center justify-between rounded-xl2 border border-line bg-surface p-4">
                    <div><p className="font-semibold">{p.title ?? p.eventCategoryName}</p><p className="text-sm text-muted">{dateLabel(p.eventDate)} · {p.cityName ?? "Any city"}</p></div>
                    <p className="text-sm text-muted">{p.daysUntilEvent >= 0 ? `${p.daysUntilEvent} days to go` : "Past"}</p>
                  </li>
                ))}
              </ul>
            </section>
          )}

          {result && (
            <>
              {result.createdPlanId && <Notice tone="success">Plan saved. You can find it under your saved plans next time.</Notice>}
              <section>
                <h2 className="mb-3 text-xl font-bold">Where the budget goes</h2>
                <ul className="space-y-3">
                  {result.budgetEstimate.lines.map((l) => (
                    <li key={l.categoryLabel}>
                      <div className="flex justify-between text-sm"><span className="font-medium">{l.categoryLabel}</span><span>{rupees(l.suggestedAmount)} <span className="text-muted">({l.percentOfBudget}%)</span></span></div>
                      <div className="mt-1 h-2 overflow-hidden rounded-full bg-line" role="presentation"><div className="h-full rounded-full bg-peacock" style={{ width: `${l.percentOfBudget * 2.5}%` }} /></div>
                      {l.perGuestAmount != null && <p className="mt-1 text-xs text-muted">About {rupees(l.perGuestAmount)} per guest</p>}
                    </li>
                  ))}
                </ul>
              </section>

              <section>
                <h2 className="mb-3 text-xl font-bold">What to do, and by when</h2>
                <ol className="space-y-2">
                  {result.timeline.milestones.map((m, i) => (
                    <li key={i} className="flex items-start gap-4 rounded-lg border border-line bg-surface p-3">
                      <span className={`w-28 shrink-0 text-sm font-semibold ${m.overdue ? "text-gulabi" : "text-peacock"}`}>{dateLabel(m.targetDate)}</span>
                      <span>{m.task}{m.overdue && <span className="ml-2 text-xs text-gulabi">date has passed</span>}</span>
                    </li>
                  ))}
                </ol>
              </section>

              {result.topVendors.length > 0 && (
                <section>
                  <h2 className="mb-3 text-xl font-bold">Vendors to start with</h2>
                  <ul className="grid gap-3 sm:grid-cols-2">
                    {result.topVendors.map((v) => (
                      <li key={v.vendorId} className="rounded-xl2 border border-line bg-surface p-4">
                        <Link href={`/vendor/${v.vendorId}`} className="font-display font-semibold hover:text-peacock">{v.businessName}</Link>
                        <p className="text-sm text-muted">{v.cityName ?? "—"}{v.verified ? " · Verified" : ""}</p>
                        <p className="mt-1 text-sm"><Stars value={v.avgRating} /> <span className="text-muted">match {v.matchScore}/100</span></p>
                      </li>
                    ))}
                  </ul>
                </section>
              )}
            </>
          )}
        </div>
      </div>
    </>
  );
}

export default function PlannerPage() {
  return <RequireAuth roles={["CUSTOMER"]}><Suspense><PlannerView /></Suspense></RequireAuth>;
}
