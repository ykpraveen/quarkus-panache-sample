import { createRouter, createWebHistory } from "vue-router";

import LoginPage from "./views/LoginPage.vue";
import RegisterPage from "./views/RegisterPage.vue";
import CatalogPage from "./views/CatalogPage.vue";
import OrdersPage from "./views/OrdersPage.vue";

const routes = [
  { path: "/", redirect: "/catalog" },
  { path: "/login", name: "Login", component: LoginPage, meta: { transition: "slide-fade" } },
  { path: "/register", name: "Register", component: RegisterPage, meta: { transition: "slide-fade" } },
  { path: "/catalog", name: "Catalog", component: CatalogPage, meta: { requiresAuth: true, transition: "slide-fade" } },
  { path: "/orders", name: "Orders", component: OrdersPage, meta: { requiresAuth: true, transition: "slide-fade" } }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach(async (to, from, next) => {
  if (to.meta.requiresAuth) {
    const { useAuthStore } = await import("./stores/auth");
    const auth = useAuthStore();
    if (!auth.isAuthenticated) {
      next({ name: "Login", query: { redirect: to.fullPath } });
      return;
    }
  }
  next();
});

export default router;
