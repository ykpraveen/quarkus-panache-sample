import { defineStore } from "pinia";

export const useThemeStore = defineStore("theme", {
  state: () => ({
    mode: "dark"
  }),
  getters: {
    isDark: (state) => state.mode === "dark"
  },
  actions: {
    toggle() {
      this.mode = this.mode === "dark" ? "light" : "dark";
    },
    setMode(mode) {
      this.mode = mode;
    }
  },
  persist: {
    key: "theme-mode",
    pick: ["mode"]
  }
});
