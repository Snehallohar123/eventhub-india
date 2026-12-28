"use client";
import { ReactNode, useEffect } from "react";
import i18n from "@/lib/i18n";
import { AuthProvider } from "@/lib/auth";

export default function Providers({ children }: { children: ReactNode }) {
  useEffect(() => {
    const saved = localStorage.getItem("eh_lang");
    if (saved && saved !== i18n.language) i18n.changeLanguage(saved);
  }, []);
  return <AuthProvider>{children}</AuthProvider>;
}
