import client from './client'
import type { LibraryEntry, Paginated, ReadingStatus } from '../types'

export async function fetchLibrary(params?: { status?: ReadingStatus; skip?: number; limit?: number }) {
  const { data } = await client.get<Paginated<LibraryEntry>>('/library', { params })
  return data
}

export async function fetchFavorites(): Promise<LibraryEntry[]> {
  const { data } = await client.get<LibraryEntry[]>('/library/favorites')
  return data
}

export async function fetchActivity(params?: { skip?: number; limit?: number }) {
  const { data } = await client.get<Paginated<LibraryEntry>>('/library/activity', { params })
  return data
}

export async function addToLibrary(bookId: number): Promise<LibraryEntry> {
  const { data } = await client.post<LibraryEntry>(`/library/${bookId}`)
  return data
}

export async function removeFromLibrary(bookId: number): Promise<void> {
  await client.delete(`/library/${bookId}`)
}

export async function updateLibraryStatus(
  bookId: number,
  body: { status?: ReadingStatus; is_favorite?: boolean },
): Promise<LibraryEntry> {
  const { data } = await client.put<LibraryEntry>(`/library/${bookId}/status`, body)
  return data
}

export async function updateReadingProgress(
  bookId: number,
  currentPage: number,
): Promise<LibraryEntry> {
  const { data } = await client.put<LibraryEntry>(`/library/${bookId}/progress`, {
    current_page: currentPage,
  })
  return data
}
