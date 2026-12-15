import { defineBoot } from "@quasar/app-vite";
import axios, { type AxiosError, type AxiosInstance } from "axios";
import { Notify } from "quasar";
import type { ApiErrorResponse } from "@/types/types";
import { i18n } from "@/boot/i18n";

declare module "vue" {
  interface ComponentCustomProperties {
    $axios: AxiosInstance;
    $api: AxiosInstance;
  }
}

export const TOKEN_STORAGE_KEY = "auth_token";
export const USERNAME_STORAGE_KEY = "auth_username";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
  timeout: 15000,
  headers: {
    "Content-Type": "application/json",
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_STORAGE_KEY);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export function extractErrorMessage(error: unknown): string {
  const axiosError = error as AxiosError<ApiErrorResponse>;
  if (!axiosError.response) {
    return i18n.global.t("errors.network");
  }
  const data = axiosError.response.data;
  if (data?.fieldErrors) {
    const firstError = Object.values(data.fieldErrors)[0];
    if (typeof firstError === "string" && firstError.length > 0) {
      return firstError;
    }
  }
  if (data?.message) {
    return data.message;
  }
  return i18n.global.t("errors.generic");
}

export default defineBoot(({ app, router }) => {
  api.interceptors.response.use(
    (response) => response,
    async (error: AxiosError<ApiErrorResponse>) => {
      const status = error.response?.status;
      const requestUrl = error.config?.url ?? "";
      const isAuthEndpoint =
        requestUrl.includes("/auth/login") ||
        requestUrl.includes("/auth/register");

      if (status === 401 && !isAuthEndpoint) {
        localStorage.removeItem(TOKEN_STORAGE_KEY);
        localStorage.removeItem(USERNAME_STORAGE_KEY);
        Notify.create({
          type: "warning",
          message: i18n.global.t("auth.sessionExpired"),
        });
        if (router.currentRoute.value.path !== "/") {
          await router.replace("/");
        }
      }
      return Promise.reject(error);
    }
  );

  app.config.globalProperties.$axios = axios;
  app.config.globalProperties.$api = api;
});

export { api };
