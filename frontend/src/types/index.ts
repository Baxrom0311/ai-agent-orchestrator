// Core API types — mirror backend Pydantic schemas.

export interface Category {
  id: number
  name: string
  description: string | null
  created_at: string
}

export interface Tag {
  id: number
  name: string
}

export interface Book {
  id: number
  title: string
  author: string
  description: string | null
  cover_path: string | null
  cover_url: string | null
  file_path: string | null
  file_type: string | null
  total_pages: number | null
  category_id: number | null
  category: Category | null
  tags: string[]
  created_at: string
  updated_at: string
}

export interface BookListResponse {
  items: Book[]
  total: number
  skip: number
  limit: number
}

export interface User {
  id: number
  email: string
  full_name: string
  is_admin: boolean
  created_at: string
  updated_at: string
}

export interface Token {
  access_token: string
  refresh_token: string
  token_type: string
}

// Audio metadata returned by GET /api/books/{id}/audio
export interface AudioMetadata {
  id: number
  book_id: number
  file_path: string
  duration_seconds: number
  format: string
  bitrate: number | null
  file_size: number
  created_at: string
}

export type ReadingStatus = 'want_to_read' | 'unread' | 'reading' | 'completed'

export interface LibraryEntry {
  id: number
  user_id: number
  book_id: number
  status: ReadingStatus
  is_favorite: boolean
  current_page: number
  last_read_at: string | null
  created_at: string
  book: Book | null
}

// Generic paginated wrapper used by list endpoints (books, library, etc.)
export interface Paginated<T> {
  items: T[]
  total: number
  skip: number
  limit: number
}

// Normalized API error surface used across the app.
export interface FieldError {
  field: string
  message: string
}

export interface ApiError {
  status: number
  message: string
  fieldErrors: FieldError[]
}
