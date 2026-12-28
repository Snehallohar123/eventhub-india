"use client";
import Link from "next/link";
import { useState } from "react";
import { asList, errorMessage, get, patch, post } from "@/lib/api";
import { useLoad } from "@/lib/hooks";
import { dateLabel, rupees, statusTone } from "@/lib/format";
import type { Booking, City, Listing, Service, VendorProfile } from "@/lib/types";
import RequireAuth from "@/components/RequireAuth";
import { Button, Card, Empty, Field, Input, Loading, Notice, PageHeader, Select, Textarea } from "@/components/ui";

interface OfferedService { id: string; serviceId: string; serviceName: string }

function RegisterProfile({ onDone }: { onDone: () => void }) {
  const cities = useLoad(() => get<City[]>("/catalog/cities"));
  const [f, setF] = useState({ businessName: "", cityId: "", address: "", gstNumber: "", panNumber: "" });
  const [error, setError] = useState<string | null>(null);
  const set = (k: keyof typeof f) => (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => setF({ ...f, [k]: e.target.value });
  return (
    <Card className="mx-auto max-w-lg">
      <h2 className="mb-1 text-xl font-bold">Set up your business</h2>
      <p className="mb-4 text-sm text-muted">An admin reviews every new vendor before they appear in search.</p>
      <form className="space-y-4" onSubmit={async (e) => { e.preventDefault(); setError(null); try { await post("/vendors/register", { ...f, cityId: f.cityId || null, gstNumber: f.gstNumber || null, panNumber: f.panNumber || null }); onDone(); } catch (err) { setError(errorMessage(err)); } }}>
        {error && <Notice>{error}</Notice>}
        <Field label="Business name"><Input required value={f.businessName} onChange={set("businessName")} /></Field>
        <Field label="City"><Select required value={f.cityId} onChange={set("cityId")}><option value="">Choose a city</option>{cities.data?.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}</Select></Field>
        <Field label="Address"><Input value={f.address} onChange={set("address")} /></Field>
        <div className="grid grid-cols-2 gap-3">
          <Field label="GST number"><Input value={f.gstNumber} onChange={set("gstNumber")} /></Field>
          <Field label="PAN number"><Input value={f.panNumber} onChange={set("panNumber")} /></Field>
        </div>
        <Button className="w-full">Submit for review</Button>
      </form>
    </Card>
  );
}

function Setup({ vendorId }: { vendorId: string }) {
  const catalog = useLoad(() => get<Service[]>("/catalog/services"));
  const offered = useLoad(async () => asList<OfferedService>(await get(`/vendors/${vendorId}/services`)), [vendorId]);
  const listings = useLoad(async () => asList<Listing>(await get(`/vendors/${vendorId}/listings`)), [vendorId]);
  const [serviceId, setServiceId] = useState("");
  const [l, setL] = useState({ vendorServiceId: "", title: "", description: "", basePrice: "", priceUnit: "PER_EVENT" });
  const [msg, setMsg] = useState<{ tone: "error" | "success"; text: string } | null>(null);

  return (
    <div className="grid gap-6 md:grid-cols-2">
      <Card>
        <h3 className="mb-3 text-lg font-bold">Services you offer</h3>
        <ul className="mb-4 space-y-1 text-sm">{offered.data?.map((o) => <li key={o.id}>• {o.serviceName}</li>)}{offered.data?.length === 0 && <li className="text-muted">None yet.</li>}</ul>
        <form className="flex gap-2" onSubmit={async (e) => { e.preventDefault(); try { await post("/vendors/me/services", { serviceId }); setServiceId(""); offered.reload(); setMsg(null); } catch (err) { setMsg({ tone: "error", text: errorMessage(err) }); } }}>
          <Select required value={serviceId} onChange={(e) => setServiceId(e.target.value)}><option value="">Add a service</option>{catalog.data?.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}</Select>
          <Button>Add</Button>
        </form>
      </Card>

      <Card>
        <h3 className="mb-3 text-lg font-bold">Price list</h3>
        <ul className="mb-4 space-y-1 text-sm">{listings.data?.map((x) => <li key={x.id}>{x.title} — {rupees(x.basePrice)}</li>)}{listings.data?.length === 0 && <li className="text-muted">No listings yet. Customers can only book listed services.</li>}</ul>
        <form className="space-y-3" onSubmit={async (e) => { e.preventDefault(); try { await post("/vendors/me/listings", { ...l, basePrice: Number(l.basePrice) }); setL({ ...l, title: "", description: "", basePrice: "" }); listings.reload(); setMsg({ tone: "success", text: "Listing added." }); } catch (err) { setMsg({ tone: "error", text: errorMessage(err) }); } }}>
          <Select required value={l.vendorServiceId} onChange={(e) => setL({ ...l, vendorServiceId: e.target.value })}><option value="">For which service?</option>{offered.data?.map((o) => <option key={o.id} value={o.id}>{o.serviceName}</option>)}</Select>
          <Input required placeholder="Title, e.g. Wedding photography" value={l.title} onChange={(e) => setL({ ...l, title: e.target.value })} />
          <Textarea rows={2} placeholder="Short description" value={l.description} onChange={(e) => setL({ ...l, description: e.target.value })} />
          <div className="grid grid-cols-2 gap-2">
            <Input required type="number" min={0} placeholder="Price (₹)" value={l.basePrice} onChange={(e) => setL({ ...l, basePrice: e.target.value })} />
            <Select value={l.priceUnit} onChange={(e) => setL({ ...l, priceUnit: e.target.value })}>
              {["PER_EVENT", "PER_DAY", "PER_PLATE", "PER_HOUR", "PER_PIECE"].map((u) => <option key={u} value={u}>{u.replace("PER_", "per ").toLowerCase()}</option>)}
            </Select>
          </div>
          <Button className="w-full">Add listing</Button>
        </form>
      </Card>
      {msg && <div className="md:col-span-2"><Notice tone={msg.tone}>{msg.text}</Notice></div>}
    </div>
  );
}

function VendorBookings() {
  const { data, loading, error, reload } = useLoad(async () => asList<Booking>(await get("/bookings/vendor")));
  const [msg, setMsg] = useState<string | null>(null);
  const act = async (fn: () => Promise<unknown>) => { setMsg(null); try { await fn(); await reload(); } catch (e) { setMsg(errorMessage(e)); } };

  return (
    <section>
      <h2 className="mb-4 text-2xl font-bold">Booking requests</h2>
      {msg && <div className="mb-4"><Notice>{msg}</Notice></div>}
      {loading && <Loading />}
      {error && <Notice>{error}</Notice>}
      {data && data.length === 0 && <Empty title="No bookings yet">Once you&apos;re verified and have listings, requests from customers show up here. Requests expire after 24 hours if you don&apos;t respond.</Empty>}
      <ul className="space-y-4">
        {data?.map((b) => (
          <li key={b.id}>
            <Card>
              <div className="flex flex-wrap items-start justify-between gap-3">
                <div><p className="font-display text-lg font-semibold">{b.customerName}</p><p className="text-sm text-muted">{dateLabel(b.eventDate)}{b.cityName ? ` · ${b.cityName}` : ""}</p></div>
                <span className={`rounded-full px-3 py-1 text-xs font-semibold ${statusTone[b.status] ?? "bg-ink/10"}`}>{b.status}</span>
              </div>
              <ul className="mt-3 text-sm text-muted">{b.items.map((i, n) => <li key={n}>{i.quantity} × {i.title}</li>)}</ul>
              {b.notes && <p className="mt-2 text-sm">“{b.notes}”</p>}
              <p className="mt-3"><strong className="text-lg">{rupees(b.totalAmount)}</strong>{b.vendorPayoutAmount != null && <span className="ml-3 text-sm text-muted">Your payout {rupees(b.vendorPayoutAmount)}</span>}</p>
              <div className="mt-4 flex flex-wrap gap-2">
                {b.status === "REQUESTED" && <>
                  <Button onClick={() => act(() => patch(`/bookings/${b.id}/accept`))}>Accept</Button>
                  <Button variant="danger" onClick={() => { const reason = prompt("Reason for declining (the customer will see this):"); if (reason) act(() => patch(`/bookings/${b.id}/reject`, { reason })); }}>Decline</Button>
                </>}
                {b.status === "CONFIRMED" && <Button onClick={() => act(() => patch(`/bookings/${b.id}/complete`))}>Mark completed</Button>}
              </div>
            </Card>
          </li>
        ))}
      </ul>
    </section>
  );
}

function Desk() {
  const profile = useLoad(() => get<VendorProfile>("/vendors/me").catch(() => null));
  if (profile.loading) return <Loading />;
  if (!profile.data) return <><PageHeader title="Vendor desk" /><RegisterProfile onDone={profile.reload} /></>;
  const p = profile.data;
  return (
    <div className="space-y-10">
      <PageHeader title={p.businessName} sub={p.cityName ?? undefined} action={<Link href={`/vendor/${p.id}`} className="text-sm font-semibold text-peacock">View public page</Link>} />
      {p.verificationStatus === "PENDING" && <Notice tone="info">Your business is waiting for admin review. You can add services and prices now; you appear in search once approved.</Notice>}
      {p.verificationStatus === "REJECTED" && <Notice>Your business was not approved. Update your details and contact support.</Notice>}
      <Setup vendorId={p.id} />
      <VendorBookings />
    </div>
  );
}

export default function VendorDashboardPage() {
  return <RequireAuth roles={["VENDOR"]}><Desk /></RequireAuth>;
}
