"use client";
import Link from "next/link";
import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { useRouter } from "next/navigation";
import { useAuth } from "@/lib/auth";
import { LANGUAGES } from "@/lib/i18n";

export default function Navbar() {
  const { t, i18n } = useTranslation();
  const { user, logout, hasRole } = useAuth();
  const router = useRouter();
  const [dark, setDark] = useState(false);
  const [open, setOpen] = useState(false);

  useEffect(() => setDark(document.documentElement.classList.contains("dark")), []);

  const toggleTheme = () => {
    const next = !dark;
    document.documentElement.classList.toggle("dark", next);
    localStorage.setItem("eh_theme", next ? "dark" : "light");
    setDark(next);
  };
  const setLang = (code: string) => { i18n.changeLanguage(code); localStorage.setItem("eh_lang", code); };

  const links = [
    { href: "/search", label: t("nav.search"), show: true },
    { href: "/planner", label: t("nav.planner"), show: !user || hasRole("CUSTOMER") },
    { href: "/dashboard", label: t("nav.dashboard"), show: hasRole("CUSTOMER") },
    { href: "/wishlist", label: t("nav.wishlist"), show: hasRole("CUSTOMER") },
    { href: "/vendor-dashboard", label: t("nav.vendorDashboard"), show: hasRole("VENDOR") },
    { href: "/admin", label: t("nav.admin"), show: hasRole("ADMIN", "SUPER_ADMIN") },
    { href: "/blog", label: t("nav.blog"), show: true },
    { href: "/faq", label: t("nav.faq"), show: true },
  ].filter((l) => l.show);

  return (
    <header className="sticky top-0 z-30 border-b border-line bg-paper/90 backdrop-blur">
      <nav className="mx-auto flex max-w-6xl items-center gap-6 px-4 py-3" aria-label="Main">
        <Link href="/" className="font-display text-xl font-extrabold tracking-tight">
          Event<span className="text-marigold">Hub</span>
        </Link>

        <ul className="hidden flex-1 items-center gap-5 text-sm font-medium md:flex">
          {links.map((l) => (
            <li key={l.href}><Link href={l.href} className="text-muted hover:text-ink">{l.label}</Link></li>
          ))}
        </ul>

        <div className="ml-auto flex items-center gap-2 md:ml-0">
          <select aria-label="Language" value={i18n.language} onChange={(e) => setLang(e.target.value)}
            className="rounded-lg border border-line bg-surface px-2 py-1.5 text-sm">
            {LANGUAGES.map((l) => <option key={l.code} value={l.code}>{l.label}</option>)}
          </select>
          <button onClick={toggleTheme} aria-label={dark ? "Switch to light mode" : "Switch to dark mode"}
            className="rounded-lg border border-line bg-surface px-2.5 py-1.5 text-sm">{dark ? "Light" : "Dark"}</button>

          {user ? (
            <button onClick={async () => { await logout(); router.push("/"); }}
              className="hidden rounded-lg px-3 py-1.5 text-sm font-semibold text-peacock hover:bg-peacock/10 md:block">{t("nav.logout")}</button>
          ) : (
            <>
              <Link href="/login" className="hidden px-2 text-sm font-semibold md:block">{t("nav.login")}</Link>
              <Link href="/register" className="hidden rounded-lg bg-peacock px-3 py-1.5 text-sm font-semibold text-white md:block">{t("nav.register")}</Link>
            </>
          )}
          <button className="rounded-lg border border-line bg-surface px-2.5 py-1.5 text-sm md:hidden" aria-expanded={open}
            onClick={() => setOpen(!open)}>Menu</button>
        </div>
      </nav>

      {open && (
        <ul className="border-t border-line px-4 py-3 text-sm font-medium md:hidden">
          {links.map((l) => (
            <li key={l.href}><Link href={l.href} onClick={() => setOpen(false)} className="block py-2">{l.label}</Link></li>
          ))}
          {user ? (
            <li><button className="py-2 text-peacock" onClick={async () => { setOpen(false); await logout(); router.push("/"); }}>{t("nav.logout")}</button></li>
          ) : (
            <>
              <li><Link href="/login" onClick={() => setOpen(false)} className="block py-2">{t("nav.login")}</Link></li>
              <li><Link href="/register" onClick={() => setOpen(false)} className="block py-2">{t("nav.register")}</Link></li>
            </>
          )}
        </ul>
      )}
    </header>
  );
}
