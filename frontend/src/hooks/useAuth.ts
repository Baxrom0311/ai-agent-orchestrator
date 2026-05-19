import { getToken, clearTokens } from '../utils/token'

export function useAuth() {
  const token = getToken()
  const logout = () => { clearTokens(); window.location.href = '/login' }
  return { token, logout }
}
