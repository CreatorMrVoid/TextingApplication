<template>
  <q-card class="auth-card app-card shadow-8 q-pa-md">
    <q-card-section class="text-center q-pb-sm">
      <q-avatar color="primary" text-color="white" size="56px" icon="forum" />
      <div class="text-h5 text-weight-bold q-mt-md">{{ t("app.title") }}</div>
      <div class="text-caption text-grey-6 q-mt-xs">{{ t("app.subtitle") }}</div>
    </q-card-section>

    <q-tabs
      v-model="tab"
      dense
      active-color="primary"
      indicator-color="primary"
      align="justify"
      narrow-indicator
      class="q-mt-sm"
    >
      <q-tab name="login" :label="t('auth.loginTab')" />
      <q-tab name="register" :label="t('auth.registerTab')" />
    </q-tabs>

    <q-separator />

    <q-tab-panels v-model="tab" animated>
      <q-tab-panel name="login" class="q-px-sm q-pt-md">
        <q-form class="q-gutter-md" @submit.prevent="onLogin">
          <q-input
            v-model="loginUsername"
            :label="t('auth.username')"
            outlined
            dense
            autocomplete="username"
            :rules="usernameRules"
          >
            <template #prepend>
              <q-icon name="person" />
            </template>
          </q-input>

          <q-input
            v-model="loginPassword"
            :label="t('auth.password')"
            :type="showPassword ? 'text' : 'password'"
            outlined
            dense
            autocomplete="current-password"
            :rules="passwordRules"
          >
            <template #prepend>
              <q-icon name="lock" />
            </template>
            <template #append>
              <q-icon
                :name="showPassword ? 'visibility_off' : 'visibility'"
                class="cursor-pointer"
                @click="showPassword = !showPassword"
              />
            </template>
          </q-input>

          <q-btn
            type="submit"
            color="primary"
            unelevated
            no-caps
            class="full-width q-py-sm"
            :label="t('auth.loginBtn')"
            :loading="authStore.loading"
          />
        </q-form>
      </q-tab-panel>

      <q-tab-panel name="register" class="q-px-sm q-pt-md">
        <q-form class="q-gutter-md" @submit.prevent="onRegister">
          <q-input
            v-model="registerUsername"
            :label="t('auth.username')"
            outlined
            dense
            autocomplete="username"
            :rules="usernameRules"
          >
            <template #prepend>
              <q-icon name="person_add" />
            </template>
          </q-input>

          <q-input
            v-model="registerPassword"
            :label="t('auth.password')"
            :type="showPassword ? 'text' : 'password'"
            outlined
            dense
            autocomplete="new-password"
            :rules="passwordRules"
          >
            <template #prepend>
              <q-icon name="lock" />
            </template>
            <template #append>
              <q-icon
                :name="showPassword ? 'visibility_off' : 'visibility'"
                class="cursor-pointer"
                @click="showPassword = !showPassword"
              />
            </template>
          </q-input>

          <q-input
            v-model="registerPasswordConfirm"
            :label="t('auth.confirmPassword')"
            :type="showPassword ? 'text' : 'password'"
            outlined
            dense
            autocomplete="new-password"
            :rules="[
              (val: string) => Boolean(val) || t('auth.rules.required'),
              (val: string) =>
                val === registerPassword || t('auth.rules.passwordMatch'),
            ]"
          >
            <template #prepend>
              <q-icon name="verified_user" />
            </template>
          </q-input>

          <q-btn
            type="submit"
            color="primary"
            unelevated
            no-caps
            class="full-width q-py-sm"
            :label="t('auth.registerBtn')"
            :loading="authStore.loading"
          />
        </q-form>
      </q-tab-panel>
    </q-tab-panels>
  </q-card>
</template>

<script setup lang="ts">
import { ref, computed } from "vue";
import { useRouter } from "vue-router";
import { useQuasar } from "quasar";
import { useI18n } from "vue-i18n";
import type { AxiosError } from "axios";
import { useAuthStore } from "@/stores/auth-store";
import { extractErrorMessage } from "@/boot/axios";

const $q = useQuasar();
const router = useRouter();
const { t } = useI18n();
const authStore = useAuthStore();

const tab = ref<"login" | "register">("login");
const showPassword = ref(false);

const loginUsername = ref("");
const loginPassword = ref("");

const registerUsername = ref("");
const registerPassword = ref("");
const registerPasswordConfirm = ref("");

const usernameRules = computed(() => [
  (val: string) => Boolean(val?.trim()) || t("auth.rules.required"),
  (val: string) => val.trim().length >= 3 || t("auth.rules.usernameMin"),
  (val: string) => val.trim().length <= 50 || t("auth.rules.usernameMax"),
  (val: string) =>
    /^[a-zA-Z0-9._-]+$/.test(val.trim()) || t("auth.rules.usernamePattern"),
]);

const passwordRules = computed(() => [
  (val: string) => Boolean(val) || t("auth.rules.required"),
  (val: string) => val.length >= 6 || t("auth.rules.passwordMin"),
]);

async function onLogin() {
  try {
    const res = await authStore.login(loginUsername.value, loginPassword.value);
    $q.notify({
      type: "positive",
      message: t("auth.loginSuccess", { username: res.username }),
    });
    await router.push("/forum/topics");
  } catch (err) {
    const status = (err as AxiosError)?.response?.status;
    $q.notify({
      type: "negative",
      message:
        status === 401
          ? t("auth.invalidCredentials")
          : extractErrorMessage(err),
    });
  }
}

async function onRegister() {
  try {
    const res = await authStore.register(
      registerUsername.value,
      registerPassword.value
    );
    $q.notify({
      type: "positive",
      message: t("auth.registerSuccess", { username: res.username }),
    });
    await router.push("/forum/topics");
  } catch (err) {
    const status = (err as AxiosError)?.response?.status;
    $q.notify({
      type: "negative",
      message:
        status === 409 ? t("auth.usernameTaken") : extractErrorMessage(err),
    });
  }
}
</script>

<style scoped>
.auth-card {
  width: 100%;
  max-width: 420px;
}
</style>
