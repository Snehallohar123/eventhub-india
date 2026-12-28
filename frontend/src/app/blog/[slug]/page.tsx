"use client";
import Link from "next/link";
import { useParams } from "next/navigation";
import { get } from "@/lib/api";
import { useLoad } from "@/lib/hooks";
import { dateLabel } from "@/lib/format";
import type { BlogPost } from "@/lib/types";
import { Loading, Notice } from "@/components/ui";

export default function BlogPostPage() {
  const { slug } = useParams<{ slug: string }>();
  const { data, loading, error } = useLoad(() => get<BlogPost>(`/cms/blogs/${slug}`), [slug]);
  if (loading) return <Loading />;
  if (error || !data) return <Notice>{error ?? "Post not found."}</Notice>;
  return (
    <article className="mx-auto max-w-2xl">
      <Link href="/blog" className="text-sm font-semibold text-peacock">Back to blog</Link>
      <h1 className="mt-4 text-4xl font-bold leading-tight">{data.title}</h1>
      <p className="mt-2 text-muted">{data.authorName}{data.publishedAt ? ` · ${dateLabel(data.publishedAt)}` : ""}</p>
      {/* Rendered as plain text on purpose: injecting admin-authored HTML would open an XSS hole. */}
      <div className="mt-8 whitespace-pre-wrap text-lg leading-relaxed">{data.content}</div>
    </article>
  );
}
