"use client";
import { get } from "@/lib/api";
import { useLoad } from "@/lib/hooks";
import type { Faq } from "@/lib/types";
import { Empty, Loading, Notice, PageHeader } from "@/components/ui";

export default function FaqPage() {
  const { data, loading, error } = useLoad(() => get<Faq[]>("/cms/faqs"));
  return (
    <div className="mx-auto max-w-2xl">
      <PageHeader title="Questions people ask" />
      {loading && <Loading />}
      {error && <Notice>{error}</Notice>}
      {data && data.length === 0 && <Empty title="No questions yet" />}
      <div className="divide-y divide-line rounded-xl2 border border-line bg-surface">
        {data?.map((f) => (
          <details key={f.id} className="group p-5">
            <summary className="cursor-pointer list-none font-semibold marker:content-none">{f.question}</summary>
            <p className="mt-3 whitespace-pre-wrap text-muted">{f.answer}</p>
          </details>
        ))}
      </div>
    </div>
  );
}
