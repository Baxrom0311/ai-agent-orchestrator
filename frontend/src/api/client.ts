import axios, {
  AxiosError,
  AxiosHeaders,
  AxiosRequestConfig,
  InternalAxiosRequestConfig,
} from 'axios'
import {
  clearTokens,
  getRefreshToken,
  getToken,
  setAccessToken,
  setTokens,
} from '../utils/token'
import type { Token } from '../types'

interface RetryConfig extends InternalAxiosRequestConfig {
  _retry?: boolean
  _skipAuthRefresh?: boolean
}

// 30s timeout protects the UI from hanging requests (e.g. backend stalled
// behind a slow upload). Long uploads should pass an explicit per-request
// timeout override if they need more.
const client = axios.create({ baseURL: '/api', timeout: 30_000 })

// Shared in-flight refresh promise so concurrent 401s coalesce into one /auth/refresh call.
let refreshPromise: Promise<string | null> | null = null

async function performRefresh(): Promise<string | null> {
  const refreshToken = getRefreshToken()
  if (!refreshToken) return null

  try {
    // Use our own client with `_skipAuthRefresh` so the response interceptor
    // does NOT try to refresh recursively if /auth/refresh itself returns 401.
    // Going through `client` (instead of a bare axios instance) keeps the
    // baseURL, adapters, and test mocks consistent.
    const { data } = await client.post<Token>(
      '/auth/refresh',
      { refresh_token: refreshToken },
      withoutAuthRefresh({ headers: { 'Content-Type': 'application/json' } }),
    )
    if (data.refresh_token) {
      setTokens(data.access_token, data.refresh_token)
    } else {
      setAccessToken(data.access_token)
    }
    return data.access_token
  } catch {
    clearTokens()
    return null
  }
}

function refreshAccessToken(): Promise<string | null> {
  if (!refreshPromise) {
    refreshPromise = performRefresh().finally(() => {
      // Reset so future 401s can trigger a new attempt.
      refreshPromise = null
    })
  }
  return refreshPromise
}

function redirectToLogin() {
  // Avoid bouncing if we're already on the login page.
  if (typeof window === 'undefined') return
  if (window.location.pathname !== '/login') {
    window.location.href = '/login'
  }
}

client.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    const headers = (config.headers ??= new AxiosHeaders())
    if (typeof (headers as AxiosHeaders).set === 'function') {
      ;(headers as AxiosHeaders).set('Authorization', `Bearer ${token}`)
    } else {
      ;(headers as Record<string, string>)['Authorization'] = `Bearer ${token}`
    }
  }
  return config
})

client.interceptors.response.use(
  (res) => res,
  async (err: AxiosError) => {
    const original = err.config as RetryConfig | undefined

    if (
      err.response?.status === 401 &&
      original &&
      !original._retry &&
      !original._skipAuthRefresh
    ) {
      original._retry = true

      const newToken = await refreshAccessToken()
      if (newToken) {
        const headers = (original.headers ??= new AxiosHeaders())
        if (typeof (headers as AxiosHeaders).set === 'function') {
          ;(headers as AxiosHeaders).set('Authorization', `Bearer ${newToken}`)
        } else {
          ;(headers as Record<string, string>)['Authorization'] = `Bearer ${newToken}`
        }
        return client(original)
      }

      clearTokens()
      redirectToLogin()
    }

    return Promise.reject(err)
  },
)

/** Helper for callers that explicitly do NOT want refresh-on-401 (login/refresh themselves). */
export function withoutAuthRefresh(config: AxiosRequestConfig = {}): AxiosRequestConfig {
  return { ...config, _skipAuthRefresh: true } as RetryConfig
}

export default client
