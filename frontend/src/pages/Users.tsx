import { useQuery } from '@tanstack/react-query'
import { getMe } from '../api/auth'

export default function Users() {
  const { data: me } = useQuery({ queryKey: ['me'], queryFn: getMe })

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">Foydalanuvchilar</h1>
      <p className="text-gray-500 text-sm">Hozircha faqat joriy foydalanuvchi ma'lumotlari ko'rsatiladi.</p>
      {me && (
        <div className="bg-white rounded shadow p-4 max-w-sm">
          <p><strong>Ism:</strong> {me.full_name}</p>
          <p><strong>Email:</strong> {me.email}</p>
          <p><strong>Admin:</strong> {me.is_admin ? 'Ha' : 'Yo\'q'}</p>
          <p><strong>Ro'yxatdan o'tgan:</strong> {new Date(me.created_at).toLocaleDateString()}</p>
        </div>
      )}
    </div>
  )
}
