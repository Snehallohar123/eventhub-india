"use client";
import Link from "next/link";
import { useState } from "react";
import { asList, errorMessage, get, patch, post } from "@/lib/api";
import { useAuth } from "@/lib/auth";
import { useLoad } from "@/lib/hooks";
import { payForBooking } from "@/lib/razorpay";
import { dateLabel, rupees, statusTone } from "@/lib/format";
import type { Booking } from "@/lib/types";
import RequireAuth from "@/components/RequireAuth";
import { Button, Card, Empty, Field, Loading, Notice, PageHeader, Select, Textarea } from "@/components/ui";

function Bookings() {
  const { user } = useAuth();
  const { data, loading, error, reload } = useLoad(async () => asList<Booking>(await get("/bookings/mine")));
  const [msg, setMsg] = useState<{ tone: "error" | "success"; text: string } | null>(null);
  const [reviewing, setReviewing] = useState<string | null>(null);
  const [rating, setRating] = useState("5");
  const [comment, setComment] = useState("");

  const run = async (fn: () => Promise<unknown>, ok: string) => {
    setMsg(null);
    try { await fn(); setMsg({ tone: "success", text: ok }); await reload(); } catch (e) { setMsg({ tone: "error", text: errorMessage(e) }); }
  };

  return (
    <>
      <PageHeader title="My bookings" action={<Link href="/search" className="rounded-lg bg-peacock px-4 py-2 text-sm font-semibold text-white">Find vendors</Link>} />
      {msg && <div className="mb-4"><Notice tone={msg.tone}>{msg.text}</Notice></div>}
      {loading && <Loading />}
      {error && <Notice>{error}</Notice>}
      {data && data.length === 0 && <Empty title="No bookings yet">Find a vendor, send a request, and it will show up here with its status.</Empty>}

      <ul className="space-y-4">
        {data?.map((b) => {
          const due = b.advanceAmount && b.advanceAmount > 0 ? b.advanceAmount : b.totalAmount;
          return (
            <li key={b.id}>
              <Card>
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div>
                    <Link href={`/vendor/${b.vendorId}`} className="font-display text-xl font-semibold hover:text-peacock">{b.vendorBusinessName}</Link>
                    <p className="text-sm text-muted">{dateLabel(b.eventDate)}{b.cityName ? ` · ${b.cityName}` : ""}</p>
                  </div>
                  <span className={`rounded-full px-3 py-1 text-xs font-semibold ${statusTone[b.status] ?? "bg-ink/10"}`}>{b.status}</span>
                </div>
                <ul className="mt-3 text-sm text-muted">{b.items.map((i, n) => <li key={n}>{i.quantity} × {i.title}</li>)}</ul>
                <p className="mt-3 text-lg font-bold">{rupees(b.totalAmount)}</p>

                <div className="mt-4 flex flex-wrap gap-2">
                  {b.status === "ACCEPTED" && (
                    <Button onClick={() => run(() => payForBooking(b.id, due, { name: user?.fullName ?? "", email: user?.email ?? "" }), "Payment received. Your booking is confirmed once the bank confirms it.")}>
                      Pay {rupees(due)}
                    </Button>
                  )}
                  {(b.status === "REQUESTED" || b.status === "ACCEPTED") && (
                    <Button variant="secondary" onClick={() => confirm("Cancel this booking?") && run(() => patch(`/bookings/${b.id}/cancel`), "Booking cancelled.")}>Cancel booking</Button>
                  )}
                  {b.status === "COMPLETED" && <Button variant="secondary" onClick={() => setReviewing(reviewing === b.id ? null : b.id)}>Write a review</Button>}
                </div>

                {reviewing === b.id && (
                  <form className="mt-4 space-y-3 border-t border-line pt-4" onSubmit={(e) => { e.preventDefault(); run(async () => { await post("/reviews", { bookingId: b.id, rating: Number(rating), comment }); setReviewing(null); setComment(""); }, "Review posted."); }}>
                    <Field label="Rating"><Select value={rating} onChange={(e) => setRating(e.target.value)}>{[5, 4, 3, 2, 1].map((n) => <option key={n} value={n}>{n} star{n > 1 ? "s" : ""}</option>)}</Select></Field>
                    <Field label="Comment"><Textarea rows={3} value={comment} onChange={(e) => setComment(e.target.value)} /></Field>
                    <Button>Post review</Button>
                  </form>
                )}
              </Card>
            </li>
          );
        })}
      </ul>
    </>
  );
}

export default function DashboardPage() {
  return <RequireAuth><Bookings /></RequireAuth>;
}
