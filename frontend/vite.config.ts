import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Dev proxy: the browser talks only to :5173, which forwards API and WebSocket traffic to Spring Boot.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
      '/ws': { target: 'ws://localhost:8080', ws: true },
    },
  },
})
