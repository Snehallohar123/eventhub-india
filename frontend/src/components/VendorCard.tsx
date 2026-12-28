"use client";
import Link from "next/link";
import { useTranslation } from "react-i18next";
import { rupees } from "@/lib/format";
import type { VendorSearchResult } from "@/lib/types";
import { Stars } from "./ui";

export default function VendorCard({ v, selected, onToggleCompare, compareDisabled }: {
  v: VendorSearchResult; selected?: boolean; onToggleCompare?: () => void; compareDisabled?: boolean;
}) {
  const { t } = useTranslation();
  return (
    <article className="flex flex-col overflow-hidden rounded-xl2 border border-line bg-surface">
      <Link href={`/vendor/${v.id}`} className="block">
        {/* Remote cover image: plain <img> so you don't have to whitelist Cloudinary in next.config */}
        {v.coverImageUrl ? (
          // eslint-disable-next-line @next/next/no-img-element
          <img src={v.coverImageUrl} alt="" className="h-44 w-full object-cover" loading="lazy" />
        ) : (
          <div className="flex h-44 items-center justify-center bg-peacock/10 font-display text-4xl font-bold text-peacock" aria-hidden>
            {v.businessName.charAt(0)}
          </div>
        )}
      </Link>
      <div className="flex flex-1 flex-col gap-1 p-4">
        <Link href={`/vendor/${v.id}`} className="font-display text-lg font-semibold leading-snug hover:text-peacock">{v.businessName}</Link>
        <p className="text-sm text-muted">{v.cityName ?? "—"}</p>
        <div className="mt-1 flex flex-wrap items-center gap-x-3 text-sm">
          {v.avgRating ? <><Stars value={v.avgRating} /><span className="text-muted">({v.totalReviews} {t("common.reviews")})</span></> : <span className="text-muted">{t("common.noRating")}</span>}
          {v.verificationStatus === "VERIFIED" && <span className="rounded-full bg-peacock/15 px-2 py-0.5 text-xs font-semibold text-peacock">{t("common.verified")}</span>}
        </div>
        <p className="mt-2 text-sm">
          {v.startingPrice != null ? <>{t("common.from")} <strong>{rupees(v.startingPrice)}</strong></> : <span className="text-muted">{t("common.priceOnRequest")}</span>}
        </p>
        {onToggleCompare && (
          <label className="mt-auto flex items-center gap-2 pt-3 text-sm">
            <input type="checkbox" checked={!!selected} disabled={compareDisabled && !selected} onChange={onToggleCompare} className="h-4 w-4 accent-[rgb(var(--peacock))]" />
            {t("search.compare")}
          </label>
        )}
      </div>
    </article>
  );
}
