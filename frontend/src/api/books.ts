import client from './client'
import type { Book, BookListResponse } from '../types'

export interface BookListParams {
  skip?: number
  limit?: number
  search?: string
  category_id?: number
  tag?: string
}

export async function fetchBooks(params: BookListParams): Promise<BookListResponse> {
  const { data } = await client.get<BookListResponse>('/books', { params })
  return data
}

export async function fetchBook(id: number): Promise<Book> {
  const { data } = await client.get<Book>(`/books/${id}`)
  return data
}

export interface BookCreateBody {
  title: string
  author: string
  description?: string
  category_id?: number
  total_pages?: number
  tags?: string[]
}

export type BookUpdateBody = Partial<BookCreateBody>

export async function createBook(body: BookCreateBody): Promise<Book> {
  const { data } = await client.post<Book>('/books', body)
  return data
}

export async function updateBook(id: number, body: BookUpdateBody): Promise<Book> {
  const { data } = await client.put<Book>(`/books/${id}`, body)
  return data
}

export async function deleteBook(id: number): Promise<void> {
  await client.delete(`/books/${id}`)
}

export async function uploadCover(id: number, file: File) {
  const form = new FormData()
  form.append('file', file)
  const { data } = await client.post(`/books/${id}/cover`, form)
  return data
}

export async function uploadBookFile(id: number, file: File) {
  const form = new FormData()
  form.append('file', file)
  const { data } = await client.post(`/books/${id}/file`, form)
  return data
}

export async function uploadAudio(id: number, file: File) {
  const form = new FormData()
  form.append('file', file)
  const { data } = await client.post(`/books/${id}/audio`, form)
  return data
}
