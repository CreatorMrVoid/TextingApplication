<template>
  <q-form class="row items-end q-gutter-sm no-wrap" @submit.prevent="handleSend">
    <q-input
      v-model="text"
      class="col"
      outlined
      dense
      autogrow
      maxlength="2000"
      :placeholder="t('chat.placeholder')"
      :disable="disabled"
      @keydown.enter.exact.prevent="handleSend"
    />

    <q-btn
      type="submit"
      color="primary"
      unelevated
      round
      icon="send"
      :loading="sending"
      :disable="disabled || !text.trim()"
      :aria-label="t('chat.send')"
    >
      <q-tooltip>{{ t("chat.send") }}</q-tooltip>
    </q-btn>
  </q-form>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { useI18n } from "vue-i18n";

const props = defineProps<{
  sending?: boolean;
  disabled?: boolean;
}>();

const emit = defineEmits<{
  send: [text: string];
}>();

const { t } = useI18n();
const text = ref("");

function handleSend() {
  const value = text.value.trim();
  if (!value || props.sending || props.disabled) return;
  emit("send", value);
  text.value = "";
}
</script>
