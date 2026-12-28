"use client";
import Link from "next/link";
import { Suspense, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { useTranslation } from "react-i18next";
import { get } from "@/lib/api";
import { useLoad } from "@/lib/hooks";
import type { City, PageResult, Service, VendorSearchResult } from "@/lib/types";
import { Empty, Field, Loading, Notice, PageHeader, Select } from "@/components/ui";
import VendorCard from "@/components/VendorCard";

function SearchView() {
  const { t } = useTranslation();
  const router = useRouter();
  const sp = useSearchParams();
  const [compare, setCompare] = useState<string[]>([]);

  const cityId = sp.get("cityId") ?? "";
  const serviceId = sp.get("serviceId") ?? "";
  const minRating = sp.get("minRating") ?? "";
  const verifiedOnly = sp.get("verifiedOnly") === "true";
  const sortBy = sp.get("sortBy") ?? "avgRating";
  const page = Number(sp.get("page") ?? 0);

  const setParam = (k: string, v: string) => {
    const q = new URLSearchParams(sp.toString());
    if (v) q.set(k, v); else q.delete(k);
    if (k !== "page") q.delete("page");
    router.replace(`/search?${q.toString()}`);
  };

  const services = useLoad(() => get<Service[]>("/catalog/services"));
  const cities = useLoad(() => get<City[]>("/catalog/cities"));
  const results = useLoad(
    () => get<PageResult<VendorSearchResult>>("/vendors/search", {
      cityId: cityId || undefined, serviceId: serviceId || undefined, minRating: minRating || undefined,
      verifiedOnly: verifiedOnly || undefined, sortBy, sortDirection: "DESC", page, size: 12,
    }),
    [cityId, serviceId, minRating, verifiedOnly, sortBy, page]
  );

  const toggleCompare = (id: string) =>
    setCompare((c) => (c.includes(id) ? c.filter((x) => x !== id) : c.length < 4 ? [...c, id] : c));

  return (
    <>
      <PageHeader title={t("search.title")} />
      <div className="grid gap-8 lg:grid-cols-[250px_1fr]">
        <aside className="space-y-4 self-start rounded-xl2 border border-line bg-surface p-5">
          <Field label={t("hero.service")}>
            <Select value={serviceId} onChange={(e) => setParam("serviceId", e.target.value)}>
              <option value="">{t("hero.anyService")}</option>
              {services.data?.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
            </Select>
          </Field>
          <Field label={t("hero.city")}>
            <Select value={cityId} onChange={(e) => setParam("cityId", e.target.value)}>
              <option value="">{t("hero.anyCity")}</option>
              {cities.data?.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </Select>
          </Field>
          <Field label={t("search.minRating")}>
            <Select value={minRating} onChange={(e) => setParam("minRating", e.target.value)}>
              <option value="">Any</option>
              <option value="3">3+</option><option value="4">4+</option><option value="4.5">4.5+</option>
            </Select>
          </Field>
          <Field label={t("search.sort")}>
            <Select value={sortBy} onChange={(e) => setParam("sortBy", e.target.value)}>
              <option value="avgRating">{t("search.rating")}</option>
              <option value="totalReviews">{t("common.reviews")}</option>
            </Select>
          </Field>
          <label className="flex items-center gap-2 text-sm">
            <input type="checkbox" checked={verifiedOnly} onChange={(e) => setParam("verifiedOnly", e.target.checked ? "true" : "")} className="h-4 w-4 accent-[rgb(var(--peacock))]" />
            {t("search.verifiedOnly")}
          </label>
        </aside>

        <section>
          {results.loading && <Loading label={t("common.loading")} />}
          {results.error && <Notice>{results.error}</Notice>}
          {results.data && results.data.content.length === 0 && <Empty title={t("search.empty")} />}
          {results.data && results.data.content.length > 0 && (
            <>
              <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-3">
                {results.data.content.map((v) => (
                  <VendorCard key={v.id} v={v} selected={compare.includes(v.id)} compareDisabled={compare.length >= 4} onToggleCompare={() => toggleCompare(v.id)} />
                ))}
              </div>
              {results.data.totalPages > 1 && (
                <div className="mt-8 flex items-center justify-center gap-3 text-sm">
                  <button className="rounded-lg border border-line px-3 py-1.5 disabled:opacity-40" disabled={page === 0} onClick={() => setParam("page", String(page - 1))}>Previous</button>
                  <span>Page {page + 1} of {results.data.totalPages}</span>
                  <button className="rounded-lg border border-line px-3 py-1.5 disabled:opacity-40" disabled={page + 1 >= results.data.totalPages} onClick={() => setParam("page", String(page + 1))}>Next</button>
                </div>
              )}
            </>
          )}
        </section>
      </div>

      {compare.length >= 2 && (
        <div className="fixed inset-x-0 bottom-0 z-20 border-t border-line bg-surface/95 px-4 py-3 backdrop-blur">
          <div className="mx-auto flex max-w-6xl items-center justify-between">
            <span className="text-sm text-muted">{compare.length} / 4 selected</span>
            <Link href={`/compare?ids=${compare.join(",")}`} className="rounded-lg bg-peacock px-4 py-2 text-sm font-semibold text-white">{t("search.compareNow", { count: compare.length })}</Link>
          </div>
        </div>
      )}
    </>
  );
}

export default function SearchPage() {
  return <Suspense><SearchView /></Suspense>;
}
