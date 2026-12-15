import { defineRouter } from "@quasar/app-vite";
import {
  createMemoryHistory,
  createRouter,
  createWebHashHistory,
  createWebHistory,
} from "vue-router";
import routes from "./routes";
import { TOKEN_STORAGE_KEY } from "@/boot/axios";

export default defineRouter(() => {
  const createHistory = process.env.SERVER
    ? createMemoryHistory
    : process.env.VUE_ROUTER_MODE === "history"
      ? createWebHistory
      : createWebHashHistory;

  const Router = createRouter({
    scrollBehavior: () => ({ left: 0, top: 0 }),
    routes,
    history: createHistory(process.env.VUE_ROUTER_BASE),
  });

  Router.beforeEach((to) => {
    const isLoggedIn = Boolean(localStorage.getItem(TOKEN_STORAGE_KEY));

    if (to.meta.requiresAuth && !isLoggedIn) {
      return { path: "/" };
    }
    if (to.meta.guestOnly && isLoggedIn) {
      return { path: "/forum/topics" };
    }
    return true;
  });

  return Router;
});
