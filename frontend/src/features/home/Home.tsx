import { ArrowRight, Nfc as Contactless } from 'lucide-react'

type Props = {
  onApply: () => void
}

export default function Home({ onApply }: Props) {
  return (
    <div style={{
      position: 'relative',
      overflow: 'hidden',
      background: '#ffffff',
      borderRadius: '24px',
      padding: '56px 48px',
      minHeight: '500px',
      display: 'grid',
      gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))',
      alignItems: 'center',
      gap: '48px',
      boxShadow: '0 24px 60px rgba(15, 23, 42, 0.08)',
      border: '1px solid #eef2f0',
    }}>
      {/* Lime radial glow */}
      <div
        aria-hidden="true"
        style={{
          position: 'absolute',
          top: '-60px',
          left: '-40px',
          width: '380px',
          height: '380px',
          borderRadius: '50%',
          background: 'radial-gradient(circle, rgba(196,248,42,0.55) 0%, rgba(196,248,42,0.18) 45%, rgba(255,255,255,0) 72%)',
          pointerEvents: 'none',
        }}
      />

      {/* Left copy */}
      <div style={{ position: 'relative', zIndex: 1, display: 'grid', gap: '20px', maxWidth: '460px' }}>
        <span style={{
          fontSize: '12px',
          fontWeight: 700,
          letterSpacing: '0.12em',
          textTransform: 'uppercase',
          color: '#475569',
        }}>
          Credit Cards · Instant Approval
        </span>
        <h1 style={{
          fontSize: '46px',
          lineHeight: 1.08,
          fontWeight: 800,
          letterSpacing: '-0.03em',
          color: '#0b0f14',
          margin: 0,
        }}>
          Choose the right tendopay credit card for you
        </h1>
        <p style={{
          margin: 0,
          fontSize: '15px',
          lineHeight: 1.65,
          color: '#64748b',
        }}>
          Whether you want Platinum limits, Gold flexibility, or a reliable Visa card, apply online in minutes and set your PIN securely.
        </p>
        <div style={{ display: 'flex', alignItems: 'center', gap: '20px', marginTop: '8px', flexWrap: 'wrap' }}>
          <button
            type="button"
            onClick={onApply}
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: '8px',
              background: '#c4f82a',
              color: '#0b0f14',
              border: 'none',
              borderRadius: '999px',
              padding: '14px 28px',
              fontSize: '15px',
              fontWeight: 700,
              cursor: 'pointer',
              boxShadow: '0 8px 20px rgba(196, 248, 42, 0.35)',
            }}
          >
            Apply now <ArrowRight size={17} />
          </button>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            <strong style={{ fontSize: '18px', color: '#0b0f14' }}>4.9</strong>
            <span style={{ fontSize: '12px', color: '#64748b', lineHeight: 1.2 }}>
              Rated by<br />cardholders
            </span>
          </div>
        </div>
      </div>

      {/* Right phone + floating black card */}
      <div style={{
        position: 'relative',
        zIndex: 1,
        display: 'flex',
        justifyContent: 'center',
        alignItems: 'center',
        minHeight: '360px',
      }}>
        {/* Phone mockup */}
        <div style={{
          width: '230px',
          height: '410px',
          background: '#f8fafc',
          borderRadius: '34px',
          border: '8px solid #1e293b',
          boxShadow: '0 25px 50px rgba(15, 23, 42, 0.16)',
          padding: '20px 16px',
          display: 'flex',
          flexDirection: 'column',
          gap: '14px',
          position: 'relative',
        }}>
          <div style={{ width: '56px', height: '5px', background: '#cbd5e1', borderRadius: '999px', margin: '0 auto' }} />
          <div style={{ fontSize: '11px', color: '#64748b', marginTop: '6px' }}>Available limit</div>
          <div style={{ fontSize: '26px', fontWeight: 800, color: '#0f172a', letterSpacing: '-0.02em' }}>$40,000</div>
          <div style={{ display: 'grid', gap: '8px', marginTop: 'auto' }}>
            {[['Platinum', '$40,000'], ['Gold', '$20,000'], ['Visa', '$10,000']].map(([name, limit]) => (
              <div key={name} style={{
                display: 'flex',
                justifyContent: 'space-between',
                background: '#fff',
                borderRadius: '10px',
                padding: '10px 12px',
                fontSize: '12px',
                border: '1px solid #e2e8f0',
              }}>
                <strong style={{ color: '#0f172a' }}>{name}</strong>
                <span style={{ color: '#0d7a5c', fontWeight: 600 }}>{limit}</span>
              </div>
            ))}
          </div>
        </div>

        {/* Floating dark credit card */}
        <div style={{
          position: 'absolute',
          right: '6%',
          top: '38%',
          width: '215px',
          height: '132px',
          borderRadius: '16px',
          background: 'linear-gradient(135deg, #0b0f14 0%, #1e293b 100%)',
          color: '#fff',
          padding: '16px',
          display: 'flex',
          flexDirection: 'column',
          justifyContent: 'space-between',
          transform: 'rotate(-8deg)',
          boxShadow: '0 20px 40px rgba(0, 0, 0, 0.32)',
        }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span style={{ fontSize: '12px', fontWeight: 700, color: '#c4f82a' }}>tendopay</span>
            <Contactless size={16} color="#94a3b8" />
          </div>
          <div style={{ fontSize: '18px', fontWeight: 700, letterSpacing: '-0.01em' }}>$245,875</div>
          <div style={{ fontSize: '10px', color: '#94a3b8', letterSpacing: '0.14em' }}>•••• •••• •••• 4829</div>
        </div>
      </div>
    </div>
  )
}
