import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

const GATEWAY_URL = 'http://localhost:8888'

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 5173,
    proxy: {
      '/auth': GATEWAY_URL,
      '/doctors': GATEWAY_URL,
      '/appointments': GATEWAY_URL,
      '/notifications': GATEWAY_URL,
    },
  },
})
