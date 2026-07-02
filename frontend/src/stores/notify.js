import { defineStore } from "pinia";

export const useNotifyStore = defineStore("notify", {
  state: () => ({
    visible: false,
    message: "",
    color: "info"
  }),
  actions: {
    show(message, color = "info") {
      this.message = message;
      this.color = color;
      this.visible = true;
    },
    hide() {
      this.visible = false;
    }
  }
});
