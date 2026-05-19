import client from './client'
import type { Category } from '../types'

export async function fetchCategories(): Promise<Category[]> {
  const { data } = await client.get<Category[]>('/categories')
  return data
}

export async function createCategory(body: { name: string; description?: string }): Promise<Category> {
  const { data } = await client.post<Category>('/categories', body)
  return data
}
