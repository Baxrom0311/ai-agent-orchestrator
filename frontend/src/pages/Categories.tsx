import { useState, FormEvent } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { fetchCategories, createCategory } from '../api/categories'
import { fieldErrorMessage, toApiError } from '../api/errors'
import type { ApiError } from '../types'

export default function Categories() {
  const qc = useQueryClient()
  const { data, isLoading, isError, refetch } = useQuery({
    queryKey: ['categories'],
    queryFn: fetchCategories,
  })
  const [name, setName] = useState('')
  const [desc, setDesc] = useState('')
  const [apiError, setApiError] = useState<ApiError | null>(null)

  const addMut = useMutation({
    mutationFn: () => createCategory({ name, description: desc || undefined }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['categories'] })
      setName('')
      setDesc('')
      setApiError(null)
    },
    onError: (err) => setApiError(toApiError(err)),
  })

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    if (!name.trim()) return
    setApiError(null)
    addMut.mutate()
  }

  const nameErr = fieldErrorMessage(apiError, 'name')
  const descErr = fieldErrorMessage(apiError, 'description')

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">Kategoriyalar</h1>
      <p className="text-xs text-gray-500">
        Backend hozircha faqat kategoriya yaratish va ro'yxatini ko'rsatishni qo'llab-quvvatlaydi.
        Tahrirlash va o'chirish kelajakda qo'shiladi.
      </p>

      {apiError && !apiError.fieldErrors.length && (
        <p role="alert" className="text-red-600 text-sm">
          {apiError.message}
        </p>
      )}

      <form onSubmit={handleSubmit} className="flex gap-2 flex-wrap items-start">
        <div>
          <input
            placeholder="Nomi"
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
            className="border rounded px-3 py-2"
            aria-label="Kategoriya nomi"
            aria-invalid={!!nameErr}
          />
          {nameErr && (
            <p role="alert" className="text-xs text-red-600 mt-1">
              {nameErr}
            </p>
          )}
        </div>
        <div>
          <input
            placeholder="Tavsif"
            value={desc}
            onChange={(e) => setDesc(e.target.value)}
            className="border rounded px-3 py-2"
            aria-label="Kategoriya tavsifi"
            aria-invalid={!!descErr}
          />
          {descErr && (
            <p role="alert" className="text-xs text-red-600 mt-1">
              {descErr}
            </p>
          )}
        </div>
        <button
          type="submit"
          disabled={addMut.isPending}
          className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700 disabled:opacity-50"
        >
          {addMut.isPending ? '...' : "Qo'shish"}
        </button>
      </form>

      {isError && (
        <div className="bg-red-50 border border-red-200 text-red-700 rounded p-3 text-sm">
          Kategoriyalarni yuklashda xatolik yuz berdi.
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
                <th className="p-2">ID</th>
                <th className="p-2">Nomi</th>
                <th className="p-2">Tavsif</th>
              </tr>
            </thead>
            <tbody>
              {data?.length === 0 && (
                <tr>
                  <td colSpan={3} className="p-4 text-center text-gray-500">
                    Hozircha kategoriya yo'q
                  </td>
                </tr>
              )}
              {data?.map((c) => (
                <tr key={c.id} className="border-b">
                  <td className="p-2">{c.id}</td>
                  <td className="p-2">{c.name}</td>
                  <td className="p-2">{c.description ?? '-'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
