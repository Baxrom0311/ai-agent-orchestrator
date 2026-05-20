import { useQuery } from '@tanstack/react-query'
import { fetchBooks } from '../api/books'
import { fetchCategories } from '../api/categories'
import { fetchFavorites } from '../api/library'

export default function Dashboard() {
  const books = useQuery({ queryKey: ['books-stats'], queryFn: () => fetchBooks({ limit: 5 }) })
  const categories = useQuery({ queryKey: ['categories'], queryFn: fetchCategories })
  // The backend doesn't expose an aggregate audio count, so we surface
  // the admin's own favorites count as a real, derivable stat instead.
  const favorites = useQuery({ queryKey: ['favorites'], queryFn: fetchFavorites })

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold">Dashboard</h1>
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <StatCard
          label="Kitoblar"
          value={books.isLoading ? undefined : books.data?.total ?? 0}
        />
        <StatCard
          label="Kategoriyalar"
          value={categories.isLoading ? undefined : categories.data?.length ?? 0}
        />
        <StatCard
          label="Sevimlilar"
          value={favorites.isLoading ? undefined : favorites.data?.length ?? 0}
        />
      </div>
      <div>
        <h2 className="text-lg font-semibold mb-2">Oxirgi kitoblar</h2>
        {books.isLoading && <p className="text-sm text-gray-500">Yuklanmoqda...</p>}
        {books.data?.items.length === 0 && (
          <p className="text-sm text-gray-500">Hozircha kitoblar yo'q.</p>
        )}
        {books.data?.items.map((b) => (
          <div key={b.id} className="border-b py-2 flex justify-between">
            <span>
              {b.title} — <span className="text-gray-500">{b.author}</span>
            </span>
            <span className="text-xs text-gray-400">
              {new Date(b.created_at).toLocaleDateString()}
            </span>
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
