import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  build: {
    // Browsers required by the technical task (section 4.5). Vite's default target is newer
    // (Chrome 111, Safari 16.4) and rewrites media queries into range syntax that
    // Chrome 100-103 and Safari 15-16.3 do not understand.
    target: ['chrome100', 'edge100', 'firefox100', 'safari15'],
  },
  server: {
    port: 5173,
    // In development, requests to /api are forwarded to the Spring Boot backend.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
