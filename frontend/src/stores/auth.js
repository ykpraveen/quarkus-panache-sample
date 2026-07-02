import { defineStore } from "pinia";

export const useAuthStore = defineStore("auth", {
  state: () => ({
    token: ""
  }),
  getters: {
    isAuthenticated: (state) => !!state.token,
    authHeaders: (state) => (state.token ? { Authorization: `Bearer ${state.token}` } : {})
  },
  actions: {
    setToken(token) {
      this.token = token;
    },
    logout() {
      this.token = "";
    }
  },
  persist: {
    key: "auth",
    pick: ["token"]
  }
});
