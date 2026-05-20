import { useQuery, useQueryClient } from '@tanstack/react-query'
import { getMe, logout as apiLogout } from '../api/auth'
import { clearTokens, hasTokens } from '../utils/token'
import type { User } from '../types'

const ME_QUERY_KEY = ['auth', 'me'] as const

export function useAuth() {
  const qc = useQueryClient()
  const tokenPresent = hasTokens()

  const { data: me, isLoading, isFetching, error } = useQuery<User>({
    queryKey: ME_QUERY_KEY,
    queryFn: getMe,
    enabled: tokenPresent,
    retry: false,
    staleTime: 5 * 60 * 1000,
  })

  const isAuthenticated = tokenPresent && !!me
  const isAdmin = !!me?.is_admin

  async function logout() {
    try {
      if (tokenPresent) {
        await apiLogout()
      }
    } catch {
      /* even if backend revoke fails, drop local creds */
    } finally {
      clearTokens()
      qc.clear()
      if (typeof window !== 'undefined') {
        window.location.href = '/login'
      }
    }
  }

  return {
    me: me ?? null,
    isAuthenticated,
    isAdmin,
    // While the /auth/me query is in-flight on initial load we should not flicker the user
    // back to /login.
    isLoading: tokenPresent && (isLoading || isFetching) && !me,
    error,
    logout,
  }
}

export const AUTH_ME_QUERY_KEY = ME_QUERY_KEY
