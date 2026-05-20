import { useQuery } from '@tanstack/react-query'
import { getMe } from '../api/auth'

export default function Users() {
  const { data: me, isLoading } = useQuery({ queryKey: ['me'], queryFn: getMe })

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">Foydalanuvchilar</h1>
      <div
        role="note"
        className="bg-yellow-50 border border-yellow-200 text-yellow-900 rounded p-3 text-sm"
      >
        Backend hozircha admin uchun foydalanuvchilar ro'yxati endpointini
        taqdim etmaydi. Ushbu sahifa joriy foydalanuvchi ma'lumotlarini
        ko'rsatadigan vaqtinchalik o'rin egallaydi.
      </div>

      {isLoading && <p className="text-sm text-gray-500">Yuklanmoqda...</p>}

      {me && (
        <div className="bg-white rounded shadow p-4 max-w-sm space-y-1">
          <p>
            <strong>Ism:</strong> {me.full_name}
          </p>
          <p>
            <strong>Email:</strong> {me.email}
          </p>
          <p>
            <strong>Admin:</strong> {me.is_admin ? 'Ha' : "Yo'q"}
          </p>
          <p>
            <strong>Ro'yxatdan o'tgan:</strong>{' '}
            {new Date(me.created_at).toLocaleDateString()}
          </p>
        </div>
      )}
    </div>
  )
}
