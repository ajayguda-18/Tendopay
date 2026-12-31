import { ArrowRight, CheckCircle2, FileClock, ShieldCheck } from 'lucide-react'
import type { Flow } from '../../api/client'

export default function Decision({ result, advance, restart }: Flow) {
  const approved = result.status === 'APPROVED'
  const score = result.score ?? 0
  const maxScore = 500
  const pct = Math.min(100, Math.max(8, Math.round((score / maxScore) * 100)))
  const radius = 56
  const circumference = 2 * Math.PI * radius
  const dashOffset = circumference * (1 - pct / 100)
  const limitLabel = result.limitUsd?.toLocaleString('en-US', {
    style: 'currency',
    currency: 'USD',
    maximumFractionDigits: 0,
  })

  return (
    <section style={{ display: 'grid', gap: '24px' }}>
      <div style={{
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))',
        gap: '20px',
        alignItems: 'center',
      }}>
        {/* Circular Score Ring Card */}
        <div style={{
          background: '#fff',
          border: '1px solid #e2e8f0',
          borderRadius: '20px',
          padding: '28px 20px',
          textAlign: 'center',
          boxShadow: '0 14px 35px rgba(15, 23, 42, 0.06)',
        }}>
          <div style={{ position: 'relative', width: '144px', height: '144px', margin: '0 auto 14px' }}>
            <svg width="144" height="144" viewBox="0 0 144 144" style={{ transform: 'rotate(-90deg)' }}>
              <circle cx="72" cy="72" r={radius} fill="none" stroke="#e2e8f0" strokeWidth="12" />
              <circle
                cx="72"
                cy="72"
                r={radius}
                fill="none"
                stroke={approved ? '#2563eb' : '#d97706'}
                strokeWidth="12"
                strokeLinecap="round"
                strokeDasharray={circumference}
                strokeDashoffset={dashOffset}
              />
            </svg>
            <div style={{
              position: 'absolute',
              inset: 0,
              display: 'flex',
              flexDirection: 'column',
              alignItems: 'center',
              justifyContent: 'center',
            }}>
              <span style={{ fontSize: '10px', fontWeight: 700, letterSpacing: '0.1em', color: '#64748b' }}>SCORE</span>
              <strong style={{ fontSize: '34px', lineHeight: 1.05, color: '#0f172a' }}>{score}</strong>
              <span style={{ fontSize: '11px', color: '#94a3b8' }}>of {maxScore}</span>
            </div>
          </div>

          <div style={{
            display: 'inline-flex',
            alignItems: 'center',
            gap: '6px',
            color: approved ? '#047857' : '#b45309',
            fontWeight: 700,
            fontSize: '18px',
          }}>
            {approved ? <CheckCircle2 size={20} /> : <FileClock size={20} />}
            {approved ? 'Approved' : 'Review Required'}
          </div>

          <div style={{ display: 'flex', justifyContent: 'center', gap: '8px', marginTop: '12px', flexWrap: 'wrap' }}>
            <span style={{ background: '#eff6ff', color: '#1d4ed8', fontSize: '11px', fontWeight: 700, padding: '4px 10px', borderRadius: '999px' }}>
              {result.reusedScore ? 'SAVED SCORE' : 'NEW SCORE'}
            </span>
            <span style={{ background: approved ? '#ecfdf5' : '#fffbeb', color: approved ? '#047857' : '#b45309', fontSize: '11px', fontWeight: 700, padding: '4px 10px', borderRadius: '999px' }}>
              {approved ? 'RULES OK' : 'DOCS NEEDED'}
            </span>
          </div>
        </div>

        {/* Right Summary Cards */}
        <div style={{ display: 'grid', gap: '14px' }}>
          <div style={{
            background: '#fff',
            border: '1px solid #e2e8f0',
            borderRadius: '16px',
            padding: '18px 20px',
            boxShadow: '0 8px 24px rgba(15, 23, 42, 0.04)',
          }}>
            <div style={{ fontSize: '11px', fontWeight: 700, color: '#4f46e5', letterSpacing: '0.06em', textTransform: 'uppercase', marginBottom: '6px' }}>
              Credit Decision
            </div>
            <div style={{ fontSize: '20px', fontWeight: 800, color: '#0f172a' }}>
              {approved ? `${result.cardType} Card · ${limitLabel}` : 'Additional documents required'}
            </div>
            <div style={{ fontSize: '13px', color: '#64748b', marginTop: '6px' }}>
              {approved
                ? 'Your card has been issued with a temporary first-time PIN. Proceed to PIN setup to activate it.'
                : 'No card was issued for this score. Please provide additional documents to continue review.'}
            </div>
          </div>

          <div style={{
            background: '#f8fafc',
            border: '1px solid #e2e8f0',
            borderRadius: '16px',
            padding: '14px 18px',
            display: 'flex',
            alignItems: 'center',
            gap: '10px',
            fontSize: '13px',
            color: '#334155',
          }}>
            <ShieldCheck size={18} color="#0d7a5c" />
            <span>Application ID: <code style={{ fontWeight: 600 }}>{result.applicationId}</code></span>
          </div>
        </div>
      </div>

      <button className="primary" onClick={approved ? advance : restart}>
        {approved ? 'Proceed to PIN setup' : 'Start another application'} <ArrowRight size={18} />
      </button>
    </section>
  )
}
