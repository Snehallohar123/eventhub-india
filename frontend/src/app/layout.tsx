import type { Metadata } from "next";
import { Bricolage_Grotesque, Hind } from "next/font/google";
import "./globals.css";
import Providers from "@/components/Providers";
import Navbar from "@/components/Navbar";

// Bricolage for headings; Hind for body because it also carries Devanagari (Hindi/Marathi).
const display = Bricolage_Grotesque({ subsets: ["latin"], variable: "--font-display", display: "swap" });
const body = Hind({ subsets: ["latin", "devanagari"], weight: ["400", "500", "600", "700"], variable: "--font-body", display: "swap" });

export const metadata: Metadata = {
  title: "EventHub India — find and book verified event vendors",
  description: "Compare, book and pay verified decorators, caterers, photographers and venues across India.",
};

// Runs before first paint so there is no light-to-dark flash.
const themeScript = `try{var t=localStorage.getItem('eh_theme');if(t==='dark'||(!t&&matchMedia('(prefers-color-scheme: dark)').matches))document.documentElement.classList.add('dark')}catch(e){}`;

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en" className={`${display.variable} ${body.variable}`} suppressHydrationWarning>
      <head><script dangerouslySetInnerHTML={{ __html: themeScript }} /></head>
      <body>
        <Providers>
          <Navbar />
          <main className="mx-auto min-h-[70vh] max-w-6xl px-4 py-10">{children}</main>
          <footer className="border-t border-line py-8 text-center text-sm text-muted">
            © {new Date().getFullYear()} EventHub India
          </footer>
        </Providers>
      </body>
    </html>
  );
}
