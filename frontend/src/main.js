import { createApp } from "vue";
import { createPinia } from "pinia";
import piniaPluginPersistedstate from "pinia-plugin-persistedstate";
import App from "./App.vue";
import router from "./router";
import "vuetify/styles";
import "@mdi/font/css/materialdesignicons.min.css";
import { createVuetify } from "vuetify";
import * as components from "vuetify/components";
import * as directives from "vuetify/directives";

const vuetify = createVuetify({
  components,
  directives,
  icons: {
    defaultSet: "mdi"
  },
  theme: {
    defaultTheme: "dark",
    themes: {
      dark: {
        colors: {
          surface: "#1e1e2e",
          background: "#11111b",
          primary: "#89b4fa",
          secondary: "#a6e3a1",
          error: "#f38ba8",
          warning: "#fab387",
          info: "#74c7ec",
          success: "#a6e3a1"
        }
      },
      light: {
        colors: {
          surface: "#ffffff",
          background: "#f5f5f9",
          primary: "#1e66f5",
          secondary: "#40a02b",
          error: "#d20f39",
          warning: "#fe640b",
          info: "#04a5e5",
          success: "#40a02b"
        }
      }
    }
  }
});

const pinia = createPinia();
pinia.use(piniaPluginPersistedstate);

createApp(App).use(pinia).use(router).use(vuetify).mount("#app");
