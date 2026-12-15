<template>
  <q-card bordered flat class="app-card full-height column justify-between">
    <q-card-section class="cursor-pointer col" @click="openChat">
      <div class="row items-center no-wrap q-mb-sm">
        <q-avatar
          size="40px"
          color="primary"
          text-color="white"
          class="q-mr-md text-weight-bold"
        >
          {{ topic.topicName.charAt(0).toUpperCase() }}
        </q-avatar>
        <div class="col ellipsis">
          <div class="text-subtitle1 text-weight-bold ellipsis">
            {{ topic.topicName }}
          </div>
          <div class="text-caption text-grey-6 ellipsis">
            {{ t("topics.createdBy", { user: topic.topicCreatorName }) }}
          </div>
        </div>
      </div>

      <p class="text-body2 q-mb-none topic-desc">
        {{ topic.topicDescription }}
      </p>
    </q-card-section>

    <q-separator />

    <q-card-actions class="q-px-md q-py-sm justify-between items-center">
      <div class="row items-center q-gutter-xs">
        <q-btn
          flat
          dense
          round
          :color="topic.liked ? 'red-5' : 'grey-6'"
          :icon="topic.liked ? 'favorite' : 'favorite_border'"
          :aria-label="topic.liked ? t('topics.unlike') : t('topics.like')"
          @click.stop="emit('like', topic.id)"
        >
          <q-tooltip>
            {{ topic.liked ? t("topics.unlike") : t("topics.like") }}
          </q-tooltip>
        </q-btn>
        <span class="text-caption text-weight-medium q-mr-sm">
          {{ topic.likesCount }}
        </span>

        <q-icon name="chat_bubble_outline" size="18px" color="grey-6" />
        <span class="text-caption text-grey-6">
          {{ t("topics.messagesCount", { count: topic.messageCount }) }}
        </span>
      </div>

      <div class="row items-center q-gutter-xs">
        <q-btn
          v-if="isOwner"
          flat
          dense
          round
          color="negative"
          icon="delete_outline"
          :aria-label="t('topics.delete')"
          @click.stop="emit('delete', topic)"
        >
          <q-tooltip>{{ t("topics.delete") }}</q-tooltip>
        </q-btn>

        <q-btn
          color="primary"
          unelevated
          dense
          no-caps
          icon-right="arrow_forward"
          :label="t('topics.openChat')"
          class="q-px-sm"
          @click="openChat"
        />
      </div>
    </q-card-actions>
  </q-card>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { useRouter } from "vue-router";
import { useI18n } from "vue-i18n";
import { useAuthStore } from "@/stores/auth-store";
import type { Topic } from "@/types/types";

const props = defineProps<{
  topic: Topic;
}>();

const emit = defineEmits<{
  like: [topicId: string];
  delete: [topic: Topic];
}>();

const router = useRouter();
const { t } = useI18n();
const authStore = useAuthStore();

const isOwner = computed(
  () => authStore.username === props.topic.topicCreatorName
);

function openChat() {
  void router.push(`/forum/messages/${props.topic.id}`);
}
</script>

<style scoped>
.topic-desc {
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.45;
}
</style>
