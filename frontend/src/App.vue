<template>
  <v-app>
    <v-app-bar color="primary" density="compact" elevation="2" class="border-b">
      <template v-slot:prepend>
        <v-icon icon="mdi-store" class="ml-2" />
      </template>

      <v-toolbar-title class="font-weight-bold">Quarkus Commerce</v-toolbar-title>

      <template v-if="auth.isAuthenticated">
        <v-btn variant="text" :to="{ name: 'Catalog' }" prepend-icon="mdi-view-grid" class="mx-1">Catalog</v-btn>
        <v-btn variant="text" :to="{ name: 'Orders' }" prepend-icon="mdi-receipt" class="mx-1">Orders</v-btn>
      </template>

      <v-spacer />

      <v-btn variant="text" @click="pingGateway" icon="mdi-heart-pulse" :title="'Ping Gateway'">
        <v-icon icon="mdi-heart-pulse" />
      </v-btn>

      <v-btn variant="text" @click="theme.toggle()" :icon="theme.isDark ? 'mdi-weather-sunny' : 'mdi-weather-night'" :title="'Toggle theme'">
        <v-icon :icon="theme.isDark ? 'mdi-weather-sunny' : 'mdi-weather-night'" />
      </v-btn>

      <template v-if="auth.isAuthenticated">
        <v-divider vertical class="mx-2" />
        <v-btn color="error" variant="tonal" @click="logout" prepend-icon="mdi-logout" size="small" class="mr-2">Logout</v-btn>
      </template>

      <template v-else>
        <v-btn variant="text" :to="{ name: 'Login' }" prepend-icon="mdi-login" class="mx-1">Login</v-btn>
        <v-btn variant="text" :to="{ name: 'Register' }" prepend-icon="mdi-account-plus" class="mx-1">Register</v-btn>
      </template>
    </v-app-bar>

    <v-main class="bg-gradient">
      <v-container class="py-6">
        <router-view />

      </v-container>
    </v-main>

    <v-snackbar
      v-model="notify.visible"
      :color="notify.color"
      location="top"
      :timeout="5000"
      rounded="pill"
    >
      <v-icon :icon="snackbarIcon" start />
      {{ notify.message }}
      <template v-slot:actions>
        <v-btn variant="text" icon="mdi-close" @click="notify.hide()" />
      </template>
    </v-snackbar>
  </v-app>
</template>

<script setup>
import { computed, onMounted, watch } from "vue";
import { useRouter } from "vue-router";
import { useTheme } from "vuetify";
import { useAuthStore } from "./stores/auth";
import { useThemeStore } from "./stores/theme";
import { useNotifyStore } from "./stores/notify";
import { apiRequest } from "./api";

const router = useRouter();
const vuetifyTheme = useTheme();
const auth = useAuthStore();
const theme = useThemeStore();
const notify = useNotifyStore();

const snackbarIcon = computed(() => {
  switch (notify.color) {
    case "success": return "mdi-check-circle";
    case "error": return "mdi-alert-circle";
    case "warning": return "mdi-alert";
    default: return "mdi-information";
  }
});

function applyTheme(mode) {
  vuetifyTheme.global.name.value = mode;
}

function logout() {
  auth.logout();
  window.location.href = "/login";
}

async function pingGateway() {
  try {
    const data = await apiRequest("/q/health", { token: auth.token });
    notify.show(`Gateway reachable: ${data.status}`, "success");
  } catch (error) {
    notify.show(`Gateway ping failed: ${error.message}`, "error");
  }
}

watch(() => theme.mode, applyTheme, { immediate: true });

function onKeydown(e) {
  if (e.target.tagName === "INPUT" || e.target.tagName === "TEXTAREA" || e.target.tagName === "SELECT") return;
  switch (e.key) {
    case "t":
    case "T":
      theme.toggle();
      notify.show(`Switched to ${theme.isDark ? "dark" : "light"} theme`, "info");
      break;
    case "1":
      if (auth.isAuthenticated) router.push({ name: "Catalog" });
      break;
    case "2":
      if (auth.isAuthenticated) router.push({ name: "Orders" });
      break;
    case "?":
      notify.show("Keyboard: [t] theme toggle, [1] catalog, [2] orders", "info");
      break;
  }
}

onMounted(() => window.addEventListener("keydown", onKeydown));

</script>

<style>
.bg-gradient {
  background: linear-gradient(135deg, rgb(var(--v-theme-background)) 0%, rgb(var(--v-theme-surface)) 50%, rgb(var(--v-theme-background)) 100%) !important;
  min-height: calc(100vh - 48px);
}

.border-b {
  border-bottom: 1px solid rgba(var(--v-border-color), 0.12) !important;
}

.slide-fade-enter-active {
  transition: all 0.25s ease-out;
}
.slide-fade-leave-active {
  transition: all 0.2s ease-in;
}
.slide-fade-enter-from {
  transform: translateY(12px);
  opacity: 0;
}
.slide-fade-leave-to {
  transform: translateY(-8px);
  opacity: 0;
}
</style>
