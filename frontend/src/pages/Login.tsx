import { useState, FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { useQueryClient } from '@tanstack/react-query'
import { login } from '../api/auth'
import { setTokens } from '../utils/token'
import { toApiError } from '../api/errors'
import { AUTH_ME_QUERY_KEY } from '../hooks/useAuth'

export default function Login() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()
  const qc = useQueryClient()

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      const data = await login(email, password)
      setTokens(data.access_token, data.refresh_token)
      // Force /auth/me to refetch so PrivateRoute sees fresh admin status.
      await qc.invalidateQueries({ queryKey: AUTH_ME_QUERY_KEY })
      navigate('/', { replace: true })
    } catch (err) {
      const apiErr = toApiError(err)
      // Don't leak which credential was wrong — backend already does the right thing,
      // but we should show its translated message when present.
      setError(
        apiErr.status === 401 || apiErr.status === 400
          ? "Email yoki parol noto'g'ri"
          : apiErr.message,
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-100">
      <form onSubmit={handleSubmit} className="bg-white p-8 rounded shadow w-full max-w-sm space-y-4">
        <h1 className="text-xl font-bold text-center">Kitobxon Admin</h1>
        {error && <p role="alert" className="text-red-600 text-sm">{error}</p>}
        <input
          type="email"
          placeholder="Email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
          autoComplete="email"
          className="w-full border rounded px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
          aria-label="Email"
        />
        <input
          type="password"
          placeholder="Parol"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
          autoComplete="current-password"
          className="w-full border rounded px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
          aria-label="Parol"
        />
        <button
          type="submit"
          disabled={loading}
          className="w-full bg-blue-600 text-white py-2 rounded hover:bg-blue-700 disabled:opacity-50 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2"
        >
          {loading ? 'Kirish...' : 'Kirish'}
        </button>
      </form>
    </div>
  )
}
