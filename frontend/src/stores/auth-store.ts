import { defineStore } from "pinia";
import { ref, computed } from "vue";
import {
  api,
  TOKEN_STORAGE_KEY,
  USERNAME_STORAGE_KEY,
} from "@/boot/axios";
import type { AuthResponse, UserProfile } from "@/types/types";

export const useAuthStore = defineStore("auth", () => {
  const token = ref<string | null>(localStorage.getItem(TOKEN_STORAGE_KEY));
  const username = ref<string | null>(
    localStorage.getItem(USERNAME_STORAGE_KEY)
  );
  const profile = ref<UserProfile | null>(null);
  const loading = ref(false);

  const isAuthenticated = computed(() => Boolean(token.value));

  function persistSession(data: AuthResponse) {
    token.value = data.token;
    username.value = data.username;
    localStorage.setItem(TOKEN_STORAGE_KEY, data.token);
    localStorage.setItem(USERNAME_STORAGE_KEY, data.username);
  }

  async function login(user: string, password: string): Promise<AuthResponse> {
    loading.value = true;
    try {
      const { data } = await api.post<AuthResponse>("/auth/login", {
        username: user.trim(),
        password,
      });
      persistSession(data);
      return data;
    } finally {
      loading.value = false;
    }
  }

  async function register(
    user: string,
    password: string
  ): Promise<AuthResponse> {
    loading.value = true;
    try {
      const { data } = await api.post<AuthResponse>("/auth/register", {
        username: user.trim(),
        password,
      });
      persistSession(data);
      return data;
    } finally {
      loading.value = false;
    }
  }

  async function fetchProfile(): Promise<UserProfile | null> {
    if (!token.value) return null;
    try {
      const { data } = await api.get<UserProfile>("/auth/me");
      profile.value = data;
      username.value = data.username;
      localStorage.setItem(USERNAME_STORAGE_KEY, data.username);
      return data;
    } catch {
      return null;
    }
  }

  function logout() {
    token.value = null;
    username.value = null;
    profile.value = null;
    localStorage.removeItem(TOKEN_STORAGE_KEY);
    localStorage.removeItem(USERNAME_STORAGE_KEY);
  }

  return {
    token,
    username,
    profile,
    loading,
    isAuthenticated,
    login,
    register,
    fetchProfile,
    logout,
  };
});
