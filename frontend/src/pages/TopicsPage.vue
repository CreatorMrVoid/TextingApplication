<template>
  <TopicListView mode="all" :title="t('topics.allTitle')" searchable />
</template>

<script setup lang="ts">
import { useI18n } from "vue-i18n";
import TopicListView from "@/components/TopicListView.vue";

const { t } = useI18n();
</script>
