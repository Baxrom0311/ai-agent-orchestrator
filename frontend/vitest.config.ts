/// <reference types="vitest" />
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Separate config for tests so the production Vite config stays focused on the
// dev server and proxy. Vitest reads this when invoked via `npm test`.
export default defineConfig({
  plugins: [react()],
  test: {
    environment: 'jsdom',
    // jsdom defaults to about:blank which is an "opaque origin"; localStorage
    // throws SecurityError under that origin (see whatwg-storage spec).
    // Pin a real URL so window.localStorage works in tests.
    environmentOptions: {
      jsdom: {
        url: 'http://localhost/',
      },
    },
    globals: true,
    setupFiles: ['./src/test/setup.ts'],
    css: false,
    include: ['src/**/__tests__/**/*.{test,spec}.{ts,tsx}'],
  },
})
