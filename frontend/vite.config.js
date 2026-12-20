import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Le proxy renvoie les appels vers le backend Spring Boot (port 8081).
// Comme ca le navigateur croit que tout vient de localhost:5173 :
// le cookie de session marche sans souci.
// Attention : les pages React ne doivent pas commencer par /login ou /admin/
const backend = 'http://localhost:8081'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': backend,
      '/login': backend,
      '/logout': backend,
      '/admin/': backend,
      '/uploads': backend,
    },
  },
})
