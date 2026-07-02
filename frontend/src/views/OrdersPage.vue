<template>
  <v-row>
    <v-col cols="12" md="5">
      <v-card rounded="xl" class="mb-4" elevation="4">
        <v-card-title class="d-flex align-center">
          <v-icon icon="mdi-cart-plus" class="mr-2" />
          Create Order
        </v-card-title>
        <v-card-text>
          <v-text-field
            v-model="idempotencyKey"
            label="Idempotency-Key"
            hint="Required by order API"
            persistent-hint
            :rules="[required]"
            variant="outlined"
            prepend-inner-icon="mdi-key-variant"
            hide-details="auto"
            class="mb-2"
          />
          <v-btn variant="outlined" size="small" @click="generateIdempotencyKey" prepend-icon="mdi-auto-fix" rounded="pill" class="mb-4">Generate key</v-btn>

          <div class="text-subtitle-2 font-weight-medium mb-2 d-flex align-center">
            <v-icon icon="mdi-format-list-bulleted" start />
            Items
          </div>

          <v-card
            v-for="(item, index) in orderItems"
            :key="index"
            variant="tonal"
            class="mb-3"
            rounded="lg"
          >
            <v-card-text>
              <v-text-field v-model.number="item.productId" label="Product ID" type="number" min="1" :rules="[positiveInt]" variant="outlined" density="compact" prepend-inner-icon="mdi-package-variant" hide-details="auto" class="mb-2" />
              <v-text-field v-model.number="item.quantity" label="Quantity" type="number" min="1" :rules="[positiveInt]" variant="outlined" density="compact" prepend-inner-icon="mdi-counter" hide-details="auto" class="mb-2" />
              <v-text-field v-model.number="item.unitPrice" label="Unit price" type="number" min="0.01" step="0.01" :rules="[positivePrice]" variant="outlined" density="compact" prepend-inner-icon="mdi-currency-usd" hide-details="auto" class="mb-2" />
              <v-btn v-if="orderItems.length > 1" color="error" variant="text" size="small" @click="removeOrderItem(index)" prepend-icon="mdi-close" rounded="pill">Remove</v-btn>
            </v-card-text>
          </v-card>

          <div class="d-flex ga-2 mt-2">
            <v-btn variant="outlined" @click="addOrderItem" prepend-icon="mdi-plus" rounded="pill">Add item</v-btn>
            <v-btn color="primary" :loading="creatingOrder" @click="createOrder" prepend-icon="mdi-check" rounded="pill">Create</v-btn>
          </div>
        </v-card-text>
      </v-card>

      <v-card rounded="xl" elevation="4">
        <v-card-title class="d-flex align-center">
          <v-icon icon="mdi-account-edit" class="mr-2" />
          Update Status
        </v-card-title>
        <v-card-text>
          <v-text-field v-model.number="statusForm.orderId" label="Order ID" type="number" min="1" :rules="[positiveInt]" variant="outlined" prepend-inner-icon="mdi-numeric" hide-details="auto" class="mb-3" />
          <v-select v-model="statusForm.status" label="Status" :items="['PENDING', 'CONFIRMED', 'CANCELLED']" :rules="[required]" variant="outlined" prepend-inner-icon="mdi-state-machine" hide-details="auto" class="mb-3" />
          <v-btn color="primary" :loading="updatingStatus" @click="updateOrderStatus" prepend-icon="mdi-content-save" rounded="pill" block>Update</v-btn>
        </v-card-text>
      </v-card>
    </v-col>

    <v-col cols="12" md="7">
      <v-card rounded="xl" elevation="4">
        <v-card-title class="d-flex align-center">
          <v-icon icon="mdi-receipt-text" class="mr-2" />
          Orders
          <v-spacer />
          <v-btn size="small" variant="outlined" :loading="loadingOrders" @click="loadOrders" prepend-icon="mdi-refresh" rounded="pill">Refresh</v-btn>
        </v-card-title>
        <v-divider />
        <v-card-text class="pa-0">
          <v-data-table
            :headers="orderHeaders"
            :items="orders"
            :loading="loadingOrders"
            loading-text="Loading orders..."
            density="comfortable"
            hover
            no-data-text="No orders found."
            class="rounded-b-xl"
          >
            <template v-slot:item.items="{ value }">
              <v-chip size="small" variant="tonal">{{ value?.length ?? 0 }}</v-chip>
            </template>
            <template v-slot:item.createdAt="{ value }">{{ formatDate(value) }}</template>
            <template v-slot:item.status="{ value }">
              <v-chip :color="statusColor(value)" size="small" variant="tonal">
                <v-icon :icon="statusIcon(value)" start size="x-small" />
                {{ value }}
              </v-chip>
            </template>
          </v-data-table>
        </v-card-text>
      </v-card>
    </v-col>
  </v-row>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { useAuthStore } from "../stores/auth";
import { useNotifyStore } from "../stores/notify";
import { apiRequest } from "../api";

const auth = useAuthStore();
const notify = useNotifyStore();

const orderHeaders = [
  { title: "ID", key: "id", width: 80 },
  { title: "Status", key: "status", width: 130 },
  { title: "Customer", key: "customerId" },
  { title: "Items", key: "items", align: "end", width: 80 },
  { title: "Created", key: "createdAt" }
];

const orders = ref([]);
const idempotencyKey = ref("");
const orderItems = ref([{ productId: null, quantity: 1, unitPrice: null }]);
const statusForm = reactive({ orderId: null, status: "PENDING" });
const creatingOrder = ref(false);
const loadingOrders = ref(false);
const updatingStatus = ref(false);

function required(v) { return !!v || "This field is required"; }
function positivePrice(v) { return v === null || v === "" || Number(v) > 0 || "Must be positive"; }
function positiveInt(v) { return v === null || v === "" || (Number.isInteger(Number(v)) && Number(v) > 0) || "Must be a positive integer"; }

function statusColor(status) {
  switch (status) {
    case "CONFIRMED": return "success";
    case "CANCELLED": return "error";
    default: return "warning";
  }
}

function statusIcon(status) {
  switch (status) {
    case "CONFIRMED": return "mdi-check-circle";
    case "CANCELLED": return "mdi-cancel";
    default: return "mdi-clock-outline";
  }
}

function formatDate(value) {
  if (!value) return "-";
  try {
    return new Date(value).toLocaleString();
  } catch {
    return value;
  }
}

function addOrderItem() {
  orderItems.value.push({ productId: null, quantity: 1, unitPrice: null });
}

function removeOrderItem(index) {
  orderItems.value.splice(index, 1);
}

function generateIdempotencyKey() {
  idempotencyKey.value = crypto.randomUUID();
}

async function createOrder() {
  creatingOrder.value = true;
  try {
    await apiRequest("/api/v1/orders", {
      method: "POST",
      headers: { "Idempotency-Key": idempotencyKey.value },
      body: {
        items: orderItems.value.map(item => ({
          productId: item.productId,
          quantity: item.quantity,
          unitPrice: item.unitPrice
        }))
      },
      token: auth.token
    });
    notify.show("Order created.", "success");
    idempotencyKey.value = "";
    orderItems.value = [{ productId: null, quantity: 1, unitPrice: null }];
    await loadOrders();
  } catch (error) {
    notify.show(`Create order failed: ${error.message}`, "error");
  } finally {
    creatingOrder.value = false;
  }
}

async function loadOrders() {
  loadingOrders.value = true;
  try {
    orders.value = await apiRequest("/api/v1/orders?page=0&limit=20", {
      token: auth.token
    });
  } catch (error) {
    notify.show(`Load orders failed: ${error.message}`, "error");
  } finally {
    loadingOrders.value = false;
  }
}

async function updateOrderStatus() {
  updatingStatus.value = true;
  try {
    await apiRequest(`/api/v1/orders/${statusForm.orderId}/status`, {
      method: "PUT",
      body: { status: statusForm.status },
      token: auth.token
    });
    notify.show("Order status updated.", "success");
    await loadOrders();
  } catch (error) {
    notify.show(`Update status failed: ${error.message}`, "error");
  } finally {
    updatingStatus.value = false;
  }
}

onMounted(loadOrders);
</script>
