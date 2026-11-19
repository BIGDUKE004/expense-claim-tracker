import { useEffect, useState } from 'react'
import type { Session } from './api/api'
import { getClaims } from './api/api'
import { MyClaims } from './MyClaims'
import { SubmitClaim } from './SubmitClaim'
import { ManagerDashboard } from './ManagerDashboard'

interface Props {
  session: Session
  onLogout: () => void
}

export function Dashboard({ session, onLogout }: Props) {
  const [page, setPage] = useState<'claims' | 'submit' | 'manager'>('claims')
  const [error, setError] = useState('')

  useEffect(() => {
    getClaims(session, undefined, session.employeeId).catch(err => {
      setError(err instanceof Error ? err.message : 'Could not load your claims.')
    })
  }, [session])

  return (
    <div className="app-shell">
      <header className="topbar">
        <div>
          <div className="brand">Expense Claims</div>
          <div className="session-label">
            {session.employeeName || `Employee #${session.employeeId}`} · {session.role}
          </div>
        </div>

        <nav className="nav">
          <button className={page === 'claims' ? 'nav-active' : ''} onClick={() => setPage('claims')}>
            My Claims
          </button>
          <button className={page === 'submit' ? 'nav-active' : ''} onClick={() => setPage('submit')}>
            Submit Claim
          </button>
          {session.role === 'MANAGER' && (
            <button className={page === 'manager' ? 'nav-active' : ''} onClick={() => setPage('manager')}>
              Manager
            </button>
          )}
          <button onClick={onLogout}>Sign out</button>
        </nav>
      </header>

      <main className="content">
        {error && <div className="error">{error}</div>}
        {page === 'claims' && <MyClaims session={session} />}
        {page === 'submit' && <SubmitClaim session={session} onSubmitted={() => setPage('claims')} />}
        {page === 'manager' && session.role === 'MANAGER' && <ManagerDashboard session={session} />}
      </main>
    </div>
  )
}
