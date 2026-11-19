import { FormEvent, useState } from 'react'
import { submitClaim, type Session } from './api/api'

export function SubmitClaim({
  session,
  onSubmitted,
}: {
  session: Session
  onSubmitted: () => void
}) {
  const [amount, setAmount] = useState('')
  const [category, setCategory] = useState('')
  const [description, setDescription] = useState('')
  const [expenseDate, setExpenseDate] = useState(new Date().toISOString().slice(0, 10))
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function submit(event: FormEvent) {
    event.preventDefault()
    setMessage('')
    setError('')

    const numericAmount = Number(amount)
    if (!numericAmount || numericAmount <= 0 || !category.trim() || !expenseDate) {
      setError('Amount, category and date are required.')
      return
    }

    setLoading(true)
    try {
      await submitClaim(session, {
        amount: numericAmount,
        category: category.trim(),
        description: description.trim(),
        expenseDate,
      })
      setMessage('Claim submitted successfully.')
      setAmount('')
      setCategory('')
      setDescription('')
      setExpenseDate(new Date().toISOString().slice(0, 10))
      setTimeout(onSubmitted, 500)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not submit claim.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="form-section">
      <div className="page-heading">
        <div>
          <h1>Submit Claim</h1>
          <p className="muted">You can submit a claim as {session.role.toLowerCase()}.</p>
        </div>
      </div>

      <form className="form-card" onSubmit={submit}>
        <div className="form-grid">
          <label>
            Amount (NGN)
            <input type="number" min="1" step="0.01" value={amount} onChange={e => setAmount(e.target.value)} />
          </label>

          <label>
            Category
            <input value={category} onChange={e => setCategory(e.target.value)} placeholder="Travel, meals, supplies..." />
          </label>

          <label>
            Expense date
            <input type="date" value={expenseDate} onChange={e => setExpenseDate(e.target.value)} />
          </label>

          <label className="wide">
            Description
            <textarea value={description} onChange={e => setDescription(e.target.value)} rows={4} />
          </label>
        </div>

        {message && <div className="success">{message}</div>}
        {error && <div className="error">{error}</div>}

        <button className="primary" disabled={loading}>
          {loading ? 'Submitting...' : 'Submit claim'}
        </button>
      </form>
    </section>
  )
}
