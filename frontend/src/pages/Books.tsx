import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import {
  fetchBooks,
  deleteBook,
  uploadCover,
  uploadBookFile,
  uploadAudio,
} from '../api/books'
import { fetchCategories } from '../api/categories'
import { ConfirmDialog } from '../components/Modal'
import { toApiError } from '../api/errors'
import { useDebouncedValue } from '../hooks/useDebouncedValue'
import type { ApiError, Book } from '../types'

const LIMIT = 20

export default function Books() {
  const [page, setPage] = useState(0)
  const [search, setSearch] = useState('')
  // Only trigger a query 250 ms after the user stops typing so each keystroke
  // doesn't open a new request.
  const debouncedSearch = useDebouncedValue(search, 250)
  const [categoryId, setCategoryId] = useState<number | ''>('')
  const [pendingDelete, setPendingDelete] = useState<Book | null>(null)
  const [actionError, setActionError] = useState<ApiError | null>(null)
  const qc = useQueryClient()

  const categories = useQuery({ queryKey: ['categories'], queryFn: fetchCategories })

  const { data, isLoading, isError, refetch } = useQuery({
    queryKey: ['books', page, debouncedSearch, categoryId],
    queryFn: () =>
      fetchBooks({
        skip: page * LIMIT,
        limit: LIMIT,
        search: debouncedSearch || undefined,
        category_id: categoryId === '' ? undefined : Number(categoryId),
      }),
  })

  const removeMut = useMutation({
    mutationFn: deleteBook,
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['books'] })
      setPendingDelete(null)
    },
    onError: (err) => setActionError(toApiError(err)),
  })

  function handleFileUpload(bookId: number, type: 'cover' | 'file' | 'audio') {
    const input = document.createElement('input')
    input.type = 'file'
    input.accept =
      type === 'cover' ? 'image/*' : type === 'audio' ? 'audio/*' : '.pdf,.epub'
    input.onchange = async () => {
      const file = input.files?.[0]
      if (!file) return
      setActionError(null)
      try {
        if (type === 'cover') await uploadCover(bookId, file)
        else if (type === 'audio') await uploadAudio(bookId, file)
        else await uploadBookFile(bookId, file)
        qc.invalidateQueries({ queryKey: ['books'] })
      } catch (err) {
        setActionError(toApiError(err))
      }
    }
    input.click()
  }

  return (
    <div className="space-y-4">
      <div className="flex justify-between items-center flex-wrap gap-2">
        <h1 className="text-2xl font-bold">Kitoblar</h1>
        <Link
          to="/books/new"
          className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700"
        >
          + Qo'shish
        </Link>
      </div>

      <div className="flex flex-wrap gap-2 items-center">
        <input
          placeholder="Qidirish..."
          value={search}
          onChange={(e) => {
            setSearch(e.target.value)
            setPage(0)
          }}
          className="border rounded px-3 py-2 w-full max-w-sm"
          aria-label="Qidirish"
        />
        <select
          value={categoryId}
          onChange={(e) => {
            setCategoryId(e.target.value ? Number(e.target.value) : '')
            setPage(0)
          }}
          className="border rounded px-3 py-2"
          aria-label="Kategoriya bo'yicha filtr"
        >
          <option value="">Barcha kategoriyalar</option>
          {categories.data?.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </select>
      </div>

      {actionError && (
        <p role="alert" className="text-red-600 text-sm">
          {actionError.message}
        </p>
      )}

      {isError && (
        <div className="bg-red-50 border border-red-200 text-red-700 rounded p-3 text-sm">
          Kitoblarni yuklashda xatolik yuz berdi.
          <button onClick={() => refetch()} className="ml-2 underline">
            Qayta urinish
          </button>
        </div>
      )}

      {isLoading ? (
        <p>Yuklanmoqda...</p>
      ) : (
        <div className="overflow-x-auto">
          <table className="w-full bg-white rounded shadow text-sm">
            <thead>
              <tr className="border-b text-left">
                <th className="p-2">Muqova</th>
                <th className="p-2">Nomi</th>
                <th className="p-2">Muallif</th>
                <th className="p-2">Kategoriya</th>
                <th className="p-2">Amallar</th>
              </tr>
            </thead>
            <tbody>
              {data?.items.length === 0 && (
                <tr>
                  <td colSpan={5} className="p-4 text-center text-gray-500">
                    Hech qanday kitob topilmadi
                  </td>
                </tr>
              )}
              {data?.items.map((b) => (
                <tr key={b.id} className="border-b hover:bg-gray-50">
                  <td className="p-2 w-16">
                    {b.cover_url ? (
                      <img
                        src={b.cover_url}
                        alt={`${b.title} muqovasi`}
                        className="w-12 h-16 object-cover rounded border"
                        loading="lazy"
                      />
                    ) : (
                      <div
                        aria-label="Muqova yo'q"
                        className="w-12 h-16 rounded border bg-gray-100 flex items-center justify-center text-[10px] text-gray-400"
                      >
                        yo'q
                      </div>
                    )}
                  </td>
                  <td className="p-2">{b.title}</td>
                  <td className="p-2">{b.author}</td>
                  <td className="p-2">{b.category?.name ?? '-'}</td>
                  <td className="p-2 space-x-2 whitespace-nowrap">
                    <Link
                      to={`/books/${b.id}/edit`}
                      className="text-blue-600 hover:underline"
                    >
                      Tahrir
                    </Link>
                    <button
                      onClick={() => handleFileUpload(b.id, 'cover')}
                      className="text-green-600 hover:underline"
                    >
                      Muqova
                    </button>
                    <button
                      onClick={() => handleFileUpload(b.id, 'file')}
                      className="text-purple-600 hover:underline"
                    >
                      Fayl
                    </button>
                    <button
                      onClick={() => handleFileUpload(b.id, 'audio')}
                      className="text-orange-600 hover:underline"
                    >
                      Audio
                    </button>
                    <button
                      onClick={() => {
                        setActionError(null)
                        setPendingDelete(b)
                      }}
                      className="text-red-600 hover:underline"
                    >
                      O'chirish
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {data && data.total > LIMIT && (
        <div className="flex gap-2 items-center">
          <button
            disabled={page === 0}
            onClick={() => setPage((p) => p - 1)}
            className="px-3 py-1 border rounded disabled:opacity-30"
            aria-label="Oldingi sahifa"
          >
            ←
          </button>
          <span className="text-sm">
            Sahifa {page + 1} / {Math.ceil(data.total / LIMIT) || 1}
          </span>
          <button
            disabled={(page + 1) * LIMIT >= data.total}
            onClick={() => setPage((p) => p + 1)}
            className="px-3 py-1 border rounded disabled:opacity-30"
            aria-label="Keyingi sahifa"
          >
            →
          </button>
        </div>
      )}

      <ConfirmDialog
        open={!!pendingDelete}
        title="Kitobni o'chirish"
        destructive
        loading={removeMut.isPending}
        confirmLabel="O'chirish"
        message={
          pendingDelete ? (
            <>
              <p>
                Haqiqatan ham <strong>{pendingDelete.title}</strong> kitobini o'chirmoqchimisiz?
              </p>
              <p className="text-xs text-gray-500 mt-1">
                Bu amalni qaytarib bo'lmaydi.
              </p>
            </>
          ) : null
        }
        onCancel={() => setPendingDelete(null)}
        onConfirm={() => {
          if (pendingDelete) removeMut.mutate(pendingDelete.id)
        }}
      />
    </div>
  )
}
