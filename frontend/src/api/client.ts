import axios from 'axios'

export const apiClient = axios.create({baseURL: '/api', timeout: 20000})

export type Applicant = {
  fullName: string
  email: string
  employmentType: string
  annualSalaryUsd: number
  existingCardCount: number
  documentType: string
  documentNumber: string
}
export type Credentials = {cardId: string; cardNumber: string; firstTimePin: string}
export type Receipt = {applicationId: string; status: string; demoCredentials: Credentials | null}
export type Result = {
  applicationId: string
  status: 'APPROVED' | 'DOCUMENTS_REQUIRED'
  cardType: string | null
  limitUsd: number | null
  cardId: string | null
  score: number
  reusedScore: boolean
}
export type Flow = {
  applicant: Applicant
  result: Result
  credentials: Credentials | null
  restart: () => void
  advance: () => void
}
export function messageFor(err: unknown) {
  if (axios.isAxiosError(err) && typeof err.response?.data?.message === 'string') {
    return err.response.data.message
  }
  return 'Could not reach the demo. Check all three Java services and try again.'
}
