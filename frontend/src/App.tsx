import { Routes, Route, Navigate, useLocation } from 'react-router-dom'
import { useAuth } from './hooks/useAuth'
import { hasTokens } from './utils/token'
import Layout from './components/Layout'
import Login from './pages/Login'
import Dashboard from './pages/Dashboard'
import Books from './pages/Books'
import BookForm from './pages/BookForm'
import Categories from './pages/Categories'
import Users from './pages/Users'

function FullPageSpinner() {
  return (
    <div className="min-h-screen flex items-center justify-center text-gray-500">
      Yuklanmoqda…
    </div>
  )
}

function PrivateRoute({ children }: { children: React.ReactNode }) {
  const location = useLocation()
  // Cheap synchronous check — avoids an extra render pass when no creds at all.
  if (!hasTokens()) {
    return <Navigate to="/login" replace state={{ from: location }} />
  }
  const { isAuthenticated, isAdmin, isLoading } = useAuth()
  if (isLoading) return <FullPageSpinner />
  if (!isAuthenticated) {
    return <Navigate to="/login" replace state={{ from: location }} />
  }
  if (!isAdmin) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-100">
        <div className="bg-white p-8 rounded shadow text-center max-w-sm">
          <h1 className="text-xl font-bold mb-2">Faqat administratorlar uchun</h1>
          <p className="text-gray-600 text-sm">
            Bu admin paneliga faqat admin foydalanuvchilar kira oladi.
          </p>
        </div>
      </div>
    )
  }
  return <>{children}</>
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/" element={<PrivateRoute><Layout /></PrivateRoute>}>
        <Route index element={<Dashboard />} />
        <Route path="books" element={<Books />} />
        <Route path="books/new" element={<BookForm />} />
        <Route path="books/:id/edit" element={<BookForm />} />
        <Route path="categories" element={<Categories />} />
        <Route path="users" element={<Users />} />
      </Route>
    </Routes>
  )
}
