import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Member 1 can submit the starter fixtures before the other two services are merged.
export default defineConfig(({ mode }) => {
  const target = mode === 'simulator' ? 'http://127.0.0.1:8088' : 'http://127.0.0.1:8081'
  return {
    plugins: [react()],
    server: {
      host: '127.0.0.1', port: 5173, strictPort: true,
      proxy: { '/api': target, '/health': target }
    }
  }
})
