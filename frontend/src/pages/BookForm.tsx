import { useState, useEffect, FormEvent } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { createBook, updateBook, fetchBook } from '../api/books'
import { fetchCategories } from '../api/categories'

export default function BookForm() {
  const { id } = useParams()
  const isEdit = !!id
  const navigate = useNavigate()

  const [title, setTitle] = useState('')
  const [author, setAuthor] = useState('')
  const [description, setDescription] = useState('')
  const [categoryId, setCategoryId] = useState<number | ''>('')
  const [error, setError] = useState('')

  const categories = useQuery({ queryKey: ['categories'], queryFn: fetchCategories })
  const book = useQuery({ queryKey: ['book', id], queryFn: () => fetchBook(Number(id)), enabled: isEdit })

  useEffect(() => {
    if (book.data) {
      setTitle(book.data.title)
      setAuthor(book.data.author)
      setDescription(book.data.description ?? '')
      setCategoryId(book.data.category_id ?? '')
    }
  }, [book.data])

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    setError('')
    const body = { title, author, description: description || undefined, category_id: categoryId || undefined }
    try {
      if (isEdit) await updateBook(Number(id), body)
      else await createBook(body)
      navigate('/books')
    } catch {
      setError('Xatolik yuz berdi')
    }
  }

  return (
    <div className="max-w-lg">
      <h1 className="text-2xl font-bold mb-4">{isEdit ? 'Kitobni tahrirlash' : 'Yangi kitob'}</h1>
      {error && <p className="text-red-600 mb-2">{error}</p>}
      <form onSubmit={handleSubmit} className="space-y-3">
        <input placeholder="Nomi" value={title} onChange={e => setTitle(e.target.value)} required
          className="w-full border rounded px-3 py-2" aria-label="Kitob nomi" />
        <input placeholder="Muallif" value={author} onChange={e => setAuthor(e.target.value)} required
          className="w-full border rounded px-3 py-2" aria-label="Muallif" />
        <textarea placeholder="Tavsif" value={description} onChange={e => setDescription(e.target.value)}
          className="w-full border rounded px-3 py-2" rows={3} aria-label="Tavsif" />
        <select value={categoryId} onChange={e => setCategoryId(e.target.value ? Number(e.target.value) : '')}
          className="w-full border rounded px-3 py-2" aria-label="Kategoriya">
          <option value="">Kategoriya tanlang</option>
          {categories.data?.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
        </select>
        <div className="flex gap-2">
          <button type="submit" className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700">
            {isEdit ? 'Saqlash' : 'Qo\'shish'}
          </button>
          <button type="button" onClick={() => navigate('/books')} className="border px-4 py-2 rounded">Bekor</button>
        </div>
      </form>
    </div>
  )
}
