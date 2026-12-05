import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  // where the site is served from, set by the deploy workflow: "/" locally and on https://slowprints.github.io/;
  // "/<repo>/" when the repo isn't named <owner>.github.io (e.g. https://slowkeith.github.io/slowprints/)
  base: process.env.VITE_BASE_PATH ?? '/',
})
