<template>
  <q-layout view="hHh lpR fFf">
    <q-header elevated class="bg-primary text-white">
      <q-toolbar>
        <q-icon name="forum" size="26px" class="q-mr-sm" />
        <q-toolbar-title class="text-weight-bold">
          {{ t("app.title") }}
        </q-toolbar-title>
        <ThemeLangControls />
      </q-toolbar>
    </q-header>

    <q-page-container>
      <router-view />
    </q-page-container>
  </q-layout>
</template>

<script setup lang="ts">
import { useI18n } from "vue-i18n";
import ThemeLangControls from "@/components/ThemeLangControls.vue";

const { t } = useI18n();
</script>
