<template>
  <v-row justify="center" class="mt-8">
    <v-col cols="12" sm="10" md="6" lg="4">
      <v-card elevation="8" rounded="xl" class="pa-2">
        <template v-slot:title>
          <v-icon icon="mdi-login" class="mr-2" />
          Sign in
        </template>
        <v-card-subtitle>Access catalog and order management.</v-card-subtitle>
        <v-card-text>
          <v-form @submit.prevent="loginUser" ref="formRef">
            <v-text-field
              v-model="email"
              label="Email"
              type="email"
              :rules="[required, validEmail]"
              prepend-inner-icon="mdi-email"
              autofocus
              autocomplete="email"
              variant="outlined"
              class="mb-3"
            />
            <v-text-field
              v-model="password"
              label="Password"
              :type="showPassword ? 'text' : 'password'"
              :rules="[required]"
              prepend-inner-icon="mdi-lock"
              :append-inner-icon="showPassword ? 'mdi-eye-off' : 'mdi-eye'"
              @click:append-inner="showPassword = !showPassword"
              autocomplete="current-password"
              variant="outlined"
              class="mb-4"
            />
            <v-btn color="primary" block :loading="loading" type="submit" size="large" rounded="pill" class="text-body-1">
              <v-icon icon="mdi-login" start /> Login
            </v-btn>
          </v-form>
        </v-card-text>
        <v-divider />
        <v-card-actions class="justify-center pa-4">
          <span class="text-caption">No account yet?</span>
          <v-btn variant="text" color="primary" :to="{ name: 'Register' }" class="ml-1">Create one</v-btn>
        </v-card-actions>
      </v-card>
    </v-col>
  </v-row>
</template>

<script setup>
import { ref } from "vue";
import { useRouter, useRoute } from "vue-router";
import { useAuthStore } from "../stores/auth";
import { useNotifyStore } from "../stores/notify";
import { apiRequest } from "../api";

const router = useRouter();
const route = useRoute();
const auth = useAuthStore();
const notify = useNotifyStore();

const email = ref("");
const password = ref("");
const loading = ref(false);
const showPassword = ref(false);

function required(v) { return !!v || "This field is required"; }
function validEmail(v) { return /.+@.+\..+/.test(v) || "Invalid email"; }

async function loginUser() {
  loading.value = true;
  try {
    const data = await apiRequest("/api/v1/identity/login", {
      method: "POST",
      body: { email: email.value, password: password.value }
    });
    auth.setToken(data.accessToken);
    notify.show("Welcome back!", "success");
    const redirect = route.query.redirect || "/catalog";
    router.push(redirect);
  } catch (error) {
    notify.show(`Login failed: ${error.message}`, "error");
  } finally {
    loading.value = false;
  }
}
</script>
