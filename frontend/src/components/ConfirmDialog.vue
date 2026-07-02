<template>
  <v-dialog v-model="dialog" max-width="400" @update:model-value="onClose">
    <v-card rounded="xl">
      <v-card-title class="d-flex align-center">
        <v-icon :color="confirmColor" icon="mdi-alert-circle" class="mr-2" />
        {{ title }}
      </v-card-title>
      <v-card-text class="text-body-1">{{ message }}</v-card-text>
      <v-card-actions class="justify-end pa-4">
        <v-btn variant="text" @click="cancel" prepend-icon="mdi-close" rounded="pill">No</v-btn>
        <v-btn :color="confirmColor" variant="tonal" :loading="loading" @click="confirm" prepend-icon="mdi-check" rounded="pill">Yes</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<script setup>
import { ref, watch } from "vue";

const props = defineProps({
  modelValue: Boolean,
  title: { type: String, default: "Confirm" },
  message: { type: String, default: "Are you sure?" },
  confirmColor: { type: String, default: "error" }
});

const emit = defineEmits(["update:modelValue", "confirm"]);

const dialog = ref(props.modelValue);
const loading = ref(false);

watch(() => props.modelValue, (val) => {
  dialog.value = val;
});

function onClose(val) {
  if (!val && !loading.value) {
    emit("update:modelValue", false);
  }
}

function cancel() {
  dialog.value = false;
  emit("update:modelValue", false);
}

async function confirm() {
  loading.value = true;
  try {
    await Promise.resolve(emit("confirm"));
  } finally {
    loading.value = false;
    dialog.value = false;
    emit("update:modelValue", false);
  }
}
</script>
