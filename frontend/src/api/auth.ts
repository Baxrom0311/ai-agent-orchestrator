import client from './client'
import type { Token, User } from '../types'

export async function login(email: string, password: string): Promise<Token> {
  const { data } = await client.post<Token>('/auth/login', { email, password })
  return data
}

export async function getMe(): Promise<User> {
  const { data } = await client.get<User>('/auth/me')
  return data
}
