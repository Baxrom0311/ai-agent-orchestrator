import { describe, expect, it } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import MockAdapter from 'axios-mock-adapter'
import client from '../api/client'
import Login from '../pages/Login'
import { getToken, getRefreshToken } from '../utils/token'

/**
 * Smoke test for the login screen. We're not testing TanStack Query nor
 * react-router internals — only that:
 *   - the form renders with email + password inputs and a submit button,
 *   - successful login persists tokens and redirects to "/",
 *   - a 401 surfaces a localized error to the user.
 */
function renderLogin() {
  const qc = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  })
  return render(
    <QueryClientProvider client={qc}>
      <MemoryRouter initialEntries={['/login']}>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/" element={<div>HOME</div>} />
        </Routes>
      </MemoryRouter>
    </QueryClientProvider>,
  )
}

describe('Login page', () => {
  it('renders email, password, and submit', () => {
    renderLogin()
    expect(screen.getByLabelText(/email/i)).toBeInTheDocument()
    expect(screen.getByLabelText(/parol/i)).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /kirish/i })).toBeInTheDocument()
  })

  it('persists tokens and navigates home on success', async () => {
    const mock = new MockAdapter(client)
    try {
      mock.onPost('/auth/login').reply(200, {
        access_token: 'a-token',
        refresh_token: 'r-token',
        token_type: 'bearer',
      })

      renderLogin()
      const user = userEvent.setup()
      await user.type(screen.getByLabelText(/email/i), 'admin@example.com')
      await user.type(screen.getByLabelText(/parol/i), 'hunter22!')
      await user.click(screen.getByRole('button', { name: /kirish/i }))

      await waitFor(() => expect(screen.getByText('HOME')).toBeInTheDocument())
      expect(getToken()).toBe('a-token')
      expect(getRefreshToken()).toBe('r-token')
    } finally {
      mock.restore()
    }
  })

  it('shows a localized message on bad credentials', async () => {
    const mock = new MockAdapter(client)
    try {
      mock.onPost('/auth/login').reply(401, { detail: 'invalid credentials' })

      renderLogin()
      const user = userEvent.setup()
      await user.type(screen.getByLabelText(/email/i), 'admin@example.com')
      await user.type(screen.getByLabelText(/parol/i), 'wrong-password')
      await user.click(screen.getByRole('button', { name: /kirish/i }))

      const alert = await screen.findByRole('alert')
      expect(alert).toHaveTextContent(/email yoki parol/i)
      expect(getToken()).toBeNull()
    } finally {
      mock.restore()
    }
  })
})
