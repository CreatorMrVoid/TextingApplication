import type { RouteRecordRaw } from "vue-router";

const routes: RouteRecordRaw[] = [
  {
    path: "/",
    component: () => import("@/layouts/LoginLayout.vue"),
    meta: { guestOnly: true },
    children: [
      {
        path: "",
        name: "auth",
        component: () => import("@/pages/IndexPage.vue"),
      },
    ],
  },
  {
    path: "/forum",
    component: () => import("@/layouts/MainLayout.vue"),
    meta: { requiresAuth: true },
    redirect: "/forum/topics",
    children: [
      {
        path: "topics",
        name: "topics",
        component: () => import("@/pages/TopicsPage.vue"),
      },
      {
        path: "my-topics",
        name: "my-topics",
        component: () => import("@/pages/MyTopicsPage.vue"),
      },
      {
        path: "liked-topics",
        name: "liked-topics",
        component: () => import("@/pages/LikedTopicsPage.vue"),
      },
      {
        path: "messages/:topicId",
        name: "messages",
        component: () => import("@/pages/MessagesPage.vue"),
      },
    ],
  },
  {
    path: "/:catchAll(.*)*",
    component: () => import("@/pages/ErrorNotFound.vue"),
  },
];

export default routes;
