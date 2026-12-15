import { createContext, useContext, useState } from 'react'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { credentials, type User } from './api'
import Layout from './Layout'
import LoginPage from './pages/LoginPage'
import ProjectsPage from './pages/ProjectsPage'
import ProjectPage from './pages/ProjectPage'
import UsersPage from './pages/UsersPage'

interface AuthState { user: User | null; setUser: (u: User | null) => void; logout: () => void }
const AuthContext = createContext<AuthState>(null!)
export const useAuth = () => useContext(AuthContext)

export default function App() {
  const [user, setUser] = useState<User | null>(null)
  const logout = () => { credentials.clear(); setUser(null) }

  return (
    <AuthContext.Provider value={{ user, setUser, logout }}>
      <BrowserRouter>
        {user === null ? (
          <Routes>
            <Route path="*" element={<LoginPage />} />
          </Routes>
        ) : (
          <Layout>
            <Routes>
              <Route path="/" element={<ProjectsPage />} />
              <Route path="/projects/:id" element={<ProjectPage />} />
              {user.role === 'ADMIN' && <Route path="/users" element={<UsersPage />} />}
              <Route path="*" element={<Navigate to="/" />} />
            </Routes>
          </Layout>
        )}
      </BrowserRouter>
    </AuthContext.Provider>
  )
}
