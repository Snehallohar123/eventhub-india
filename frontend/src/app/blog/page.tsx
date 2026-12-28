"use client";
import Link from "next/link";
import { get } from "@/lib/api";
import { useLoad } from "@/lib/hooks";
import { dateLabel } from "@/lib/format";
import type { BlogPost, PageResult } from "@/lib/types";
import { Empty, Loading, Notice, PageHeader } from "@/components/ui";

export default function BlogPage() {
  const { data, loading, error } = useLoad(() => get<PageResult<BlogPost>>("/cms/blogs", { size: 20 }));
  return (
    <>
      <PageHeader title="Blog" sub="Planning guides and ideas from the EventHub team." />
      {loading && <Loading />}
      {error && <Notice>{error}</Notice>}
      {data && data.content.length === 0 && <Empty title="No posts yet">Check back soon.</Empty>}
      <ul className="grid gap-6 md:grid-cols-2">
        {data?.content.map((p) => (
          <li key={p.id} className="rounded-xl2 border border-line bg-surface p-6">
            <Link href={`/blog/${p.slug}`} className="font-display text-xl font-semibold hover:text-peacock">{p.title}</Link>
            <p className="mt-1 text-sm text-muted">{p.authorName}{p.publishedAt ? ` · ${dateLabel(p.publishedAt)}` : ""}</p>
            <p className="mt-3 line-clamp-3 text-muted">{p.content}</p>
          </li>
        ))}
      </ul>
    </>
  );
}
