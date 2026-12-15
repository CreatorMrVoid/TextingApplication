<template>
  <TopicListView mode="created" :title="t('topics.myTitle')" />
</template>

<script setup lang="ts">
import { useI18n } from "vue-i18n";
import TopicListView from "@/components/TopicListView.vue";

const { t } = useI18n();
</script>
