import { useEffect, useState } from 'react'
import { getClaims, type Session } from './api/api'
import type { Claim } from './api/types'

export function MyClaims({ session }: { session: Session }) {
  const [claims, setClaims] = useState<Claim[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  async function load() {
    setLoading(true)
    setError('')
    try {
      setClaims(await getClaims(session, undefined, session.employeeId))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not load claims.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [session])

  return (
    <section>
      <div className="page-heading">
        <div>
          <h1>My Claims</h1>
          <p className="muted">Claims submitted by employee #{session.employeeId}.</p>
        </div>
        <button onClick={load}>Refresh</button>
      </div>

      {loading ? <p>Loading...</p> : error ? <div className="error">{error}</div> : (
        <div className="table-card">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Amount</th>
                <th>Category</th>
                <th>Date</th>
                <th>Status</th>
                <th>Decision reason</th>
              </tr>
            </thead>
            <tbody>
              {claims.map(claim => (
                <tr key={claim.id}>
                  <td>#{claim.id}</td>
                  <td>₦{Number(claim.amount).toLocaleString()}</td>
                  <td>{claim.category}</td>
                  <td>{claim.expenseDate}</td>
                  <td><span className={`status ${claim.status.toLowerCase()}`}>{claim.status}</span></td>
                  <td>{claim.decisionReason || '—'}</td>
                </tr>
              ))}
              {!claims.length && (
                <tr><td colSpan={6} className="empty">No claims found.</td></tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
