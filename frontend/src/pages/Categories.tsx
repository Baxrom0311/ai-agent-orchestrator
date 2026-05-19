import { useState, FormEvent } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { fetchCategories, createCategory } from '../api/categories'

export default function Categories() {
  const qc = useQueryClient()
  const { data, isLoading } = useQuery({ queryKey: ['categories'], queryFn: fetchCategories })
  const [name, setName] = useState('')
  const [desc, setDesc] = useState('')

  const addMut = useMutation({
    mutationFn: () => createCategory({ name, description: desc || undefined }),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['categories'] }); setName(''); setDesc('') },
  })

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    if (!name.trim()) return
    addMut.mutate()
  }

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">Kategoriyalar</h1>
      <form onSubmit={handleSubmit} className="flex gap-2 flex-wrap">
        <input placeholder="Nomi" value={name} onChange={e => setName(e.target.value)} required
          className="border rounded px-3 py-2" aria-label="Kategoriya nomi" />
        <input placeholder="Tavsif" value={desc} onChange={e => setDesc(e.target.value)}
          className="border rounded px-3 py-2" aria-label="Kategoriya tavsifi" />
        <button type="submit" className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700">Qo'shish</button>
      </form>
      {isLoading ? <p>Yuklanmoqda...</p> : (
        <table className="w-full bg-white rounded shadow text-sm">
          <thead><tr className="border-b text-left"><th className="p-2">ID</th><th className="p-2">Nomi</th><th className="p-2">Tavsif</th></tr></thead>
          <tbody>
            {data?.map(c => (
              <tr key={c.id} className="border-b"><td className="p-2">{c.id}</td><td className="p-2">{c.name}</td><td className="p-2">{c.description ?? '-'}</td></tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}
