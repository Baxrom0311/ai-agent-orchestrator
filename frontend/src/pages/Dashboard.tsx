import { useQuery } from '@tanstack/react-query'
import { fetchBooks } from '../api/books'
import { fetchCategories } from '../api/categories'

export default function Dashboard() {
  const books = useQuery({ queryKey: ['books-stats'], queryFn: () => fetchBooks({ limit: 5 }) })
  const categories = useQuery({ queryKey: ['categories'], queryFn: fetchCategories })

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold">Dashboard</h1>
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <StatCard label="Kitoblar" value={books.data?.total} />
        <StatCard label="Kategoriyalar" value={categories.data?.length} />
        <StatCard label="Audio fayllar" value="-" />
      </div>
      <div>
        <h2 className="text-lg font-semibold mb-2">Oxirgi kitoblar</h2>
        {books.data?.items.map(b => (
          <div key={b.id} className="border-b py-2 flex justify-between">
            <span>{b.title} — <span className="text-gray-500">{b.author}</span></span>
            <span className="text-xs text-gray-400">{new Date(b.created_at).toLocaleDateString()}</span>
          </div>
        ))}
      </div>
    </div>
  )
}

function StatCard({ label, value }: { label: string; value?: number | string | null }) {
  return (
    <div className="bg-white rounded shadow p-4">
      <p className="text-sm text-gray-500">{label}</p>
      <p className="text-2xl font-bold">{value ?? '...'}</p>
    </div>
  )
}
