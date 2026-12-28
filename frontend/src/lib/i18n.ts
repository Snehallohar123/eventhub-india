import i18n from "i18next";
import { initReactI18next } from "react-i18next";
import en from "@/locales/en.json";
import hi from "@/locales/hi.json";
import mr from "@/locales/mr.json";

// Three languages wired up. To add the rest of the nine, drop a new JSON file in
// src/locales and register it here and in LANGUAGES below.
export const LANGUAGES = [
  { code: "en", label: "English" },
  { code: "hi", label: "हिन्दी" },
  { code: "mr", label: "मराठी" },
];

if (!i18n.isInitialized) {
  i18n.use(initReactI18next).init({
    resources: { en: { translation: en }, hi: { translation: hi }, mr: { translation: mr } },
    lng: "en", // always start in English so server and client HTML match; saved choice applies after mount
    fallbackLng: "en",
    interpolation: { escapeValue: false },
  });
}
export default i18n;
