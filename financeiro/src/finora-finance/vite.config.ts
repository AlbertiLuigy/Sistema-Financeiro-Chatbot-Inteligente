import { defineConfig } from 'vite';
import { svelte, vitePreprocess } from '@sveltejs/vite-plugin-svelte';

export default defineConfig({
  plugins: [svelte({ preprocess: vitePreprocess() })],
  server: {
    host: '0.0.0.0',
    proxy: { '/api': { target: 'http://localhost:8080', changeOrigin: true } }
  }
});
