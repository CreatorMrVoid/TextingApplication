<template>
  <q-layout view="lHh Lpr lFf">
    <q-header elevated class="bg-primary text-white">
      <q-toolbar>
        <q-btn
          flat
          dense
          round
          icon="menu"
          :aria-label="t('nav.menu')"
          @click="leftDrawerOpen = !leftDrawerOpen"
        />

        <q-toolbar-title
          class="text-weight-bold cursor-pointer"
          @click="router.push('/forum/topics')"
        >
          {{ t("app.title") }}
        </q-toolbar-title>

        <ThemeLangControls />

        <q-btn flat round dense class="q-ml-xs" :aria-label="t('nav.profile')">
          <q-avatar size="32px" color="secondary" text-color="white">
            {{ userInitial }}
          </q-avatar>

          <q-menu>
            <q-list style="min-width: 210px">
              <q-item-label header class="text-weight-bold">
                {{ authStore.username }}
              </q-item-label>

              <q-item v-if="authStore.profile" dense>
                <q-item-section>
                  <q-item-label caption>
                    {{ t("nav.createdCount") }}:
                    <strong>{{ authStore.profile.createdTopicsCount }}</strong>
                  </q-item-label>
                  <q-item-label caption>
                    {{ t("nav.likedCount") }}:
                    <strong>{{ authStore.profile.likedTopicsCount }}</strong>
                  </q-item-label>
                </q-item-section>
              </q-item>

              <q-separator class="q-my-xs" />

              <q-item clickable v-close-popup @click="onLogout">
                <q-item-section avatar>
                  <q-icon name="logout" color="negative" />
                </q-item-section>
                <q-item-section class="text-negative">
                  {{ t("nav.logout") }}
                </q-item-section>
              </q-item>
            </q-list>
          </q-menu>
        </q-btn>
      </q-toolbar>
    </q-header>

    <q-drawer v-model="leftDrawerOpen" show-if-above bordered :width="260">
      <div class="q-pa-md row items-center q-gutter-sm">
        <q-avatar color="primary" text-color="white" size="42px">
          {{ userInitial }}
        </q-avatar>
        <div class="col ellipsis">
          <div class="text-subtitle2 text-weight-bold ellipsis">
            {{ authStore.username }}
          </div>
          <div class="text-caption text-grey-6">
            {{ t("app.subtitle") }}
          </div>
        </div>
      </div>

      <q-separator class="q-mb-sm" />

      <q-list>
        <EssentialLink
          v-for="item in navLinks"
          :key="item.link"
          v-bind="item"
        />
      </q-list>
    </q-drawer>

    <q-page-container>
      <router-view />
    </q-page-container>
  </q-layout>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import { useQuasar } from "quasar";
import { useI18n } from "vue-i18n";
import EssentialLink from "@/components/EssentialLink.vue";
import ThemeLangControls from "@/components/ThemeLangControls.vue";
import { useAuthStore } from "@/stores/auth-store";
import { useChatStore } from "@/stores/chat-store";
import type { EssentialLinkProps } from "@/types/types";

const $q = useQuasar();
const router = useRouter();
const { t } = useI18n();
const authStore = useAuthStore();
const chatStore = useChatStore();

const leftDrawerOpen = ref(false);

const userInitial = computed(() =>
  (authStore.username?.charAt(0) || "?").toUpperCase()
);

const navLinks = computed<EssentialLinkProps[]>(() => [
  {
    title: t("nav.allTopics"),
    caption: t("nav.allTopicsCaption"),
    icon: "forum",
    link: "/forum/topics",
  },
  {
    title: t("nav.myTopics"),
    caption: t("nav.myTopicsCaption"),
    icon: "edit_note",
    link: "/forum/my-topics",
  },
  {
    title: t("nav.likedTopics"),
    caption: t("nav.likedTopicsCaption"),
    icon: "favorite",
    link: "/forum/liked-topics",
  },
]);

async function onLogout() {
  chatStore.closeTopic();
  authStore.logout();
  $q.notify({
    type: "info",
    message: t("auth.logoutSuccess"),
  });
  await router.replace("/");
}

onMounted(() => {
  void authStore.fetchProfile();
});
</script>
