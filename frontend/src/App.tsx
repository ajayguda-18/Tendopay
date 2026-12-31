import { useState, type ComponentType } from 'react'
import { ArrowRight, Check, CheckCircle2, Nfc as Contactless, ShieldCheck, RotateCcw, Info } from 'lucide-react'
import Apply from './features/application/Apply'
import Home from './features/home/Home'
import { apiClient, messageFor, type Applicant, type Credentials, type Flow, type Receipt, type Result } from './api/client'

// Each teammate can merge a screen independently. The application form builds on its own.
const screens = import.meta.glob<{default:ComponentType<Flow>}>('./features/*/*.tsx', {eager:true})
const Decision = screens['./features/decision/Decision.tsx']?.default
const Setup = screens['./features/card/Setup.tsx']?.default

const cases = [
  ['Platinum', 250000, 1, 'platinum'],
  ['Gold', 250000, 2, 'gold'],
  ['Visa', 50000, 0, 'visa-low'],
  ['Document review', 49999, 0, 'documents'],
  ['Saved score', 60000, 0, 'existing']
] as const
function example(index: number): Applicant {
  const [,salary,count,slug] = cases[index]
  const n = [1,2,3,5,6][index]
  return {fullName:'Sample Applicant ' + n,email:slug+'@example.com',employmentType:'SALARIED',
          annualSalaryUsd:salary, existingCardCount:count, documentType:'PASSPORT',documentNumber:'DEMO-ID-0'+n}
}
function Logo() {
  return <span className="brand"><span className="logo" aria-hidden="true"><i/><i/><i/></span>Aster<span>Bank</span></span>
}
function Card({result, name, last}: {result:Result|null, name:string, last?:string}) {
  return <div className={'plastic '+(result?.cardType || '')}>
    <div className="pattern" />
    <div className="plastic-top"><Logo/><Contactless size={25}/></div>
    <div className="chip" aria-hidden="true"><i/></div>
    <div className="digits">••••　••••　••••　{last || '••••'}</div>
    <div className="plastic-bottom"><span>{name}</span><b>{result?.cardType || 'CREDIT'}</b></div>
  </div>
}
export default function App(){
  const [page,setPage] = useState<'home'|'flow'>('home')
  const [index,setIndex] = useState(0)
  const [formKey,setFormKey] = useState(0)
  const [edited,setEdited] = useState(false)
  const [busy,setBusy] = useState(false)
  const [error,setError] = useState('')
  const [step,setStep] = useState(0)
  const [applicant,setApplicant] = useState(example(0))
  const [result,setResult] = useState<Result|null>(null)
  const [credentials,setCredentials] = useState<Credentials|null>(null)
  const [last,setLast] = useState('')
  const [pending,setPending] = useState<Receipt|null>(null)

  function go(next: number) {
    setStep(next)
    if(next===3) setCredentials(null)
    window.scrollTo({top:0})
  }
  function reset(i: number) {
    setIndex(i)
    setEdited(false)
    setError('')
    setResult(null)
    setCredentials(null)
    setLast('')
    setPending(null)
    setApplicant(example(i))
    setFormKey(k=>k+1)
    setPage('flow')
    go(0)
  }
  async function submit(data:Applicant) {
    setBusy(true)
    setError('')
    try {
      const receipt = pending || (await apiClient.post<Receipt>('/applications',data)).data
      setPending(receipt)
      setApplicant(data)
      const decision = (await apiClient.get<Result>('/applications/'+receipt.applicationId)).data
      setCredentials(receipt.demoCredentials)
      setLast(receipt.demoCredentials?.cardNumber.slice(-4) || '')
      setResult(decision)
      setPending(null)
      go(1)
    } catch (e) {
      setError(messageFor(e))
    } finally {
      setBusy(false)
    }
  }
  const flow = result && {result,credentials,applicant,restart:()=>reset(0),advance:()=>go(step+1)}
  const ready = result?.status==='APPROVED'
  return <>
    <header><div className="wrap nav">
      <button type="button" onClick={()=>setPage('home')} style={{background:'none',border:'none',padding:0,cursor:'pointer'}} aria-label="Go to home page"><Logo/></button>
      <div className="tools">
        <button type="button" onClick={()=>setPage('home')}>Home</button>
        <button type="button" onClick={()=>reset(0)} disabled={busy}>Apply</button>
        <span><ShieldCheck size={16}/> Secure application</span>
        {page==='flow' && <button onClick={()=>reset(0)} disabled={busy}><RotateCcw size={15}/> Start over</button>}
      </div>
    </div></header>
    <main className="wrap">
      {page === 'home' ? (
        <div style={{ padding: '24px 0 48px' }}>
          <Home onApply={() => reset(0)} />
        </div>
      ) : (
        <>
      <ol className="steps" aria-label="Application progress">
        {['Application','Status & Decision','PIN Setup'].map((label,n)=>
          <li key={n} className={n<=step?'reached':''} aria-current={n===step?'step':undefined}>
            <span>{n<step?<Check size={15}/>:n+1}</span>{label}
          </li>)}
      </ol>
      <div className="layout">
        <div className="sheet">
          {step===0 && !pending && <Apply key={formKey} initial={applicant} submit={submit}
            busy={busy} edited={()=>setEdited(true)} error={error}/>}
          {step===0 && pending && <><h1>Retrieving your decision</h1><p role="alert">{error}</p>
            <button className="primary" disabled={busy} onClick={()=>submit(applicant)}>Retry status</button></>}
          {step===1 && flow && (Decision ? <Decision {...flow}/> :
            <><h1>Application received</h1><p>{flow.result.status} · Score {flow.result.score}</p>
            <p>The full decision screen arrives with Member 2’s branch.</p></>)}
          {step===2 && flow && (Setup ? <Setup {...flow}/> : <p>Merge Member 3’s branch to use PIN setup.</p>)}
          {step===3 && <div className="finished">
            <div className="symbol"><CheckCircle2 /></div><h1>PIN set successfully</h1>
            <p>Your {result?.cardType} card ending in {last} is active and ready to use. Your temporary PIN has been invalidated.</p>
            <button className="primary" onClick={()=>reset(0)}>New application <ArrowRight size={18}/></button>
          </div>}
        </div>
        <aside>
          {(!result || ready) && <Card name={step===0 ? 'CARDHOLDER NAME' : applicant.fullName} result={result} last={last} />}
          {!step && !pending ? <div className="samples">
            <h2>Card tiers & eligibility</h2>
            <p>Select a preset to test a tier or enter your own details.</p>
            {cases.map(([label,salary,count],n)=>
              <button key={label} disabled={busy} aria-pressed={!edited && index===n} onClick={()=>reset(n)}>
                <span className="radio"/><b>{label}</b>
                <span className="hint">{n===4 ? 'Existing Gold' : '$'+salary.toLocaleString('en-US')+' · '+count+' card'+(count===1?'':'s')}</span>
              </button>)}
          </div> : <div className="samples">
            <h2>Applicant summary</h2><p className="name">{applicant.fullName}</p>
            <dl><dt>Annual salary</dt><dd>${applicant.annualSalaryUsd.toLocaleString('en-US')}</dd>
              <dt>Existing cards</dt><dd>{applicant.existingCardCount}</dd>
              <dt>Document ID</dt><dd>{applicant.documentNumber}</dd></dl>
          </div>}
          <div className="note"><Info size={17} /><span>{step===0 ? 'Your information is validated and encrypted in transit before credit scoring.' : 'Decisions are recorded with a full audit trail for card activation and PIN setup.'}</span></div>
        </aside>
      </div>
        </>
      )}
    </main>
  </>
}
