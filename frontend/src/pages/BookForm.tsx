import { useState, useEffect, FormEvent } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import {
  createBook,
  updateBook,
  fetchBook,
  type BookCreateBody,
  type BookUpdateBody,
} from '../api/books'
import { fetchCategories } from '../api/categories'
import TagInput from '../components/TagInput'
import { fieldErrorMessage, toApiError } from '../api/errors'
import type { ApiError } from '../types'

export default function BookForm() {
  const { id } = useParams()
  const isEdit = !!id
  const navigate = useNavigate()

  const [title, setTitle] = useState('')
  const [author, setAuthor] = useState('')
  const [description, setDescription] = useState('')
  const [categoryId, setCategoryId] = useState<number | ''>('')
  const [totalPages, setTotalPages] = useState<string>('')
  const [tags, setTags] = useState<string[]>([])
  const [submitting, setSubmitting] = useState(false)
  const [apiError, setApiError] = useState<ApiError | null>(null)

  const categories = useQuery({ queryKey: ['categories'], queryFn: fetchCategories })
  const book = useQuery({
    queryKey: ['book', id],
    queryFn: () => fetchBook(Number(id)),
    enabled: isEdit,
  })

  useEffect(() => {
    if (book.data) {
      setTitle(book.data.title)
      setAuthor(book.data.author)
      setDescription(book.data.description ?? '')
      setCategoryId(book.data.category_id ?? '')
      setTotalPages(book.data.total_pages != null ? String(book.data.total_pages) : '')
      setTags(book.data.tags ?? [])
    }
  }, [book.data])

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    setApiError(null)

    // total_pages: empty -> undefined, else parsed int (must be >= 0).
    let parsedPages: number | undefined
    if (totalPages.trim() !== '') {
      const n = Number(totalPages)
      if (!Number.isFinite(n) || n < 0 || !Number.isInteger(n)) {
        setApiError({
          status: 0,
          message: 'Sahifalar soni musbat butun son bo\'lishi kerak',
          fieldErrors: [{ field: 'total_pages', message: 'Musbat butun son kiriting' }],
        })
        return
      }
      parsedPages = n
    }

    const body: BookCreateBody | BookUpdateBody = {
      title,
      author,
      description: description.trim() ? description : undefined,
      category_id: categoryId === '' ? undefined : Number(categoryId),
      total_pages: parsedPages,
      tags,
    }

    setSubmitting(true)
    try {
      if (isEdit) await updateBook(Number(id), body)
      else await createBook(body as BookCreateBody)
      navigate('/books')
    } catch (err) {
      setApiError(toApiError(err))
    } finally {
      setSubmitting(false)
    }
  }

  const titleErr = fieldErrorMessage(apiError, 'title')
  const authorErr = fieldErrorMessage(apiError, 'author')
  const descriptionErr = fieldErrorMessage(apiError, 'description')
  const totalPagesErr = fieldErrorMessage(apiError, 'total_pages')
  const tagsErr = fieldErrorMessage(apiError, 'tags')
  const categoryErr = fieldErrorMessage(apiError, 'category_id')

  return (
    <div className="max-w-lg">
      <h1 className="text-2xl font-bold mb-4">
        {isEdit ? 'Kitobni tahrirlash' : 'Yangi kitob'}
      </h1>
      {apiError && (
        <p role="alert" className="text-red-600 mb-2">
          {apiError.message}
        </p>
      )}
      <form onSubmit={handleSubmit} className="space-y-3" noValidate>
        <Field label="Nomi" error={titleErr}>
          <input
            placeholder="Nomi"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            required
            className="w-full border rounded px-3 py-2"
            aria-label="Kitob nomi"
            aria-invalid={!!titleErr}
          />
        </Field>
        <Field label="Muallif" error={authorErr}>
          <input
            placeholder="Muallif"
            value={author}
            onChange={(e) => setAuthor(e.target.value)}
            required
            className="w-full border rounded px-3 py-2"
            aria-label="Muallif"
            aria-invalid={!!authorErr}
          />
        </Field>
        <Field label="Tavsif" error={descriptionErr}>
          <textarea
            placeholder="Tavsif"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            className="w-full border rounded px-3 py-2"
            rows={3}
            aria-label="Tavsif"
            aria-invalid={!!descriptionErr}
          />
        </Field>
        <Field label="Kategoriya" error={categoryErr}>
          <select
            value={categoryId}
            onChange={(e) => setCategoryId(e.target.value ? Number(e.target.value) : '')}
            className="w-full border rounded px-3 py-2"
            aria-label="Kategoriya"
            aria-invalid={!!categoryErr}
          >
            <option value="">Kategoriya tanlang</option>
            {categories.data?.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name}
              </option>
            ))}
          </select>
        </Field>
        <Field label="Sahifalar soni" error={totalPagesErr}>
          <input
            type="number"
            min={0}
            step={1}
            inputMode="numeric"
            placeholder="Masalan, 320"
            value={totalPages}
            onChange={(e) => setTotalPages(e.target.value)}
            className="w-full border rounded px-3 py-2"
            aria-label="Sahifalar soni"
            aria-invalid={!!totalPagesErr}
          />
        </Field>
        <Field label="Teglar" error={tagsErr}>
          <TagInput value={tags} onChange={setTags} ariaLabel="Teglar" />
        </Field>
        <div className="flex gap-2">
          <button
            type="submit"
            disabled={submitting}
            className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700 disabled:opacity-50"
          >
            {submitting ? '...' : isEdit ? 'Saqlash' : "Qo'shish"}
          </button>
          <button
            type="button"
            onClick={() => navigate('/books')}
            className="border px-4 py-2 rounded"
          >
            Bekor
          </button>
        </div>
      </form>
    </div>
  )
}

function Field({
  label,
  error,
  children,
}: {
  label: string
  error?: string
  children: React.ReactNode
}) {
  return (
    <div className="space-y-1">
      <label className="block text-sm font-medium text-gray-700">{label}</label>
      {children}
      {error && (
        <p role="alert" className="text-xs text-red-600">
          {error}
        </p>
      )}
    </div>
  )
}
