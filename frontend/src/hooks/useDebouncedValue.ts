import { useEffect, useState } from 'react'

/**
 * Returns a value that only updates [delay] ms after the input has stopped
 * changing. Useful for tying React Query keys to text inputs without
 * hammering the backend on every keystroke.
 */
export function useDebouncedValue<T>(value: T, delay = 250): T {
  const [debounced, setDebounced] = useState(value)

  useEffect(() => {
    const handle = window.setTimeout(() => setDebounced(value), delay)
    return () => window.clearTimeout(handle)
  }, [value, delay])

  return debounced
}
