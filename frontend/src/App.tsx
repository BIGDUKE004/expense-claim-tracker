import { useEffect, useState } from 'react'
import { Login } from './Login'
import { Dashboard } from './Dashboard'
import type { Session } from './api/api'

const SESSION_KEY = 'expense_claims_session'

export default function App() {
  const [session, setSession] = useState<Session | null>(() => {
    const saved = localStorage.getItem(SESSION_KEY)
    return saved ? JSON.parse(saved) : null
  })

  function handleLogin(next: Session) {
    localStorage.setItem(SESSION_KEY, JSON.stringify(next))
    setSession(next)
  }

  function logout() {
    localStorage.removeItem(SESSION_KEY)
    setSession(null)
  }

  useEffect(() => {
    if (session) localStorage.setItem(SESSION_KEY, JSON.stringify(session))
  }, [session])

  return session
    ? <Dashboard session={session} onLogout={logout} />
    : <Login onLogin={handleLogin} />
}
