"use client";
import Link from "next/link";
import { Suspense } from "react";
import { useSearchParams } from "next/navigation";
import { get } from "@/lib/api";
import { useLoad } from "@/lib/hooks";
import type { VendorProfile } from "@/lib/types";
import { Empty, Loading, Notice, PageHeader, Stars } from "@/components/ui";

function CompareView() {
  const ids = useSearchParams().get("ids") ?? "";
  const { data, loading, error } = useLoad(() => get<VendorProfile[]>("/vendors/compare", { ids }), [ids]);

  if (loading) return <Loading />;
  if (error) return <Notice>{error}</Notice>;
  if (!data || data.length === 0) return <Empty title="Nothing to compare"><Link href="/search" className="text-peacock">Pick vendors from search</Link></Empty>;

  const rows: { label: string; render: (v: VendorProfile) => React.ReactNode }[] = [
    { label: "City", render: (v) => v.cityName ?? "—" },
    { label: "Rating", render: (v) => (v.avgRating ? <Stars value={v.avgRating} /> : "No ratings yet") },
    { label: "Reviews", render: (v) => v.totalReviews },
    { label: "Verification", render: (v) => (v.verificationStatus === "VERIFIED" ? "Verified" : "Not verified") },
    { label: "Address", render: (v) => v.address ?? "—" },
  ];

  return (
    <>
      <PageHeader title="Compare vendors" />
      <div className="overflow-x-auto rounded-xl2 border border-line bg-surface">
        <table className="w-full min-w-[560px] text-left text-sm">
          <thead>
            <tr className="border-b border-line">
              <th className="p-4" />
              {data.map((v) => (
                <th key={v.id} className="p-4 font-display text-base"><Link href={`/vendor/${v.id}`} className="hover:text-peacock">{v.businessName}</Link></th>
              ))}
            </tr>
          </thead>
          <tbody>
            {rows.map((r) => (
              <tr key={r.label} className="border-b border-line last:border-0">
                <th scope="row" className="p-4 font-medium text-muted">{r.label}</th>
                {data.map((v) => <td key={v.id} className="p-4">{r.render(v)}</td>)}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}

export default function ComparePage() {
  return <Suspense><CompareView /></Suspense>;
}
