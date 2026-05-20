import client, { withoutAuthRefresh } from './client'
import type { Token, User } from '../types'

export async function login(email: string, password: string): Promise<Token> {
  const { data } = await client.post<Token>(
    '/auth/login',
    { email, password },
    withoutAuthRefresh(),
  )
  return data
}

export async function register(
  email: string,
  password: string,
  fullName: string,
): Promise<User> {
  const { data } = await client.post<User>(
    '/auth/register',
    { email, password, full_name: fullName },
    withoutAuthRefresh(),
  )
  return data
}

export async function refresh(refreshToken: string): Promise<Token> {
  const { data } = await client.post<Token>(
    '/auth/refresh',
    { refresh_token: refreshToken },
    withoutAuthRefresh(),
  )
  return data
}

export async function logout(): Promise<void> {
  // Backend revokes refresh tokens for the current user; access tokens are short-lived.
  await client.post('/auth/logout')
}

export async function getMe(): Promise<User> {
  const { data } = await client.get<User>('/auth/me')
  return data
}
