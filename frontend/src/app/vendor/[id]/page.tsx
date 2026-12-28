"use client";
import { useParams, useRouter } from "next/navigation";
import { useState } from "react";
import { asList, del, errorMessage, get, post } from "@/lib/api";
import { useAuth } from "@/lib/auth";
import { useLoad } from "@/lib/hooks";
import { rupees, dateLabel } from "@/lib/format";
import type { Listing, Review, VendorPackage, VendorProfile } from "@/lib/types";
import { Button, Card, Empty, Field, Input, Loading, Notice, Select, Stars, Textarea } from "@/components/ui";

export default function VendorPage() {
  const { id } = useParams<{ id: string }>();
  const router = useRouter();
  const { user, hasRole } = useAuth();

  const vendor = useLoad(() => get<VendorProfile>(`/vendors/${id}`), [id]);
  const listings = useLoad(async () => asList<Listing>(await get(`/vendors/${id}/listings`)), [id]);
  const packages = useLoad(async () => asList<VendorPackage>(await get(`/vendors/${id}/packages`)), [id]);
  const reviews = useLoad(async () => asList<Review>(await get(`/reviews/vendor/${id}`)), [id]);

  const [pick, setPick] = useState<string>(""); // "L:<id>" or "P:<id>"
  const [qty, setQty] = useState(1);
  const [date, setDate] = useState("");
  const [notes, setNotes] = useState("");
  const [msg, setMsg] = useState<{ tone: "error" | "success"; text: string } | null>(null);
  const [busy, setBusy] = useState(false);
  const [saved, setSaved] = useState(false);

  if (vendor.loading) return <Loading />;
  if (vendor.error || !vendor.data) return <Notice>{vendor.error ?? "Vendor not found."}</Notice>;
  const v = vendor.data;

  const book = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) return router.push(`/login?next=/vendor/${id}`);
    if (!pick) return setMsg({ tone: "error", text: "Choose a service or package first." });
    setBusy(true); setMsg(null);
    try {
      const [kind, itemId] = pick.split(":");
      await post("/bookings", {
        vendorId: id, cityId: v.cityId, eventDate: date, notes: notes || undefined,
        items: [kind === "L" ? { vendorListingId: itemId, quantity: qty } : { vendorPackageId: itemId, quantity: 1 }],
      });
      setMsg({ tone: "success", text: "Request sent. The vendor has 24 hours to accept it; you'll see the status under My bookings." });
    } catch (err) { setMsg({ tone: "error", text: errorMessage(err) }); } finally { setBusy(false); }
  };

  const toggleSave = async () => {
    if (!user) return router.push(`/login?next=/vendor/${id}`);
    try { if (saved) await del(`/wishlist/${id}`); else await post(`/wishlist/${id}`); setSaved(!saved); }
    catch (err) {
      // "already in your wishlist" means it is saved; reflect that instead of showing an error
      setSaved(true); setMsg({ tone: "error", text: errorMessage(err) });
    }
  };

  const today = new Date().toISOString().slice(0, 10);

  return (
    <div className="grid gap-10 lg:grid-cols-[1fr_360px]">
      <div className="space-y-10">
        <header>
          <div className="flex flex-wrap items-center gap-3">
            <h1 className="text-3xl font-bold md:text-4xl">{v.businessName}</h1>
            {v.verificationStatus === "VERIFIED" && <span className="rounded-full bg-peacock/15 px-3 py-1 text-sm font-semibold text-peacock">Verified</span>}
          </div>
          <p className="mt-2 text-muted">{[v.cityName, v.address].filter(Boolean).join(" · ") || "Location not provided"}</p>
          <p className="mt-2">{v.avgRating ? <><Stars value={v.avgRating} /> <span className="text-muted">({v.totalReviews} reviews)</span></> : <span className="text-muted">No ratings yet</span>}</p>
        </header>

        <section>
          <h2 className="mb-4 text-2xl font-bold">Services and prices</h2>
          {listings.data && listings.data.length > 0 ? (
            <ul className="divide-y divide-line rounded-xl2 border border-line bg-surface">
              {listings.data.map((l) => (
                <li key={l.id} className="flex items-start justify-between gap-4 p-4">
                  <div><p className="font-semibold">{l.title}</p>{l.description && <p className="text-sm text-muted">{l.description}</p>}</div>
                  <p className="whitespace-nowrap font-semibold">{rupees(l.basePrice)} <span className="text-sm font-normal text-muted">/ {l.priceUnit.replace("PER_", "").toLowerCase()}</span></p>
                </li>
              ))}
            </ul>
          ) : <Empty title="No services listed yet" />}
        </section>

        {packages.data && packages.data.length > 0 && (
          <section>
            <h2 className="mb-4 text-2xl font-bold">Packages</h2>
            <div className="grid gap-4 sm:grid-cols-2">
              {packages.data.map((p) => (
                <Card key={p.id}>
                  <p className="font-display text-lg font-semibold">{p.name}</p>
                  <p className="mt-1 text-xl font-bold">{rupees(p.totalPrice)}</p>
                  <ul className="mt-3 space-y-1 text-sm text-muted">{p.items.map((i, n) => <li key={n}>{i.quantity} × {i.listingTitle}</li>)}</ul>
                </Card>
              ))}
            </div>
          </section>
        )}

        <section>
          <h2 className="mb-4 text-2xl font-bold">Reviews</h2>
          {reviews.data && reviews.data.length > 0 ? (
            <ul className="space-y-4">
              {reviews.data.map((r) => (
                <li key={r.id} className="rounded-xl2 border border-line bg-surface p-4">
                  <div className="flex items-center justify-between"><p className="font-semibold">{r.customerName}</p><Stars value={r.rating} /></div>
                  {r.comment && <p className="mt-2">{r.comment}</p>}
                  <p className="mt-2 text-xs text-muted">{dateLabel(r.createdAt)}</p>
                </li>
              ))}
            </ul>
          ) : <Empty title="No reviews yet">Only customers with a completed booking can review.</Empty>}
        </section>
      </div>

      <aside className="self-start lg:sticky lg:top-24">
        <Card>
          <h2 className="mb-4 text-xl font-bold">Request a booking</h2>
          {hasRole("VENDOR", "ADMIN", "SUPER_ADMIN") ? (
            <Notice tone="info">Booking is for customer accounts.</Notice>
          ) : (
            <form onSubmit={book} className="space-y-4">
              {msg && <Notice tone={msg.tone}>{msg.text}</Notice>}
              <Field label="Service or package">
                <Select required value={pick} onChange={(e) => setPick(e.target.value)}>
                  <option value="">Choose one</option>
                  {listings.data?.map((l) => <option key={l.id} value={`L:${l.id}`}>{l.title} — {rupees(l.basePrice)}</option>)}
                  {packages.data?.map((p) => <option key={p.id} value={`P:${p.id}`}>Package: {p.name} — {rupees(p.totalPrice)}</option>)}
                </Select>
              </Field>
              {pick.startsWith("L:") && <Field label="Quantity"><Input type="number" min={1} value={qty} onChange={(e) => setQty(Math.max(1, Number(e.target.value)))} /></Field>}
              <Field label="Event date"><Input type="date" required min={today} value={date} onChange={(e) => setDate(e.target.value)} /></Field>
              <Field label="Notes for the vendor"><Textarea rows={3} value={notes} onChange={(e) => setNotes(e.target.value)} /></Field>
              <Button className="w-full" disabled={busy}>{busy ? "Sending…" : "Send booking request"}</Button>
              <Button type="button" variant="secondary" className="w-full" onClick={toggleSave}>{saved ? "Saved — remove" : "Save for later"}</Button>
            </form>
          )}
        </Card>
      </aside>
    </div>
  );
}
