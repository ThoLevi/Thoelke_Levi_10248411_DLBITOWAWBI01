import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Der Dev-Server leitet /api an das Spring-Backend weiter (kein CORS nötig).
export default defineConfig({
  plugins: [react()],
  server: { proxy: { '/api': 'http://localhost:8080' } },
})
