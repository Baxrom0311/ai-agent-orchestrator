import '@testing-library/jest-dom/vitest'
import { afterEach } from 'vitest'
import { cleanup } from '@testing-library/react'

// Node 22+ ships an experimental `localStorage` global that, when no
// `--localstorage-file` is configured, is just a plain empty object missing
// `setItem`/`getItem` etc. That global shadows jsdom's window.localStorage,
// so any code under test that does `localStorage.setItem(...)` blows up with
// "setItem is not a function". We install a tiny in-memory Storage shim here
// so tests behave like a real browser.
class MemoryStorage implements Storage {
  private store = new Map<string, string>()

  get length(): number {
    return this.store.size
  }

  clear(): void {
    this.store.clear()
  }

  getItem(key: string): string | null {
    return this.store.has(key) ? this.store.get(key)! : null
  }

  key(index: number): string | null {
    return Array.from(this.store.keys())[index] ?? null
  }

  removeItem(key: string): void {
    this.store.delete(key)
  }

  setItem(key: string, value: string): void {
    this.store.set(key, String(value))
  }
}

function installStorage(name: 'localStorage' | 'sessionStorage') {
  const storage = new MemoryStorage()
  Object.defineProperty(window, name, {
    configurable: true,
    enumerable: true,
    value: storage,
    writable: false,
  })
  Object.defineProperty(globalThis, name, {
    configurable: true,
    enumerable: true,
    value: storage,
    writable: false,
  })
}

installStorage('localStorage')
installStorage('sessionStorage')

// Reset DOM and storage between tests so token state from one case
// cannot leak into the next.
afterEach(() => {
  cleanup()
  try {
    window.localStorage.clear()
    window.sessionStorage.clear()
  } catch {
    /* ignore — some environments forbid storage access */
  }
})
