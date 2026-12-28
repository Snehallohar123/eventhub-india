"use client";
import { useState } from "react";
import { asList, errorMessage, get, patch, put } from "@/lib/api";
import { useLoad } from "@/lib/hooks";
import type { PendingVendor } from "@/lib/types";
import RequireAuth from "@/components/RequireAuth";
import { Button, Card, Empty, Field, Input, Loading, Notice, PageHeader } from "@/components/ui";

function Panel() {
  const pending = useLoad(async () => asList<PendingVendor>(await get("/admin/vendors/pending")));
  const commission = useLoad(async () => {
    const d = await get<Record<string, unknown>>("/admin/config/commission");
    return String(d?.commissionPercent ?? d?.value ?? "");
  });
  const [pct, setPct] = useState<string | null>(null);
  const [msg, setMsg] = useState<{ tone: "error" | "success"; text: string } | null>(null);

  const run = async (fn: () => Promise<unknown>, ok: string) => {
    try { await fn(); setMsg({ tone: "success", text: ok }); await pending.reload(); } catch (e) { setMsg({ tone: "error", text: errorMessage(e) }); }
  };

  return (
    <>
      <PageHeader title="Admin" />
      {msg && <div className="mb-6"><Notice tone={msg.tone}>{msg.text}</Notice></div>}

      <section className="mb-12">
        <h2 className="mb-4 text-2xl font-bold">Vendors waiting for review</h2>
        {pending.loading && <Loading />}
        {pending.error && <Notice>{pending.error}</Notice>}
        {pending.data && pending.data.length === 0 && <Empty title="Nothing to review">New vendor sign-ups appear here.</Empty>}
        <ul className="space-y-3">
          {pending.data?.map((v) => (
            <li key={v.id}>
              <Card className="flex flex-wrap items-center justify-between gap-3">
                <div><p className="font-display text-lg font-semibold">{v.businessName}</p><p className="text-sm text-muted">{[v.cityName, v.gstNumber && `GST ${v.gstNumber}`, v.panNumber && `PAN ${v.panNumber}`].filter(Boolean).join(" · ") || "No details provided"}</p></div>
                <div className="flex gap-2">
                  <Button onClick={() => run(() => patch(`/admin/vendors/${v.id}/approve`), `${v.businessName} approved.`)}>Approve</Button>
                  <Button variant="danger" onClick={() => { const reason = prompt("Reason for rejecting (the vendor will see this):"); if (reason) run(() => patch(`/admin/vendors/${v.id}/reject`, { reason }), `${v.businessName} rejected.`); }}>Reject</Button>
                </div>
              </Card>
            </li>
          ))}
        </ul>
      </section>

      <section>
        <h2 className="mb-4 text-2xl font-bold">Commission</h2>
        <Card className="max-w-md">
          <form className="space-y-3" onSubmit={(e) => { e.preventDefault(); run(() => put("/admin/config/commission", { commissionPercent: pct ?? commission.data }), "Commission saved."); commission.reload(); }}>
            <Field label="Default commission (%)" hint="Between 0 and 100">
              <Input type="number" step="0.1" min={0} max={100} value={pct ?? commission.data ?? ""} onChange={(e) => setPct(e.target.value)} />
            </Field>
            <Button>Save commission</Button>
          </form>
        </Card>
      </section>
    </>
  );
}

export default function AdminPage() {
  return <RequireAuth roles={["ADMIN", "SUPER_ADMIN"]}><Panel /></RequireAuth>;
}
