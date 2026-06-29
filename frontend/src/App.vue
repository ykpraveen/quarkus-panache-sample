<template>
  <v-app>
    <v-app-bar color="primary" density="comfortable">
      <v-toolbar-title>Quarkus Commerce Platform</v-toolbar-title>
      <v-spacer />

      <v-btn variant="text" @click="toggleTheme">
        {{ isDarkTheme ? "Light" : "Dark" }}
      </v-btn>
      <v-btn variant="text" @click="pingGateway">Ping Gateway</v-btn>

      <template v-if="isAuthenticated">
        <v-btn variant="text" @click="switchPage('catalog')">Catalog</v-btn>
        <v-btn variant="text" @click="switchPage('orders')">Orders</v-btn>
        <v-divider vertical class="mx-2" />
        <v-btn color="error" variant="tonal" @click="logout">Logout</v-btn>
      </template>

      <template v-else>
        <v-btn variant="text" @click="switchPage('login')">Login</v-btn>
        <v-btn variant="text" @click="switchPage('register')">Register</v-btn>
      </template>
    </v-app-bar>

    <v-main>
      <v-container class="py-8">
        <v-alert
          v-if="globalMessage"
          :type="globalMessageType"
          variant="tonal"
          class="mb-6"
          closable
          @click:close="globalMessage = ''"
        >
          {{ globalMessage }}
        </v-alert>

        <v-row justify="center" v-if="!isAuthenticated && currentPage === 'login'">
          <v-col cols="12" sm="10" md="6" lg="5">
            <v-card elevation="4">
              <v-card-title>Sign in</v-card-title>
              <v-card-subtitle>Access catalog and order management.</v-card-subtitle>
              <v-card-text>
                <v-text-field v-model="loginForm.email" label="Email" type="email" />
                <v-text-field v-model="loginForm.password" label="Password" type="password" />
                <v-btn color="primary" block :loading="loggingIn" @click="loginUser">Login</v-btn>
              </v-card-text>
              <v-card-actions>
                <span class="text-caption">No account yet?</span>
                <v-btn variant="text" @click="switchPage('register')">Create one</v-btn>
              </v-card-actions>
            </v-card>
          </v-col>
        </v-row>

        <v-row justify="center" v-if="!isAuthenticated && currentPage === 'register'">
          <v-col cols="12" sm="10" md="6" lg="5">
            <v-card elevation="4">
              <v-card-title>Create account</v-card-title>
              <v-card-subtitle>Register and start using the platform.</v-card-subtitle>
              <v-card-text>
                <v-text-field v-model="registerForm.email" label="Email" type="email" />
                <v-text-field v-model="registerForm.password" label="Password" type="password" />
                <v-select v-model="registerForm.role" label="Role" :items="['USER', 'ADMIN']" />
                <v-btn color="primary" block :loading="registering" @click="registerUser">Register</v-btn>
              </v-card-text>
              <v-card-actions>
                <span class="text-caption">Already have an account?</span>
                <v-btn variant="text" @click="switchPage('login')">Sign in</v-btn>
              </v-card-actions>
            </v-card>
          </v-col>
        </v-row>

        <template v-if="isAuthenticated && currentPage === 'catalog'">
          <v-row>
            <v-col cols="12" md="4">
              <v-card class="mb-4">
                <v-card-title>Create Category</v-card-title>
                <v-card-text>
                  <v-text-field v-model="categoryName" label="Category name" />
                  <v-btn color="primary" :loading="creatingCategory" @click="createCategory">Create</v-btn>
                </v-card-text>
              </v-card>

              <v-card>
                <v-card-title>Create Product</v-card-title>
                <v-card-text>
                  <v-text-field v-model="productForm.name" label="Name" />
                  <v-textarea v-model="productForm.description" label="Description" rows="3" />
                  <v-text-field v-model.number="productForm.price" label="Price" type="number" min="0.01" step="0.01" />
                  <v-text-field
                    v-model.number="productForm.categoryId"
                    label="Category ID"
                    type="number"
                    min="1"
                    hint="Use the ID returned when creating a category."
                    persistent-hint
                  />
                  <v-btn color="primary" :loading="creatingProduct" @click="createProduct">Create</v-btn>
                </v-card-text>
              </v-card>
            </v-col>

            <v-col cols="12" md="8">
              <v-card>
                <v-card-title class="d-flex align-center">
                  <span>Products</span>
                  <v-spacer />
                  <v-btn size="small" variant="outlined" :loading="loadingProducts" @click="loadProducts">Refresh</v-btn>
                </v-card-title>
                <v-card-text>
                  <v-table density="comfortable">
                    <thead>
                      <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>Price</th>
                        <th>Category</th>
                        <th class="text-right">Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr v-for="product in products" :key="product.id">
                        <td>{{ product.id }}</td>
                        <td>{{ product.name }}</td>
                        <td>{{ product.price }}</td>
                        <td>{{ product.category?.name ?? product.category?.id ?? "-" }}</td>
                        <td class="text-right">
                          <v-btn
                            size="small"
                            color="error"
                            variant="text"
                            :loading="deletingProductId === product.id"
                            @click="deleteProduct(product.id)"
                          >
                            Soft delete
                          </v-btn>
                        </td>
                      </tr>
                      <tr v-if="products.length === 0">
                        <td colspan="5" class="text-center py-4">No products found.</td>
                      </tr>
                    </tbody>
                  </v-table>
                </v-card-text>
              </v-card>
            </v-col>
          </v-row>
        </template>

        <template v-if="isAuthenticated && currentPage === 'orders'">
          <v-row>
            <v-col cols="12" md="5">
              <v-card class="mb-4">
                <v-card-title>Create Order</v-card-title>
                <v-card-text>
                  <v-text-field
                    v-model="idempotencyKey"
                    label="Idempotency-Key"
                    hint="Required by order API"
                    persistent-hint
                  />
                  <v-btn variant="outlined" class="mb-4" @click="generateIdempotencyKey">Generate key</v-btn>

                  <div class="text-subtitle-2 mb-2">Items</div>
                  <v-card
                    v-for="(item, index) in orderItems"
                    :key="index"
                    variant="tonal"
                    class="mb-3"
                  >
                    <v-card-text>
                      <v-text-field v-model.number="item.productId" label="Product ID" type="number" min="1" />
                      <v-text-field v-model.number="item.quantity" label="Quantity" type="number" min="1" />
                      <v-text-field v-model.number="item.unitPrice" label="Unit price" type="number" min="0.01" step="0.01" />
                      <v-btn v-if="orderItems.length > 1" color="error" variant="text" @click="removeOrderItem(index)">Remove</v-btn>
                    </v-card-text>
                  </v-card>

                  <v-btn variant="outlined" class="mr-2" @click="addOrderItem">Add item</v-btn>
                  <v-btn color="primary" :loading="creatingOrder" @click="createOrder">Create order</v-btn>
                </v-card-text>
              </v-card>

              <v-card>
                <v-card-title>Update Order Status</v-card-title>
                <v-card-text>
                  <v-text-field v-model.number="statusForm.orderId" label="Order ID" type="number" min="1" />
                  <v-select v-model="statusForm.status" label="Status" :items="['PENDING', 'CONFIRMED', 'CANCELLED']" />
                  <v-btn color="primary" :loading="updatingStatus" @click="updateOrderStatus">Update</v-btn>
                </v-card-text>
              </v-card>
            </v-col>

            <v-col cols="12" md="7">
              <v-card>
                <v-card-title class="d-flex align-center">
                  <span>Orders</span>
                  <v-spacer />
                  <v-btn size="small" variant="outlined" :loading="loadingOrders" @click="loadOrders">Refresh</v-btn>
                </v-card-title>
                <v-card-text>
                  <v-table density="comfortable">
                    <thead>
                      <tr>
                        <th>ID</th>
                        <th>Status</th>
                        <th>Customer</th>
                        <th>Items</th>
                        <th>Created</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr v-for="order in orders" :key="order.id">
                        <td>{{ order.id }}</td>
                        <td>{{ order.status }}</td>
                        <td>{{ order.customerId }}</td>
                        <td>{{ order.items?.length ?? 0 }}</td>
                        <td>{{ order.createdAt }}</td>
                      </tr>
                      <tr v-if="orders.length === 0">
                        <td colspan="5" class="text-center py-4">No orders found.</td>
                      </tr>
                    </tbody>
                  </v-table>
                </v-card-text>
              </v-card>
            </v-col>
          </v-row>
        </template>
      </v-container>
    </v-main>
  </v-app>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { useTheme } from "vuetify";

const gatewayBaseUrl = import.meta.env.VITE_GATEWAY_BASE_URL || "http://localhost:8080";
const theme = useTheme();

const globalMessage = ref("");
const globalMessageType = ref("info");
const authToken = ref(localStorage.getItem("auth-token") || "");
const isAuthenticated = computed(() => !!authToken.value);
const currentPage = ref(isAuthenticated.value ? "catalog" : "login");
const themeMode = ref(localStorage.getItem("theme-mode") || "dark");
const isDarkTheme = computed(() => themeMode.value === "dark");

const registerForm = reactive({
  email: "",
  password: "",
  role: "USER"
});
const loginForm = reactive({
  email: "",
  password: ""
});

const categoryName = ref("");
const productForm = reactive({
  name: "",
  description: "",
  price: null,
  categoryId: null
});

const products = ref([]);
const orders = ref([]);
const idempotencyKey = ref("");
const orderItems = ref([{ productId: null, quantity: 1, unitPrice: null }]);
const statusForm = reactive({
  orderId: null,
  status: "PENDING"
});

const registering = ref(false);
const loggingIn = ref(false);
const creatingCategory = ref(false);
const creatingProduct = ref(false);
const loadingProducts = ref(false);
const deletingProductId = ref(null);
const creatingOrder = ref(false);
const loadingOrders = ref(false);
const updatingStatus = ref(false);

function notify(message, type = "info") {
  globalMessage.value = message;
  globalMessageType.value = type;
}

function applyTheme() {
  theme.global.name.value = themeMode.value;
}

function toggleTheme() {
  themeMode.value = themeMode.value === "dark" ? "light" : "dark";
  localStorage.setItem("theme-mode", themeMode.value);
  applyTheme();
}

function switchPage(page) {
  const protectedPages = ["catalog", "orders"];
  if (!isAuthenticated.value && protectedPages.includes(page)) {
    currentPage.value = "login";
    notify("Please login to access catalog and orders.", "warning");
    return;
  }
  currentPage.value = page;
}

function logout() {
  authToken.value = "";
  localStorage.removeItem("auth-token");
  products.value = [];
  orders.value = [];
  currentPage.value = "login";
  notify("Logged out.", "info");
}

function getAuthHeaders() {
  if (!authToken.value) {
    return {};
  }
  return { Authorization: `Bearer ${authToken.value}` };
}

async function apiRequest(path, options = {}) {
  const method = options.method || "GET";
  const headers = {
    ...getAuthHeaders(),
    ...(options.headers || {})
  };

  if (options.body !== undefined) {
    headers["Content-Type"] = "application/json";
  }

  const response = await fetch(`${gatewayBaseUrl}${path}`, {
    method,
    headers,
    body: options.body === undefined ? undefined : JSON.stringify(options.body)
  });

  const contentType = response.headers.get("content-type") || "";
  const payload = contentType.includes("application/json") ? await response.json() : await response.text();

  if (!response.ok) {
    const message = typeof payload === "string" ? payload : JSON.stringify(payload);
    throw new Error(message || `HTTP ${response.status}`);
  }

  return payload;
}

async function pingGateway() {
  try {
    const data = await apiRequest("/q/health");
    notify(`Gateway reachable: ${data.status}`, "success");
  } catch (error) {
    notify(`Gateway ping failed: ${error.message}`, "error");
  }
}

async function registerUser() {
  registering.value = true;
  try {
    const data = await apiRequest("/api/v1/identity/register", {
      method: "POST",
      body: {
        email: registerForm.email,
        password: registerForm.password,
        role: registerForm.role
      }
    });
    authToken.value = data.accessToken;
    localStorage.setItem("auth-token", data.accessToken);
    currentPage.value = "catalog";
    await loadProducts(false);
    notify("Registration successful.", "success");
  } catch (error) {
    notify(`Registration failed: ${error.message}`, "error");
  } finally {
    registering.value = false;
  }
}

async function loginUser() {
  loggingIn.value = true;
  try {
    const data = await apiRequest("/api/v1/identity/login", {
      method: "POST",
      body: {
        email: loginForm.email,
        password: loginForm.password
      }
    });
    authToken.value = data.accessToken;
    localStorage.setItem("auth-token", data.accessToken);
    currentPage.value = "catalog";
    await loadProducts(false);
    notify("Login successful.", "success");
  } catch (error) {
    notify(`Login failed: ${error.message}`, "error");
  } finally {
    loggingIn.value = false;
  }
}

async function createCategory() {
  creatingCategory.value = true;
  try {
    const category = await apiRequest("/api/v1/catalog/categories", {
      method: "POST",
      body: { name: categoryName.value }
    });
    categoryName.value = "";
    notify(`Category created with ID ${category.id}.`, "success");
  } catch (error) {
    notify(`Create category failed: ${error.message}`, "error");
  } finally {
    creatingCategory.value = false;
  }
}

async function createProduct() {
  creatingProduct.value = true;
  try {
    await apiRequest("/api/v1/catalog/products", {
      method: "POST",
      body: {
        name: productForm.name,
        description: productForm.description,
        price: productForm.price,
        categoryId: productForm.categoryId
      }
    });
    productForm.name = "";
    productForm.description = "";
    productForm.price = null;
    productForm.categoryId = null;
    notify("Product created.", "success");
    await loadProducts(false);
  } catch (error) {
    notify(`Create product failed: ${error.message}`, "error");
  } finally {
    creatingProduct.value = false;
  }
}

async function loadProducts(showAuthWarning = true) {
  if (!authToken.value) {
    products.value = [];
    if (showAuthWarning) {
      notify("Please login to load products.", "warning");
    }
    return;
  }
  loadingProducts.value = true;
  try {
    products.value = await apiRequest("/api/v1/catalog/products?page=0&limit=20");
  } catch (error) {
    notify(`Load products failed: ${error.message}`, "error");
  } finally {
    loadingProducts.value = false;
  }
}

async function deleteProduct(productId) {
  deletingProductId.value = productId;
  try {
    await apiRequest(`/api/v1/catalog/products/${productId}`, {
      method: "DELETE"
    });
    notify(`Product ${productId} soft deleted.`, "success");
    await loadProducts(false);
  } catch (error) {
    notify(`Delete product failed: ${error.message}`, "error");
  } finally {
    deletingProductId.value = null;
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
      headers: {
        "Idempotency-Key": idempotencyKey.value
      },
      body: {
        items: orderItems.value.map(item => ({
          productId: item.productId,
          quantity: item.quantity,
          unitPrice: item.unitPrice
        }))
      }
    });
    notify("Order created.", "success");
    idempotencyKey.value = "";
    orderItems.value = [{ productId: null, quantity: 1, unitPrice: null }];
    await loadOrders(false);
  } catch (error) {
    notify(`Create order failed: ${error.message}`, "error");
  } finally {
    creatingOrder.value = false;
  }
}

async function loadOrders(showAuthWarning = true) {
  if (!authToken.value) {
    orders.value = [];
    if (showAuthWarning) {
      notify("Please login to load orders.", "warning");
    }
    return;
  }
  loadingOrders.value = true;
  try {
    orders.value = await apiRequest("/api/v1/orders?page=0&limit=20");
  } catch (error) {
    notify(`Load orders failed: ${error.message}`, "error");
  } finally {
    loadingOrders.value = false;
  }
}

async function updateOrderStatus() {
  updatingStatus.value = true;
  try {
    await apiRequest(`/api/v1/orders/${statusForm.orderId}/status`, {
      method: "PUT",
      body: {
        status: statusForm.status
      }
    });
    notify("Order status updated.", "success");
    await loadOrders(false);
  } catch (error) {
    notify(`Update status failed: ${error.message}`, "error");
  } finally {
    updatingStatus.value = false;
  }
}

onMounted(() => {
  applyTheme();
  if (authToken.value) {
    loadProducts(false);
  }
});
</script>

<style scoped>
.text-right {
  text-align: right;
}
</style>
