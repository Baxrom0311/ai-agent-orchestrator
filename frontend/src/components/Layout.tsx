import { useState } from 'react'
import { NavLink, Outlet } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'

const links = [
  { to: '/', label: 'Dashboard' },
  { to: '/books', label: 'Kitoblar' },
  { to: '/categories', label: 'Kategoriyalar' },
  { to: '/users', label: 'Foydalanuvchilar' },
]

export default function Layout() {
  const { logout, me } = useAuth()
  const [open, setOpen] = useState(false)

  return (
    <div className="flex h-screen">
      {/* Mobile overlay */}
      {open && <div className="fixed inset-0 bg-black/40 z-20 md:hidden" onClick={() => setOpen(false)} />}

      <aside className={`fixed z-30 inset-y-0 left-0 w-56 bg-gray-900 text-white flex flex-col transform transition-transform md:relative md:translate-x-0 ${open ? 'translate-x-0' : '-translate-x-full'}`}>
        <h1 className="text-lg font-bold p-4 border-b border-gray-700">Kitobxon Admin</h1>
        <nav className="flex-1 p-2 space-y-1">
          {links.map(l => (
            <NavLink key={l.to} to={l.to} end onClick={() => setOpen(false)} className={({ isActive }) =>
              `block px-3 py-2 rounded focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-400 ${isActive ? 'bg-gray-700' : 'hover:bg-gray-800'}`
            }>{l.label}</NavLink>
          ))}
        </nav>
        {me && (
          <div className="px-4 py-2 text-xs text-gray-400 border-t border-gray-700 truncate" title={me.email}>
            {me.full_name || me.email}
          </div>
        )}
        <button
          onClick={logout}
          className="p-4 text-sm text-gray-400 hover:text-white border-t border-gray-700 focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-400"
        >
          Chiqish
        </button>
      </aside>

      <div className="flex-1 flex flex-col overflow-hidden">
        <header className="md:hidden flex items-center p-3 border-b bg-white">
          <button onClick={() => setOpen(true)} className="p-2 focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-500" aria-label="Menyu">
            <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6h16M4 12h16M4 18h16" />
            </svg>
          </button>
          <span className="ml-2 font-bold">Kitobxon Admin</span>
        </header>
        <main className="flex-1 overflow-auto p-6">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
