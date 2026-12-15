<template>
  <div class="fullscreen bg-primary text-white text-center q-pa-md flex flex-center">
    <div>
      <div style="font-size: 24vh; line-height: 1">
        {{ t("errors.notFoundTitle") }}
      </div>
      <div class="text-h5 q-mt-md" style="opacity: 0.8">
        {{ t("errors.notFoundText") }}
      </div>
      <q-btn
        class="q-mt-xl"
        color="white"
        text-color="primary"
        unelevated
        no-caps
        to="/"
        :label="t('errors.goHome')"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { useI18n } from "vue-i18n";

const { t } = useI18n();
</script>
