<template>
  <v-row justify="center" class="mt-8">
    <v-col cols="12" sm="10" md="6" lg="4">
      <v-card elevation="8" rounded="xl" class="pa-2">
        <template v-slot:title>
          <v-icon icon="mdi-account-plus" class="mr-2" />
          Create account
        </template>
        <v-card-subtitle>Register and start using the platform.</v-card-subtitle>
        <v-card-text>
          <v-form @submit.prevent="registerUser" ref="formRef">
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
              :rules="[required, minLength]"
              prepend-inner-icon="mdi-lock"
              :append-inner-icon="showPassword ? 'mdi-eye-off' : 'mdi-eye'"
              @click:append-inner="showPassword = !showPassword"
              autocomplete="new-password"
              variant="outlined"
              class="mb-3"
            />
            <v-select
              v-model="role"
              label="Role"
              :items="['USER', 'ADMIN']"
              prepend-inner-icon="mdi-account"
              variant="outlined"
              class="mb-4"
            />
            <v-btn color="primary" block :loading="loading" type="submit" size="large" rounded="pill" class="text-body-1">
              <v-icon icon="mdi-account-plus" start /> Register
            </v-btn>
          </v-form>
        </v-card-text>
        <v-divider />
        <v-card-actions class="justify-center pa-4">
          <span class="text-caption">Already have an account?</span>
          <v-btn variant="text" color="primary" :to="{ name: 'Login' }" class="ml-1">Sign in</v-btn>
        </v-card-actions>
      </v-card>
    </v-col>
  </v-row>
</template>

<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { useAuthStore } from "../stores/auth";
import { useNotifyStore } from "../stores/notify";
import { apiRequest } from "../api";

const router = useRouter();
const auth = useAuthStore();
const notify = useNotifyStore();

const email = ref("");
const password = ref("");
const role = ref("USER");
const loading = ref(false);
const showPassword = ref(false);

function required(v) { return !!v || "This field is required"; }
function validEmail(v) { return /.+@.+\..+/.test(v) || "Invalid email"; }
function minLength(v) { return (v && v.length >= 6) || "At least 6 characters"; }

async function registerUser() {
  loading.value = true;
  try {
    const data = await apiRequest("/api/v1/identity/register", {
      method: "POST",
      body: { email: email.value, password: password.value, role: role.value }
    });
    auth.setToken(data.accessToken);
    notify.show("Account created successfully!", "success");
    router.push("/catalog");
  } catch (error) {
    notify.show(`Registration failed: ${error.message}`, "error");
  } finally {
    loading.value = false;
  }
}
</script>
