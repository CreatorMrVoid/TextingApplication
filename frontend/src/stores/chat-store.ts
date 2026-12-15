import { defineStore } from "pinia";
import { ref } from "vue";
import { api, TOKEN_STORAGE_KEY } from "@/boot/axios";
import {
  topicWsService,
  type ConnectionState,
} from "@/services/websocket";
import type { MessageItem, PageResponse, Topic } from "@/types/types";

export const useChatStore = defineStore("chat", () => {
  const currentTopic = ref<Topic | null>(null);
  const messages = ref<MessageItem[]>([]);
  const loading = ref(false);
  const sending = ref(false);
  const connectionState = ref<ConnectionState>("disconnected");

  async function openTopic(topicId: string): Promise<void> {
    loading.value = true;
    messages.value = [];
    currentTopic.value = null;
    try {
      const [topicRes, messagesRes] = await Promise.all([
        api.get<Topic>(`/forum/topics/${topicId}`),
        api.get<PageResponse<MessageItem>>(`/forum/messages/${topicId}`, {
          params: { page: 0, size: 100 },
        }),
      ]);
      currentTopic.value = topicRes.data;
      messages.value = messagesRes.data.content;

      const token = localStorage.getItem(TOKEN_STORAGE_KEY);
      if (token) {
        topicWsService.connect(
          topicId,
          token,
          (incoming) => appendIfNotExists(incoming),
          (state) => {
            connectionState.value = state;
          }
        );
      }
    } finally {
      loading.value = false;
    }
  }

  async function sendMessage(topicId: string, text: string): Promise<void> {
    const trimmed = text.trim();
    if (!trimmed) return;

    sending.value = true;
    try {
      const { data } = await api.post<MessageItem>(
        `/forum/messages/${topicId}`,
        { text: trimmed }
      );
      appendIfNotExists(data);
    } finally {
      sending.value = false;
    }
  }

  function appendIfNotExists(message: MessageItem) {
    if (!messages.value.some((m) => m.id === message.id)) {
      messages.value.push(message);
    }
  }

  function closeTopic() {
    topicWsService.disconnect();
    connectionState.value = "disconnected";
    currentTopic.value = null;
    messages.value = [];
  }

  return {
    currentTopic,
    messages,
    loading,
    sending,
    connectionState,
    openTopic,
    sendMessage,
    closeTopic,
  };
});
