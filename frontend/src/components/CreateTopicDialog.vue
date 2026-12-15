<template>
  <q-dialog
    :model-value="modelValue"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <q-card style="width: 100%; max-width: 460px" class="app-card">
      <q-card-section class="row items-center q-pb-none">
        <div class="text-h6 text-weight-bold">{{ t("topics.createTitle") }}</div>
        <q-space />
        <q-btn flat round dense icon="close" v-close-popup />
      </q-card-section>

      <q-form @submit.prevent="onSubmit">
        <q-card-section class="q-gutter-md q-pt-md">
          <q-input
            v-model="name"
            :label="t('topics.nameLabel')"
            outlined
            dense
            autofocus
            counter
            maxlength="120"
            :rules="[
              (val: string) => Boolean(val?.trim()) || t('auth.rules.required'),
              (val: string) =>
                val.trim().length >= 2 || t('topics.rules.nameMin'),
              (val: string) =>
                val.trim().length <= 120 || t('topics.rules.nameMax'),
            ]"
          />

          <q-input
            v-model="description"
            :label="t('topics.descriptionLabel')"
            type="textarea"
            rows="3"
            outlined
            dense
            counter
            maxlength="500"
            :rules="[
              (val: string) => Boolean(val?.trim()) || t('auth.rules.required'),
              (val: string) =>
                val.trim().length >= 2 || t('topics.rules.descMin'),
              (val: string) =>
                val.trim().length <= 500 || t('topics.rules.descMax'),
            ]"
          />
        </q-card-section>

        <q-card-actions align="right" class="q-pa-md q-pt-none">
          <q-btn
            flat
            no-caps
            :label="t('topics.cancel')"
            v-close-popup
            :disable="submitting"
          />
          <q-btn
            type="submit"
            color="primary"
            unelevated
            no-caps
            :label="t('topics.create')"
            :loading="submitting"
          />
        </q-card-actions>
      </q-form>
    </q-card>
  </q-dialog>
</template>

<script setup lang="ts">
import { ref, watch } from "vue";
import { useQuasar } from "quasar";
import { useI18n } from "vue-i18n";
import { useTopicStore } from "@/stores/topic-store";
import { extractErrorMessage } from "@/boot/axios";

const props = defineProps<{
  modelValue: boolean;
}>();

const emit = defineEmits<{
  "update:modelValue": [value: boolean];
  created: [];
}>();

const $q = useQuasar();
const { t } = useI18n();
const topicStore = useTopicStore();

const name = ref("");
const description = ref("");
const submitting = ref(false);

watch(
  () => props.modelValue,
  (isOpen) => {
    if (isOpen) {
      name.value = "";
      description.value = "";
    }
  }
);

async function onSubmit() {
  submitting.value = true;
  try {
    await topicStore.createTopic(name.value, description.value);
    $q.notify({
      type: "positive",
      message: t("topics.createSuccess"),
    });
    emit("update:modelValue", false);
    emit("created");
  } catch (err) {
    $q.notify({
      type: "negative",
      message: extractErrorMessage(err),
    });
  } finally {
    submitting.value = false;
  }
}
</script>
