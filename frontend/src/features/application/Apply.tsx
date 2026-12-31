import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { ArrowRight } from 'lucide-react'
import type { Applicant } from '../../api/client'

const schema = z.object({
  fullName: z.string().trim().min(2, 'Enter at least two characters.').max(90),
  email: z.string().trim().email('Enter an email address.').max(140).endsWith('@example.com','Use an @example.com address.'),
  employmentType: z.string().min(1),
  annualSalaryUsd: z.number().min(0, 'Salary cannot be negative.').max(999999999999.99).multipleOf(0.01,'Use up to two decimal places.'),
  existingCardCount: z.number().int('Enter a whole number.').min(0).max(100),
  documentType: z.string().min(1),
  documentNumber: z.string().trim().toUpperCase().regex(/^DEMO-[A-Z0-9-]{2,32}$/, 'Use a test ID like DEMO-ID-09.')
})

type Props = {
  initial: Applicant
  submit: (data: Applicant) => Promise<void>
  edited: () => void
  busy: boolean
  error: string
}
export default function Apply({ initial, submit, edited, busy, error }: Props) {
  const { register, handleSubmit, formState: { errors } } = useForm<Applicant>({
    resolver: zodResolver(schema), defaultValues: initial
  })
  function issue(key: keyof Applicant) {
    const problem = errors[key]
    if (!problem) return null
    return <small role="alert">{problem.message?.includes('NaN') ? 'Enter a number.' : problem.message}</small>
  }
  return <form onSubmit={handleSubmit(submit)} onChange={edited} noValidate autoComplete="off">
    <h1 style={{ color: '#0f766e', fontWeight: 600, fontSize: '36px', letterSpacing: '-0.02em', marginBottom: '6px' }}>Let&apos;s get started.</h1>
    <p style={{ color: '#64748b', marginBottom: '20px' }}>Complete your details below for an instant eligibility check and credit limit decision.</p>
    <fieldset disabled={busy}>
      <legend>Personal details</legend>
      <label>Full name<input {...register('fullName')} />{issue('fullName')}</label>
      <label>Email address<input type="email" {...register('email')} />{issue('email')}</label>
    </fieldset>
    <fieldset disabled={busy}>
      <legend>Employment & income</legend>
      <label>Employment type<select {...register('employmentType')}>
        <option value="SALARIED">Salaried</option><option value="SELF_EMPLOYED">Self-employed</option>
        <option value="STUDENT">Student</option><option value="OTHER">Other</option>
      </select></label>
      <label>Annual salary (USD)<span className="money"><span>$</span><input type="number" min="0" step="0.01" {...register('annualSalaryUsd',{valueAsNumber:true})} /></span>{issue('annualSalaryUsd')}</label>
      <label className="wide">Number of existing credit cards<input type="number" min="0" max="100" {...register('existingCardCount',{valueAsNumber:true})} />{issue('existingCardCount')}</label>
    </fieldset>
    <fieldset disabled={busy}>
      <legend>Identity document</legend>
      <label>Document type<select {...register('documentType')}>
        <option value="PASSPORT">Passport</option><option value="NATIONAL_ID">National ID</option>
      </select></label>
      <label>Document number<input {...register('documentNumber')} />{issue('documentNumber')}</label>
    </fieldset>
    {error && <p role="alert">{error}</p>}
    <button className="primary" disabled={busy}>{busy ? 'Checking application…' : 'Submit application'} <ArrowRight size={18} /></button>
  </form>
}
