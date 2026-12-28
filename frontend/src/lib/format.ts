export const rupees = (n: number | null | undefined) =>
  n == null ? "—" : new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 0 }).format(n);

export const dateLabel = (iso: string) =>
  new Date(iso).toLocaleDateString("en-IN", { day: "numeric", month: "short", year: "numeric" });

export const statusTone: Record<string, string> = {
  REQUESTED: "bg-marigold/25 text-ink",
  ACCEPTED: "bg-peacock/20 text-ink",
  CONFIRMED: "bg-peacock text-white",
  COMPLETED: "bg-ink/10 text-ink",
  CANCELLED: "bg-gulabi/15 text-gulabi",
  REJECTED: "bg-gulabi/15 text-gulabi",
  EXPIRED: "bg-ink/10 text-muted",
};
