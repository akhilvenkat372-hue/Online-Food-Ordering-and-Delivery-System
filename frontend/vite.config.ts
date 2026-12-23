import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/auth': { target: 'http://localhost:8080', changeOrigin: true },
      '/users': { target: 'http://localhost:8080', changeOrigin: true },
      '/products': { target: 'http://localhost:8080', changeOrigin: true },
      '/categories': { target: 'http://localhost:8080', changeOrigin: true },
      '/carts': { target: 'http://localhost:8080', changeOrigin: true },
      '/wishlists': { target: 'http://localhost:8080', changeOrigin: true },
      '/orders': { target: 'http://localhost:8080', changeOrigin: true },
      '/payments': { target: 'http://localhost:8080', changeOrigin: true },
      '/inventory': { target: 'http://localhost:8080', changeOrigin: true },
      '/deliveries': { target: 'http://localhost:8080', changeOrigin: true },
      '/notifications': { target: 'http://localhost:8080', changeOrigin: true },
    },
  },
});
