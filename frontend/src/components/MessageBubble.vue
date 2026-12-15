<template>
  <q-chat-message
    :name="message.writer"
    :text="[message.text]"
    :stamp="formattedTime"
    :sent="isOwn"
    :bg-color="bgColor"
    :text-color="textColor"
    class="q-mb-sm"
  />
</template>

<script setup lang="ts">
import { computed } from "vue";
import { useQuasar } from "quasar";
import { useI18n } from "vue-i18n";
import { useAuthStore } from "@/stores/auth-store";
import type { MessageItem } from "@/types/types";

const props = defineProps<{
  message: MessageItem;
}>();

const $q = useQuasar();
const { locale } = useI18n();
const authStore = useAuthStore();

const isOwn = computed(() => props.message.writer === authStore.username);

const bgColor = computed(() => {
  if (isOwn.value) {
    return "primary";
  }
  return $q.dark.isActive ? "grey-9" : "grey-3";
});

const textColor = computed(() => {
  if (isOwn.value) {
    return "white";
  }
  return $q.dark.isActive ? "white" : "grey-10";
});

const formattedTime = computed(() => {
  if (!props.message.createdAt) return "";
  const date = new Date(props.message.createdAt);
  if (Number.isNaN(date.getTime())) return "";
  return new Intl.DateTimeFormat(locale.value === "tr" ? "tr-TR" : "en-US", {
    hour: "2-digit",
    minute: "2-digit",
    day: "2-digit",
    month: "short",
  }).format(date);
});
</script>
