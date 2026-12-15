<template>
  <TopicListView mode="liked" :title="t('topics.likedTitle')" />
</template>

<script setup lang="ts">
import { useI18n } from "vue-i18n";
import TopicListView from "@/components/TopicListView.vue";

const { t } = useI18n();
</script>
