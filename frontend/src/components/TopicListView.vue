<template>
  <q-page class="q-pa-md q-pa-md-lg">
    <div class="app-container">
      <!-- Header Row -->
      <div class="row items-center justify-between q-col-gutter-md q-mb-md">
        <div class="col-12 col-sm-auto">
          <div class="text-h5 text-weight-bold">{{ title }}</div>
        </div>

        <div class="col-12 col-sm row items-center justify-end q-gutter-sm">
          <q-input
            v-if="searchable"
            v-model="searchText"
            outlined
            dense
            clearable
            debounce="350"
            class="col-12 col-sm-auto"
            style="min-width: 260px"
            :placeholder="t('topics.searchPlaceholder')"
            @update:model-value="onSearchChange"
          >
            <template #prepend>
              <q-icon name="search" />
            </template>
          </q-input>

          <q-btn
            color="primary"
            unelevated
            no-caps
            icon="add"
            :label="t('topics.newTopic')"
            @click="createDialogOpen = true"
          />
        </div>
      </div>

      <!-- Loading Skeletons -->
      <div v-if="topicStore.loading" class="row q-col-gutter-md">
        <div v-for="n in 6" :key="n" class="col-12 col-sm-6 col-md-4">
          <q-card bordered flat class="app-card q-pa-md">
            <div class="row items-center q-mb-md">
              <q-skeleton type="QAvatar" size="40px" class="q-mr-md" />
              <div class="col">
                <q-skeleton type="text" width="70%" />
                <q-skeleton type="text" width="45%" />
              </div>
            </div>
            <q-skeleton type="text" />
            <q-skeleton type="text" width="85%" />
          </q-card>
        </div>
      </div>

      <!-- Empty State -->
      <div
        v-else-if="topicStore.topics.length === 0"
        class="column items-center justify-center text-center q-py-xl"
      >
        <q-icon name="forum" size="64px" color="grey-5" class="q-mb-md" />
        <div class="text-subtitle1 text-grey-6 q-mb-md">
          {{ emptyMessage }}
        </div>
        <q-btn
          color="primary"
          unelevated
          no-caps
          icon="add"
          :label="t('topics.newTopic')"
          @click="createDialogOpen = true"
        />
      </div>

      <!-- Topic Grid -->
      <div v-else class="row q-col-gutter-md">
        <div
          v-for="topic in topicStore.topics"
          :key="topic.id"
          class="col-12 col-sm-6 col-md-4"
        >
          <TopicCard
            :topic="topic"
            @like="onToggleLike"
            @delete="onRequestDelete"
          />
        </div>
      </div>

      <!-- Pagination -->
      <div
        v-if="!topicStore.loading && topicStore.totalPages > 1"
        class="row justify-center q-mt-lg"
      >
        <q-pagination
          v-model="currentPage"
          :max="topicStore.totalPages"
          :max-pages="6"
          direction-links
          boundary-links
          color="primary"
          @update:model-value="onPageChange"
        />
      </div>
    </div>

    <CreateTopicDialog
      v-model="createDialogOpen"
      @created="onTopicCreated"
    />
  </q-page>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from "vue";
import { useQuasar } from "quasar";
import { useI18n } from "vue-i18n";
import TopicCard from "@/components/TopicCard.vue";
import CreateTopicDialog from "@/components/CreateTopicDialog.vue";
import { useTopicStore, type TopicListMode } from "@/stores/topic-store";
import { useAuthStore } from "@/stores/auth-store";
import { extractErrorMessage } from "@/boot/axios";
import type { Topic } from "@/types/types";

const props = defineProps<{
  mode: TopicListMode;
  title: string;
  searchable?: boolean;
}>();

const $q = useQuasar();
const { t } = useI18n();
const topicStore = useTopicStore();
const authStore = useAuthStore();

const searchText = ref("");
const currentPage = ref(1);
const createDialogOpen = ref(false);

const emptyMessage = computed(() => {
  if (props.mode === "all" && searchText.value.trim()) {
    return t("topics.emptySearch");
  }
  if (props.mode === "created") return t("topics.emptyMine");
  if (props.mode === "liked") return t("topics.emptyLiked");
  return t("topics.emptyAll");
});

async function load(page = 1) {
  currentPage.value = page;
  try {
    await topicStore.fetchTopics(props.mode, page, searchText.value || "");
  } catch (err) {
    $q.notify({
      type: "negative",
      message: extractErrorMessage(err),
    });
  }
}

function onSearchChange() {
  void load(1);
}

function onPageChange(newPage: number) {
  void load(newPage);
}

function onTopicCreated() {
  void authStore.fetchProfile();
  void load(1);
}

async function onToggleLike(topicId: string) {
  try {
    await topicStore.toggleLike(topicId, props.mode === "liked");
    void authStore.fetchProfile();
  } catch (err) {
    $q.notify({
      type: "negative",
      message: extractErrorMessage(err),
    });
  }
}

function onRequestDelete(topic: Topic) {
  $q.dialog({
    title: t("topics.deleteConfirmTitle"),
    message: t("topics.deleteConfirmMessage", { name: topic.topicName }),
    cancel: {
      label: t("topics.cancel"),
      flat: true,
      noCaps: true,
    },
    ok: {
      label: t("topics.delete"),
      color: "negative",
      unelevated: true,
      noCaps: true,
    },
    persistent: true,
  }).onOk(async () => {
    try {
      await topicStore.deleteTopic(topic.id);
      $q.notify({
        type: "positive",
        message: t("topics.deleteSuccess"),
      });
      void authStore.fetchProfile();
    } catch (err) {
      $q.notify({
        type: "negative",
        message: extractErrorMessage(err),
      });
    }
  });
}

onMounted(() => {
  void load(1);
});
</script>
