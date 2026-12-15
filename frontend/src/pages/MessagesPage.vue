<template>
  <q-page class="column no-wrap chat-page">
    <!-- Topic Header -->
    <q-toolbar
      :class="$q.dark.isActive ? 'bg-grey-10' : 'bg-white'"
      class="shadow-1 q-px-md"
    >
      <q-btn
        flat
        round
        dense
        icon="arrow_back"
        :aria-label="t('chat.back')"
        @click="router.push('/forum/topics')"
      >
        <q-tooltip>{{ t("chat.back") }}</q-tooltip>
      </q-btn>

      <div class="col q-ml-sm ellipsis">
        <div class="text-subtitle1 text-weight-bold ellipsis">
          {{ chatStore.currentTopic?.topicName || "..." }}
        </div>
        <div
          v-if="chatStore.currentTopic?.topicDescription"
          class="text-caption text-grey-6 ellipsis"
        >
          {{ chatStore.currentTopic.topicDescription }}
        </div>
      </div>

      <q-chip
        dense
        outline
        :color="connectionColor"
        :icon="connectionIcon"
        class="text-weight-medium"
      >
        {{ connectionLabel }}
      </q-chip>
    </q-toolbar>

    <!-- Messages Area -->
    <div ref="messagesContainer" class="col scroll q-pa-md">
      <div class="chat-content-width">
        <div v-if="chatStore.loading" class="column items-center q-py-xl">
          <q-spinner color="primary" size="40px" />
        </div>

        <div
          v-else-if="chatStore.messages.length === 0"
          class="column items-center justify-center text-center q-py-xl text-grey-6"
        >
          <q-icon name="chat_bubble_outline" size="52px" class="q-mb-sm" />
          <div>{{ t("chat.emptyMessages") }}</div>
        </div>

        <template v-else>
          <MessageBubble
            v-for="msg in chatStore.messages"
            :key="msg.id"
            :message="msg"
          />
        </template>
      </div>
    </div>

    <!-- Bottom Input -->
    <div
      :class="$q.dark.isActive ? 'bg-grey-10' : 'bg-white'"
      class="q-pa-sm q-px-md shadow-up-2"
    >
      <div class="chat-content-width">
        <MessageInput
          :sending="chatStore.sending"
          :disabled="chatStore.loading || !chatStore.currentTopic"
          @send="onSendMessage"
        />
      </div>
    </div>
  </q-page>
</template>

<script setup lang="ts">
import { ref, computed, watch, nextTick, onMounted, onUnmounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useQuasar } from "quasar";
import { useI18n } from "vue-i18n";
import MessageBubble from "@/components/MessageBubble.vue";
import MessageInput from "@/components/MessageInput.vue";
import { useChatStore } from "@/stores/chat-store";
import { extractErrorMessage } from "@/boot/axios";

const $q = useQuasar();
const route = useRoute();
const router = useRouter();
const { t } = useI18n();
const chatStore = useChatStore();

const messagesContainer = ref<HTMLElement | null>(null);
const topicId = computed(() => String(route.params.topicId || ""));

const connectionColor = computed(() => {
  if (chatStore.connectionState === "connected") return "positive";
  if (chatStore.connectionState === "connecting") return "warning";
  return "negative";
});

const connectionIcon = computed(() => {
  if (chatStore.connectionState === "connected") return "wifi";
  if (chatStore.connectionState === "connecting") return "sync";
  return "wifi_off";
});

const connectionLabel = computed(() => {
  if (chatStore.connectionState === "connected") return t("chat.connected");
  if (chatStore.connectionState === "connecting") return t("chat.connecting");
  return t("chat.disconnected");
});

async function scrollToBottom() {
  await nextTick();
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight;
  }
}

async function initTopic(id: string) {
  if (!id) return;
  try {
    await chatStore.openTopic(id);
    await scrollToBottom();
  } catch (err) {
    $q.notify({
      type: "negative",
      message: extractErrorMessage(err),
    });
    await router.replace("/forum/topics");
  }
}

async function onSendMessage(text: string) {
  try {
    await chatStore.sendMessage(topicId.value, text);
    await scrollToBottom();
  } catch (err) {
    $q.notify({
      type: "negative",
      message: extractErrorMessage(err),
    });
  }
}

watch(
  () => chatStore.messages.length,
  () => {
    void scrollToBottom();
  }
);

watch(topicId, (newId) => {
  if (newId) {
    void initTopic(newId);
  }
});

onMounted(() => {
  void initTopic(topicId.value);
});

onUnmounted(() => {
  chatStore.closeTopic();
});
</script>

<style scoped>
.chat-page {
  height: calc(100vh - 50px);
}

.chat-content-width {
  max-width: 860px;
  margin: 0 auto;
  width: 100%;
}
</style>
