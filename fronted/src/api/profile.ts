import { get, post } from './http'

export interface Profile {
  state: 'NEW' | 'DRAFT' | 'PENDING' | 'SKIPPED' | 'ACTIVE'
  type: string | null
  source: 'MANUAL' | 'ADJUSTED' | 'QUIZ' | null
  confirmedAt: string | null
  revision: number
  progressId: number | null
  progressStatus: 'DRAFT' | 'PENDING' | null
}

export interface Assessment {
  id: number
  status: 'DRAFT' | 'PENDING' | 'ACCEPTED' | 'DECLINED'
  questions: { questionNo: number; scenario: string; optionA: string; optionB: string }[]
  answers: Record<number, number>
  dimensions: { axis: string; score: number; secondPercent: number; suggestion: string }[]
  suggestedType: string | null
  profile: Profile
}

export const getProfile = () => get<Profile>('/users/me')
export const skip = (revision: number) => post<Profile>('/users/me/onboarding', { revision })
export const manual = (revision: number, type: string) =>
  post<Profile>('/users/me/personality', { revision, type })
export const clearType = (revision: number) => post<Profile>('/users/me/personality/clear', { revision })
export const start = () => post<Assessment>('/assessments', {})
export const read = (id: number) => get<Assessment>('/assessments/' + id)
export const answer = (id: number, questionNo: number, optionNo: number) =>
  post<number>('/assessments/' + id + '/answers', { questionNo, optionNo })
export const submit = (id: number) => post<Assessment>('/assessments/' + id + '/submit', {})
export const decide = (id: number, revision: number, type?: string) =>
  post<Profile>('/assessments/' + id + '/decision', { revision, adopt: !!type, type })
