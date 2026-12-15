import { defineStore } from "pinia";
import { ref } from "vue";
import { api } from "@/boot/axios";
import type { PageResponse, Topic } from "@/types/types";

export type TopicListMode = "all" | "created" | "liked";

export const useTopicStore = defineStore("topics", () => {
  const topics = ref<Topic[]>([]);
  const loading = ref(false);
  const page = ref(1); // 1-indexed for QPagination
  const pageSize = ref(12);
  const totalPages = ref(1);
  const totalElements = ref(0);
  const searchQuery = ref("");

  async function fetchTopics(
    mode: TopicListMode,
    targetPage = 1,
    query = ""
  ): Promise<void> {
    loading.value = true;
    try {
      const endpoint =
        mode === "created"
          ? "/forum/topics/created"
          : mode === "liked"
            ? "/forum/topics/liked"
            : "/forum/topics";

      const params: Record<string, string | number> = {
        page: Math.max(targetPage - 1, 0),
        size: pageSize.value,
      };
      if (mode === "all" && query.trim()) {
        params.q = query.trim();
      }

      const { data } = await api.get<PageResponse<Topic>>(endpoint, { params });
      topics.value = data.content;
      page.value = data.page + 1;
      totalPages.value = Math.max(data.totalPages, 1);
      totalElements.value = data.totalElements;
    } finally {
      loading.value = false;
    }
  }

  async function createTopic(name: string, description: string): Promise<Topic> {
    const { data } = await api.post<Topic>("/forum/topics", {
      name: name.trim(),
      description: description.trim(),
    });
    topics.value = [data, ...topics.value];
    totalElements.value += 1;
    return data;
  }

  async function toggleLike(
    topicId: string,
    removeOnUnlike = false
  ): Promise<Topic> {
    const { data } = await api.post<Topic>(`/forum/topics/${topicId}/like`);
    if (removeOnUnlike && !data.liked) {
      topics.value = topics.value.filter((t) => t.id !== topicId);
      totalElements.value = Math.max(totalElements.value - 1, 0);
    } else {
      topics.value = topics.value.map((t) => (t.id === topicId ? data : t));
    }
    return data;
  }

  async function deleteTopic(topicId: string): Promise<void> {
    await api.delete(`/forum/topics/${topicId}`);
    topics.value = topics.value.filter((t) => t.id !== topicId);
    totalElements.value = Math.max(totalElements.value - 1, 0);
  }

  return {
    topics,
    loading,
    page,
    pageSize,
    totalPages,
    totalElements,
    searchQuery,
    fetchTopics,
    createTopic,
    toggleLike,
    deleteTopic,
  };
});
