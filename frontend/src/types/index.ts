export interface Category {
  id: number
  name: string
  description: string | null
  created_at: string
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
