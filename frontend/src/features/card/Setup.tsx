import { useState, type FormEvent } from 'react'
import { ArrowRight, Eye, EyeOff, KeyRound } from 'lucide-react'
import { apiClient, messageFor, type Flow } from '../../api/client'

export default function Setup({ result, credentials, applicant, advance }: Flow) {
  const [revealed, setRevealed] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  if (!credentials) return <p role="alert">Temporary credentials are no longer available. Start a new application.</p>

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const fields = new FormData(event.currentTarget)
    const form = Object.fromEntries(fields.entries())
    if (form.newPin !== form.confirmPin) return setError('The new PINs must match.')
    if (form.firstTimePin === form.newPin) return setError('Choose a different PIN.')
    setError('')
    setBusy(true)
    try {
      await apiClient.post('/pin/setup', form, { headers: { 'X-Card-Id': result.cardId } })
      advance()
    } catch (e) {
      setError(messageFor(e))
    } finally {
      setBusy(false)
    }
  }

  return (
    <form onSubmit={submit} autoComplete="off">
      <h1 style={{ fontSize: '28px', marginBottom: '4px' }}>PIN Request / Change</h1>
      <p style={{ color: '#64748b', marginBottom: '18px' }}>Verify your card details and choose a new 4-digit PIN to activate your card.</p>

      <div className="secret">
        <KeyRound size={19} /><span>Temporary PIN</span>
        <strong>{revealed ? credentials.firstTimePin : '••••'}</strong>
        <button
          type="button"
          aria-label={revealed ? 'Hide temporary PIN' : 'Show temporary PIN'}
          onClick={() => setRevealed(!revealed)}
        >
          {revealed ? <EyeOff size={18} /> : <Eye size={18} />}
        </button>
      </div>

      <fieldset disabled={busy}>
        <legend>1. Card Details</legend>
        <label className="wide">
          Card No
          <input name="cardNumber" defaultValue={credentials.cardNumber} required />
        </label>
        <label>
          Card Type
          <input value={result.cardType || 'CREDIT'} readOnly style={{ background: '#f8fafc', color: '#475569' }} />
        </label>
        <label>
          Document Number
          <input name="documentNumber" required placeholder={applicant.documentNumber} />
        </label>
      </fieldset>

      <fieldset disabled={busy}>
        <legend>2. PIN Details</legend>
        <label className="wide">
          Old / Temporary PIN
          <input type="password" name="firstTimePin" required inputMode="numeric" pattern="[0-9]{4}" maxLength={4} />
        </label>
        <label>
          New PIN
          <input type="password" name="newPin" inputMode="numeric" required pattern="[0-9]{4}" maxLength={4} />
        </label>
        <label>
          Re-enter New PIN
          <input type="password" name="confirmPin" inputMode="numeric" required pattern="[0-9]{4}" maxLength={4} />
        </label>
      </fieldset>

      {error && <p role="alert">{error}</p>}
      <button className="primary" disabled={busy}>
        {busy ? 'Saving…' : 'Update PIN'} <ArrowRight size={18} />
      </button>
    </form>
  )
}
