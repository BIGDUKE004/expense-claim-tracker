import { FormEvent, useEffect, useMemo, useState } from 'react'
import { listPublicEmployees, validateSession, type Session } from './api/api'
import type { PublicEmployee } from './api/types'

interface Props { onLogin: (session: Session) => void }

export function Login({ onLogin }: Props) {
  const [employees, setEmployees] = useState<PublicEmployee[]>([])
  const [selectedEmployee, setSelectedEmployee] = useState<PublicEmployee | null>(null)
  const [search, setSearch] = useState('')
  const [accessKey, setAccessKey] = useState('')
  const [error, setError] = useState('')
  const [loadingEmployees, setLoadingEmployees] = useState(true)
  const [loadingLogin, setLoadingLogin] = useState(false)

  useEffect(() => {
    listPublicEmployees()
      .then(setEmployees)
      .catch(err => setError(err instanceof Error ? err.message : 'Could not load employees.'))
      .finally(() => setLoadingEmployees(false))
  }, [])

  const filteredEmployees = useMemo(() => {
    const term = search.trim().toLowerCase()
    return employees.filter(employee => employee.name.toLowerCase().includes(term))
  }, [employees, search])

  async function submit(event: FormEvent) {
    event.preventDefault()
    if (!selectedEmployee || !accessKey.trim()) { setError('Enter your access key.'); return }
    setError('')
    setLoadingLogin(true)
    try {
      const session = await validateSession(selectedEmployee.id, accessKey.trim(), selectedEmployee.name)
      onLogin(session)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to sign in. Check your access key.')
    } finally { setLoadingLogin(false) }
  }

  return (
    <main className="auth-page">
      <section className="auth-card">
        <div className="brand">Expense Claims</div>
        {!selectedEmployee ? <>
          <h1>Who are you?</h1>
          <p className="muted">Select your name to continue.</p>
          <label>Search employees
            <input value={search} onChange={e => setSearch(e.target.value)} placeholder="Search by name" />
          </label>
          {loadingEmployees ? <p className="muted">Loading employees...</p> : <div className="employee-picker">
            {filteredEmployees.map(employee => <button type="button" className="employee-option" key={employee.id} onClick={() => { setSelectedEmployee(employee); setError('') }}>
              <span>{employee.name}</span><span className="muted">›</span>
            </button>)}
            {!filteredEmployees.length && <p className="empty">No employees found.</p>}
          </div>}
          <p className="hint">Choose your name, then enter the access key issued to you.</p>
        </> : <>
          <h1>Welcome, {selectedEmployee.name}</h1>
          <p className="muted">Enter your employee access key to continue.</p>
          <form onSubmit={submit}>
            <label>Access key
              <input type="password" autoFocus value={accessKey} onChange={e => setAccessKey(e.target.value)} placeholder="Enter access key" />
            </label>
            {error && <div className="error">{error}</div>}
            <button className="primary full" disabled={loadingLogin}>{loadingLogin ? 'Checking...' : 'Continue'}</button>
            <button type="button" className="full" onClick={() => { setSelectedEmployee(null); setAccessKey(''); setError('') }}>Choose a different name</button>
          </form>
        </>}
        {error && !selectedEmployee && <div className="error">{error}</div>}
      </section>
    </main>
  )
}
