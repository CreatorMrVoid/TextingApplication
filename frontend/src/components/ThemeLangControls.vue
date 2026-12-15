<template>
  <div class="row items-center q-gutter-xs">
    <q-btn-toggle
      v-model="currentLocale"
      flat
      dense
      no-caps
      rounded
      toggle-color="amber-4"
      color="white"
      text-color="grey-4"
      size="sm"
      :options="[
        { label: 'TR', value: 'tr' },
        { label: 'EN', value: 'en' },
      ]"
      :aria-label="t('app.language')"
      @update:model-value="onLocaleChange"
    />

    <q-btn
      flat
      round
      dense
      :icon="$q.dark.isActive ? 'light_mode' : 'dark_mode'"
      :aria-label="$q.dark.isActive ? t('app.lightMode') : t('app.darkMode')"
      @click="toggleDarkMode"
    >
      <q-tooltip>
        {{ $q.dark.isActive ? t("app.lightMode") : t("app.darkMode") }}
      </q-tooltip>
    </q-btn>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useQuasar } from "quasar";
import { useI18n } from "vue-i18n";
import { setAppLocale } from "@/boot/i18n";
import type { AppLocale } from "@/i18n";

const DARK_STORAGE_KEY = "app_dark_mode";

const $q = useQuasar();
const { t, locale } = useI18n();
const currentLocale = ref<AppLocale>((locale.value as AppLocale) || "tr");

onMounted(() => {
  const savedDark = localStorage.getItem(DARK_STORAGE_KEY);
  if (savedDark === "true") {
    $q.dark.set(true);
  } else if (savedDark === "false") {
    $q.dark.set(false);
  }
});

function toggleDarkMode() {
  const next = !$q.dark.isActive;
  $q.dark.set(next);
  localStorage.setItem(DARK_STORAGE_KEY, String(next));
}

function onLocaleChange(val: AppLocale) {
  setAppLocale(val);
}
</script>
