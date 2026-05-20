import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import MockAdapter from 'axios-mock-adapter'
import client, { withoutAuthRefresh } from '../api/client'
import { clearTokens, getToken, setTokens } from '../utils/token'

/**
 * The axios client owns two security-sensitive behaviours:
 *  1. It must add `Authorization: Bearer <access>` to every request when a
 *     token exists in localStorage.
 *  2. On 401 it must call `/auth/refresh` exactly once for concurrent
 *     requests and replay them with the new token. If refresh fails it
 *     must clear tokens.
 *
 * These tests pin both behaviours so future refactors can't quietly break
 * the auth boundary.
 */
describe('axios client interceptors', () => {
  let mock: MockAdapter

  beforeEach(() => {
    mock = new MockAdapter(client)
    clearTokens()
    // Pre-populate a token so the request interceptor has something to attach.
    setTokens('access-1', 'refresh-1')
  })

  afterEach(() => {
    mock.restore()
    clearTokens()
    vi.restoreAllMocks()
  })

  it('adds the Authorization header when a token is present', async () => {
    let seenAuth: string | undefined
    mock.onGet('/auth/me').reply((cfg) => {
      seenAuth = cfg.headers?.Authorization as string | undefined
      return [200, { id: 1, email: 'a@b.com', full_name: 'A', is_admin: true, created_at: '', updated_at: '' }]
    })

    const res = await client.get('/auth/me')
    expect(res.status).toBe(200)
    expect(seenAuth).toBe('Bearer access-1')
  })

  it('omits the Authorization header when no token is stored', async () => {
    clearTokens()
    let seenAuth: string | undefined
    mock.onGet('/public').reply((cfg) => {
      seenAuth = cfg.headers?.Authorization as string | undefined
      return [200, {}]
    })

    await client.get('/public')
    expect(seenAuth).toBeUndefined()
  })

  it('refreshes the token once on 401 and replays the request', async () => {
    let getMeCalls = 0
    let refreshCalls = 0

    mock.onGet('/auth/me').reply(() => {
      getMeCalls += 1
      const token = getToken()
      // First call: stale access token → 401. After refresh it becomes 'access-2' → 200.
      if (token === 'access-2') {
        return [200, { id: 1, email: 'a@b.com', full_name: 'A', is_admin: true, created_at: '', updated_at: '' }]
      }
      return [401, { detail: 'expired' }]
    })

    mock.onPost('/auth/refresh').reply(() => {
      refreshCalls += 1
      return [200, { access_token: 'access-2', refresh_token: 'refresh-2', token_type: 'bearer' }]
    })

    const res = await client.get('/auth/me')
    expect(res.status).toBe(200)
    expect(getMeCalls).toBe(2) // initial 401 + replay
    expect(refreshCalls).toBe(1)
    expect(getToken()).toBe('access-2')
  })

  it('clears tokens when refresh itself fails', async () => {
    mock.onGet('/protected').reply(401, { detail: 'expired' })
    mock.onPost('/auth/refresh').reply(401, { detail: 'invalid refresh' })

    // Stub out the redirect to login so jsdom doesn't try to navigate.
    const origLocation = window.location
    Object.defineProperty(window, 'location', {
      configurable: true,
      value: { ...origLocation, pathname: '/books', href: '' },
    })

    await expect(client.get('/protected')).rejects.toMatchObject({
      response: { status: 401 },
    })
    expect(getToken()).toBeNull()

    Object.defineProperty(window, 'location', {
      configurable: true,
      value: origLocation,
    })
  })

  it('does not attempt a refresh when the caller opts out', async () => {
    let refreshCalls = 0
    mock.onPost('/auth/refresh').reply(() => {
      refreshCalls += 1
      return [200, { access_token: 'access-2', refresh_token: 'refresh-2', token_type: 'bearer' }]
    })
    mock.onPost('/auth/login').reply(401, { detail: "noto'g'ri" })

    await expect(
      client.post('/auth/login', { email: 'a@b.com', password: 'x' }, withoutAuthRefresh()),
    ).rejects.toMatchObject({ response: { status: 401 } })
    expect(refreshCalls).toBe(0)
  })
})
