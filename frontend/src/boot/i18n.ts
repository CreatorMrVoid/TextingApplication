import { defineBoot } from "@quasar/app-vite";
import { createI18n } from "vue-i18n";
import { messages, type AppLocale } from "@/i18n";

const LOCALE_STORAGE_KEY = "app_locale";

function resolveInitialLocale(): AppLocale {
  const saved = localStorage.getItem(LOCALE_STORAGE_KEY);
  if (saved === "tr" || saved === "en") {
    return saved;
  }
  const browserLang = navigator.language?.toLowerCase() ?? "tr";
  return browserLang.startsWith("tr") ? "tr" : "en";
}

export const i18n = createI18n({
  legacy: false,
  locale: resolveInitialLocale(),
  fallbackLocale: "en",
  messages,
});

export function setAppLocale(locale: AppLocale) {
  i18n.global.locale.value = locale;
  localStorage.setItem(LOCALE_STORAGE_KEY, locale);
  document.documentElement.lang = locale;
}

export default defineBoot(({ app }) => {
  document.documentElement.lang = i18n.global.locale.value;
  app.use(i18n);
});
