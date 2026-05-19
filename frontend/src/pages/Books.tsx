import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { fetchBooks, deleteBook, uploadCover, uploadBookFile, uploadAudio } from '../api/books'

export default function Books() {
  const [page, setPage] = useState(0)
  const [search, setSearch] = useState('')
  const qc = useQueryClient()
  const limit = 20

  const { data, isLoading } = useQuery({
    queryKey: ['books', page, search],
    queryFn: () => fetchBooks({ skip: page * limit, limit, search: search || undefined }),
  })

  const removeMut = useMutation({
    mutationFn: deleteBook,
    onSuccess: () => qc.invalidateQueries({ queryKey: ['books'] }),
  })

  function handleFileUpload(bookId: number, type: 'cover' | 'file' | 'audio') {
    const input = document.createElement('input')
    input.type = 'file'
    input.accept = type === 'cover' ? 'image/*' : type === 'audio' ? 'audio/*' : '.pdf,.epub'
    input.onchange = async () => {
      const file = input.files?.[0]
      if (!file) return
      if (type === 'cover') await uploadCover(bookId, file)
      else if (type === 'audio') await uploadAudio(bookId, file)
      else await uploadBookFile(bookId, file)
      qc.invalidateQueries({ queryKey: ['books'] })
    }
    input.click()
  }

  return (
    <div className="space-y-4">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold">Kitoblar</h1>
        <Link to="/books/new" className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700">+ Qo'shish</Link>
      </div>
      <input placeholder="Qidirish..." value={search} onChange={e => { setSearch(e.target.value); setPage(0) }}
        className="border rounded px-3 py-2 w-full max-w-sm" aria-label="Qidirish" />
      {isLoading ? <p>Yuklanmoqda...</p> : (
        <table className="w-full bg-white rounded shadow text-sm">
          <thead><tr className="border-b text-left">
            <th className="p-2">Nomi</th><th className="p-2">Muallif</th><th className="p-2">Kategoriya</th><th className="p-2">Amallar</th>
          </tr></thead>
          <tbody>
            {data?.items.map(b => (
              <tr key={b.id} className="border-b hover:bg-gray-50">
                <td className="p-2">{b.title}</td>
                <td className="p-2">{b.author}</td>
                <td className="p-2">{b.category?.name ?? '-'}</td>
                <td className="p-2 space-x-2">
                  <Link to={`/books/${b.id}/edit`} className="text-blue-600 hover:underline">Tahrir</Link>
                  <button onClick={() => handleFileUpload(b.id, 'cover')} className="text-green-600 hover:underline">Muqova</button>
                  <button onClick={() => handleFileUpload(b.id, 'file')} className="text-purple-600 hover:underline">Fayl</button>
                  <button onClick={() => handleFileUpload(b.id, 'audio')} className="text-orange-600 hover:underline">Audio</button>
                  <button onClick={() => { if (confirm('O\'chirilsinmi?')) removeMut.mutate(b.id) }}
                    className="text-red-600 hover:underline">O'chirish</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      {data && (
        <div className="flex gap-2 items-center">
          <button disabled={page === 0} onClick={() => setPage(p => p - 1)} className="px-3 py-1 border rounded disabled:opacity-30">←</button>
          <span className="text-sm">Sahifa {page + 1} / {Math.ceil(data.total / limit) || 1}</span>
          <button disabled={(page + 1) * limit >= data.total} onClick={() => setPage(p => p + 1)} className="px-3 py-1 border rounded disabled:opacity-30">→</button>
        </div>
      )}
    </div>
  )
}
