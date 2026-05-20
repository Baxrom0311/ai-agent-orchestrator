const ACCESS_KEY = 'kitobxon_token'
const REFRESH_KEY = 'kitobxon_refresh'

export function getToken(): string | null {
  try {
    return localStorage.getItem(ACCESS_KEY)
  } catch {
    return null
  }
}

export function getRefreshToken(): string | null {
  try {
    return localStorage.getItem(REFRESH_KEY)
  } catch {
    return null
  }
}

export function setTokens(access: string, refresh: string) {
  try {
    localStorage.setItem(ACCESS_KEY, access)
    localStorage.setItem(REFRESH_KEY, refresh)
  } catch {
    /* storage might be disabled — silently ignore */
  }
}

export function setAccessToken(access: string) {
  try {
    localStorage.setItem(ACCESS_KEY, access)
  } catch {
    /* ignore */
  }
}

export function clearTokens() {
  try {
    localStorage.removeItem(ACCESS_KEY)
    localStorage.removeItem(REFRESH_KEY)
  } catch {
    /* ignore */
  }
}

export function hasTokens(): boolean {
  return Boolean(getToken())
}
