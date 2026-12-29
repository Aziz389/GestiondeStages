import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // En développement, Vite transmet les appels /api à Spring Boot.
    // Pour le navigateur, le front et l'API ont la même origine :
    // le cookie de session fonctionne et il n'y a pas de CORS à configurer.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
