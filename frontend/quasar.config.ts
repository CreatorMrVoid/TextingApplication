import { defineConfig } from "@quasar/app-vite";

export default defineConfig(() => {
  return {
    boot: ["i18n", "axios"],

    css: ["app.scss"],

    extras: ["roboto-font", "material-icons"],

    build: {
      target: {
        browser: ["es2022", "firefox115", "chrome115", "safari16"],
        node: "node22",
      },
      typescript: {
        strict: true,
        vueShim: true,
      },
      vueRouterMode: "history",
    },

    devServer: {
      port: 9000,
      open: false,
      proxy: {
        "/api/ws": {
          target: process.env.VITE_BACKEND_PROXY || "http://localhost:8080",
          ws: true,
          changeOrigin: true,
        },
        "/api": {
          target: process.env.VITE_BACKEND_PROXY || "http://localhost:8080",
          changeOrigin: true,
        },
      },
    },

    framework: {
      config: {
        dark: "auto",
        notify: {
          position: "top-right",
          timeout: 3000,
        },
      },
      plugins: ["Notify", "Dialog", "LocalStorage", "Dark"],
    },

    animations: [],
  };
});
