import { FormEvent, useEffect, useState } from 'react'
import {
  approveClaim,
  createEmployee,
  deleteEmployee,
  getClaims,
  listEmployees,
  rejectClaim,
  updateEmployee,
  type Session,
} from './api/api'
import type { Claim, Employee, Role } from './api/types'

export function ManagerDashboard({ session }: { session: Session }) {
  const [claims, setClaims] = useState<Claim[]>([])
  const [employees, setEmployees] = useState<Employee[]>([])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)
  const [reasonFor, setReasonFor] = useState<number | null>(null)
  const [reason, setReason] = useState('')
  const [editing, setEditing] = useState<Employee | null>(null)
  const [form, setForm] = useState({ name: '', email: '', role: 'STAFF' as Role })
  const [saving, setSaving] = useState(false)

  async function load() {
    setLoading(true)
    setError('')
    try {
      const [claimData, employeeData] = await Promise.all([
        getClaims(session),
        listEmployees(session),
      ])
      setClaims(claimData)
      setEmployees(employeeData)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not load manager data.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [session])

  async function approve(claim: Claim) {
    if (claim.employeeId === session.employeeId) return
    try {
      await approveClaim(session, claim.id)
      await load()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not approve claim.')
    }
  }

  async function reject(claim: Claim) {
    if (claim.employeeId === session.employeeId) return
    if (!reason.trim()) {
      setError('A rejection reason is required.')
      return
    }
    try {
      await rejectClaim(session, claim.id, reason.trim())
      setReason('')
      setReasonFor(null)
      await load()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not reject claim.')
    }
  }

  function startCreate() {
    setEditing(null)
    setForm({ name: '', email: '', role: 'STAFF' })
  }

  function startEdit(employee: Employee) {
    setEditing(employee)
    setForm({ name: employee.name, email: employee.email, role: employee.role })
  }

  async function saveEmployee(event: FormEvent) {
    event.preventDefault()
    setSaving(true)
    setError('')
    try {
      if (editing) {
        await updateEmployee(session, editing.id, form)
      } else {
        await createEmployee(session, form)
      }
      setEditing(null)
      setForm({ name: '', email: '', role: 'STAFF' })
      await load()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not save employee.')
    } finally {
      setSaving(false)
    }
  }

  async function removeEmployee(id: number) {
    if (!window.confirm('Delete this employee?')) return
    try {
      await deleteEmployee(session, id)
      await load()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not delete employee.')
    }
  }

  if (loading) return <p>Loading manager dashboard...</p>

  return (
    <section>
      <div className="page-heading">
        <div>
          <h1>Manager Dashboard</h1>
          <p className="muted">Manage employees and review submitted claims.</p>
        </div>
        <button onClick={load}>Refresh</button>
      </div>

      {error && <div className="error">{error}</div>}

      <div className="section-card">
        <h2>Employee management</h2>
        <form className="inline-form" onSubmit={saveEmployee}>
          <input placeholder="Name" value={form.name} onChange={e => setForm({...form, name: e.target.value})} required />
          <input type="email" placeholder="Email" value={form.email} onChange={e => setForm({...form, email: e.target.value})} required />
          <select value={form.role} onChange={e => setForm({...form, role: e.target.value as Role})}>
            <option value="STAFF">STAFF</option>
            <option value="MANAGER">MANAGER</option>
          </select>
          <button className="primary" disabled={saving}>{editing ? 'Update' : 'Create'}</button>
          {editing && <button type="button" onClick={startCreate}>Cancel</button>}
        </form>

        <div className="table-card compact">
          <table>
            <thead>
              <tr><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th>Actions</th></tr>
            </thead>
            <tbody>
              {employees.map(employee => (
                <tr key={employee.id}>
                  <td>#{employee.id}</td>
                  <td>{employee.name}</td>
                  <td>{employee.email}</td>
                  <td>{employee.role}</td>
                  <td className="actions">
                    <button onClick={() => startEdit(employee)}>Edit</button>
                    <button className="danger" onClick={() => removeEmployee(employee.id)}>Delete</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <div className="section-card">
        <h2>Claims</h2>
        <div className="table-card">
          <table>
            <thead>
              <tr>
                <th>ID</th><th>Employee</th><th>Amount</th><th>Category</th>
                <th>Date</th><th>Status</th><th>Action</th>
              </tr>
            </thead>
            <tbody>
              {claims.map(claim => {
                const own = claim.employeeId === session.employeeId
                const canDecide = !own && claim.status === 'SUBMITTED'
                return (
                  <tr key={claim.id}>
                    <td>#{claim.id}</td>
                    <td>{claim.employeeName || `Employee #${claim.employeeId}`}</td>
                    <td>₦{Number(claim.amount).toLocaleString()}</td>
                    <td>{claim.category}</td>
                    <td>{claim.expenseDate}</td>
                    <td><span className={`status ${claim.status.toLowerCase()}`}>{claim.status}</span></td>
                    <td>
                      {own ? (
                        <span className="muted">Own claim</span>
                      ) : canDecide ? (
                        <div className="actions">
                          <button className="success-button" onClick={() => approve(claim)}>Approve</button>
                          <button className="danger" onClick={() => { setReasonFor(claim.id); setReason('') }}>Reject</button>
                        </div>
                      ) : (
                        <span className="muted">No action</span>
                      )}
                    </td>
                  </tr>
                )
              })}
              {!claims.length && <tr><td colSpan={7} className="empty">No claims found.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>

      {reasonFor !== null && (
        <div className="modal-backdrop">
          <div className="modal">
            <h2>Reject claim #{reasonFor}</h2>
            <textarea rows={5} value={reason} onChange={e => setReason(e.target.value)} placeholder="Enter rejection reason" />
            <div className="actions right">
              <button onClick={() => setReasonFor(null)}>Cancel</button>
              <button className="danger" onClick={() => {
                const claim = claims.find(c => c.id === reasonFor)
                if (claim) reject(claim)
              }}>Reject claim</button>
            </div>
          </div>
        </div>
      )}
    </section>
  )
}
