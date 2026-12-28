"use client";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { useTranslation } from "react-i18next";
import { get } from "@/lib/api";
import { useLoad } from "@/lib/hooks";
import type { City, EventCategory, PageResult, Service, VendorSearchResult } from "@/lib/types";
import { Select } from "@/components/ui";
import VendorCard from "@/components/VendorCard";

export default function Home() {
  const { t } = useTranslation();
  const router = useRouter();
  const [serviceId, setServiceId] = useState("");
  const [cityId, setCityId] = useState("");

  const services = useLoad(() => get<Service[]>("/catalog/services"));
  const cities = useLoad(() => get<City[]>("/catalog/cities"));
  const categories = useLoad(() => get<EventCategory[]>("/catalog/event-categories"));
  const top = useLoad(() => get<PageResult<VendorSearchResult>>("/vendors/search", { size: 6, sortBy: "avgRating", sortDirection: "DESC" }));

  const submit = (e: React.FormEvent) => {
    e.preventDefault();
    const q = new URLSearchParams();
    if (serviceId) q.set("serviceId", serviceId);
    if (cityId) q.set("cityId", cityId);
    router.push(`/search?${q.toString()}`);
  };

  return (
    <div className="space-y-16">
      <section className="rounded-xl2 bg-[#1B1B3A] px-6 py-12 text-white md:px-12 md:py-16">
        <h1 className="max-w-3xl text-4xl font-extrabold leading-[1.1] md:text-6xl">{t("hero.title")}</h1>
        <p className="mt-5 max-w-xl text-lg text-white/75">{t("hero.sub")}</p>

        <form onSubmit={submit} className="mt-10 grid gap-3 rounded-xl2 bg-white p-3 text-[#1B1B3A] md:grid-cols-[1fr_1fr_auto]">
          <label className="block">
            <span className="sr-only">{t("hero.service")}</span>
            <Select value={serviceId} onChange={(e) => setServiceId(e.target.value)} className="!border-transparent !bg-[#F7F6FB] !text-[#1B1B3A]">
              <option value="">{t("hero.service")} — {t("hero.anyService")}</option>
              {services.data?.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
            </Select>
          </label>
          <label className="block">
            <span className="sr-only">{t("hero.city")}</span>
            <Select value={cityId} onChange={(e) => setCityId(e.target.value)} className="!border-transparent !bg-[#F7F6FB] !text-[#1B1B3A]">
              <option value="">{t("hero.city")} — {t("hero.anyCity")}</option>
              {cities.data?.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </Select>
          </label>
          <button className="rounded-lg bg-marigold px-6 py-2.5 font-semibold text-[#1B1B3A] hover:brightness-105">{t("hero.go")}</button>
        </form>
      </section>

      {categories.data && categories.data.length > 0 && (
        <section>
          <h2 className="text-2xl font-bold">{t("home.eventTypes")}</h2>
          <p className="mt-1 text-muted">{t("home.eventTypesSub")}</p>
          <ul className="mt-6 flex flex-wrap gap-3">
            {categories.data.map((c) => (
              <li key={c.id}>
                <Link href={`/planner?category=${c.id}`} className="block rounded-full border border-line bg-surface px-5 py-2.5 font-medium hover:border-peacock hover:text-peacock">{c.name}</Link>
              </li>
            ))}
          </ul>
        </section>
      )}

      {top.data && top.data.content.length > 0 && (
        <section>
          <h2 className="mb-6 text-2xl font-bold">{t("home.featured")}</h2>
          <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
            {top.data.content.map((v) => <VendorCard key={v.id} v={v} />)}
          </div>
        </section>
      )}
    </div>
  );
}
