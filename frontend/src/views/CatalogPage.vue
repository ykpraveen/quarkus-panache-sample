<template>
  <v-row>
    <v-col cols="12" md="4">
      <v-card rounded="xl" class="mb-4" elevation="4">
        <v-card-title class="d-flex align-center">
          <v-icon icon="mdi-shape-plus" class="mr-2" />
          Category
        </v-card-title>
        <v-card-text>
          <v-form @submit.prevent="createCategory">
            <v-text-field
              v-model="categoryName"
              label="Category name"
              :rules="[required]"
              variant="outlined"
              prepend-inner-icon="mdi-shape"
              hide-details="auto"
            />
            <v-btn color="primary" :loading="creatingCategory" type="submit" class="mt-3" rounded="pill" block>
              <v-icon icon="mdi-plus" start /> Create
            </v-btn>
          </v-form>
        </v-card-text>
      </v-card>

      <v-card rounded="xl" elevation="4">
        <v-card-title class="d-flex align-center">
          <v-icon icon="mdi-cart-plus" class="mr-2" />
          Product
        </v-card-title>
        <v-card-text>
          <v-form @submit.prevent="createProduct">
            <v-text-field v-model="productForm.name" label="Name" :rules="[required]" variant="outlined" prepend-inner-icon="mdi-package-variant" hide-details="auto" class="mb-3" />
            <v-textarea v-model="productForm.description" label="Description" rows="3" variant="outlined" prepend-inner-icon="mdi-text" hide-details="auto" class="mb-3" />
            <v-text-field v-model.number="productForm.price" label="Price" type="number" min="0.01" step="0.01" :rules="[positivePrice]" variant="outlined" prepend-inner-icon="mdi-currency-usd" hide-details="auto" class="mb-3" />
            <v-text-field
              v-model.number="productForm.categoryId"
              label="Category ID"
              type="number"
              min="1"
              :rules="[positiveInt]"
              variant="outlined"
              prepend-inner-icon="mdi-shape"
              hint="Use the ID returned when creating a category."
              persistent-hint
            />
            <v-btn color="primary" :loading="creatingProduct" type="submit" rounded="pill" block class="mt-2">
              <v-icon icon="mdi-plus" start /> Create
            </v-btn>
          </v-form>
        </v-card-text>
      </v-card>
    </v-col>

    <v-col cols="12" md="8">
      <v-card rounded="xl" elevation="4">
        <v-card-title class="d-flex align-center">
          <v-icon icon="mdi-package-variant-closed" class="mr-2" />
          Products
          <v-spacer />
          <v-btn size="small" variant="outlined" :loading="loadingProducts" @click="loadProducts" prepend-icon="mdi-refresh" rounded="pill">Refresh</v-btn>
        </v-card-title>
        <v-divider />
        <v-card-text class="pa-0">
          <v-data-table
            :headers="productHeaders"
            :items="products"
            :loading="loadingProducts"
            loading-text="Loading products..."
            density="comfortable"
            hover
            no-data-text="No products found."
            class="rounded-b-xl"
          >
            <template v-slot:item.price="{ value }">
              <span class="font-weight-medium">${{ Number(value).toFixed(2) }}</span>
            </template>
            <template v-slot:item.category="{ item }">
              <v-chip size="small" color="secondary" variant="tonal">
                {{ item.category?.name ?? item.category?.id ?? "-" }}
              </v-chip>
            </template>
            <template v-slot:item.actions="{ item }">
              <v-btn
                size="small"
                color="error"
                variant="text"
                icon="mdi-delete"
                :loading="deletingProductId === item.id"
                @click="confirmDeleteProduct(item)"
                :title="'Delete product'"
              />
            </template>
          </v-data-table>
        </v-card-text>
      </v-card>
    </v-col>
  </v-row>

  <ConfirmDialog
    v-model="deleteDialog"
    title="Delete product?"
    message="Are you sure you want to soft-delete this product?"
    @confirm="doDeleteProduct"
  />
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { useAuthStore } from "../stores/auth";
import { useNotifyStore } from "../stores/notify";
import { apiRequest } from "../api";
import ConfirmDialog from "../components/ConfirmDialog.vue";

const auth = useAuthStore();
const notify = useNotifyStore();

const productHeaders = [
  { title: "ID", key: "id", width: 80 },
  { title: "Name", key: "name" },
  { title: "Price", key: "price", align: "end" },
  { title: "Category", key: "category", sortable: false },
  { title: "", key: "actions", align: "end", sortable: false, width: 80 }
];

const categoryName = ref("");
const productForm = reactive({ name: "", description: "", price: null, categoryId: null });
const products = ref([]);
const creatingCategory = ref(false);
const creatingProduct = ref(false);
const loadingProducts = ref(false);
const deletingProductId = ref(null);
const deleteDialog = ref(false);
const productToDelete = ref(null);

function required(v) { return !!v || "This field is required"; }
function positivePrice(v) { return v === null || v === "" || Number(v) > 0 || "Must be positive"; }
function positiveInt(v) { return v === null || v === "" || (Number.isInteger(Number(v)) && Number(v) > 0) || "Must be a positive integer"; }

function confirmDeleteProduct(product) {
  productToDelete.value = product;
  deleteDialog.value = true;
}

async function doDeleteProduct() {
  const productId = productToDelete.value?.id;
  if (!productId) return;
  deletingProductId.value = productId;
  try {
    await apiRequest(`/api/v1/catalog/products/${productId}`, {
      method: "DELETE",
      token: auth.token
    });
    notify.show(`Product ${productId} deleted.`, "success");
    await loadProducts();
  } catch (error) {
    notify.show(`Delete failed: ${error.message}`, "error");
  } finally {
    deletingProductId.value = null;
    productToDelete.value = null;
  }
}

async function createCategory() {
  creatingCategory.value = true;
  try {
    const category = await apiRequest("/api/v1/catalog/categories", {
      method: "POST",
      body: { name: categoryName.value },
      token: auth.token
    });
    categoryName.value = "";
    notify.show(`Category created with ID ${category.id}.`, "success");
  } catch (error) {
    notify.show(`Create category failed: ${error.message}`, "error");
  } finally {
    creatingCategory.value = false;
  }
}

async function createProduct() {
  creatingProduct.value = true;
  try {
    await apiRequest("/api/v1/catalog/products", {
      method: "POST",
      body: { ...productForm },
      token: auth.token
    });
    productForm.name = "";
    productForm.description = "";
    productForm.price = null;
    productForm.categoryId = null;
    notify.show("Product created.", "success");
    await loadProducts();
  } catch (error) {
    notify.show(`Create product failed: ${error.message}`, "error");
  } finally {
    creatingProduct.value = false;
  }
}

async function loadProducts() {
  loadingProducts.value = true;
  try {
    products.value = await apiRequest("/api/v1/catalog/products?page=0&limit=20", {
      token: auth.token
    });
  } catch (error) {
    notify.show(`Load products failed: ${error.message}`, "error");
  } finally {
    loadingProducts.value = false;
  }
}

onMounted(loadProducts);
</script>
