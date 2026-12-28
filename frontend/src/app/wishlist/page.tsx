"use client";
import Link from "next/link";
import { asList, del, get } from "@/lib/api";
import { useLoad } from "@/lib/hooks";
import type { WishlistEntry } from "@/lib/types";
import RequireAuth from "@/components/RequireAuth";
import { Button, Card, Empty, Loading, Notice, PageHeader, Stars } from "@/components/ui";

function Saved() {
  const { data, loading, error, reload } = useLoad(async () => asList<WishlistEntry>(await get("/wishlist")));
  return (
    <>
      <PageHeader title="Saved vendors" />
      {loading && <Loading />}
      {error && <Notice>{error}</Notice>}
      {data && data.length === 0 && <Empty title="Nothing saved yet">Use “Save for later” on a vendor page to keep them here.</Empty>}
      <div className="grid gap-4 sm:grid-cols-2">
        {data?.map((w) => (
          <Card key={w.id}>
            <Link href={`/vendor/${w.vendorId}`} className="font-display text-lg font-semibold hover:text-peacock">{w.vendorBusinessName}</Link>
            <p className="text-sm text-muted">{w.cityName ?? "—"} {w.verified && "· Verified"}</p>
            <div className="mt-1"><Stars value={w.avgRating} /></div>
            <Button variant="ghost" className="mt-3 !px-0" onClick={async () => { await del(`/wishlist/${w.vendorId}`); reload(); }}>Remove</Button>
          </Card>
        ))}
      </div>
    </>
  );
}

export default function WishlistPage() {
  return <RequireAuth><Saved /></RequireAuth>;
}
